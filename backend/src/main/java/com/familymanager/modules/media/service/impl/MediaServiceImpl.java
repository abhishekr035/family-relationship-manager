
package com.familymanager.modules.media.service.impl;

import com.familymanager.common.exception.BadRequestException;
import com.familymanager.common.exception.ResourceNotFoundException;
import com.familymanager.modules.familymember.entity.FamilyMember;
import com.familymanager.modules.familymember.repository.FamilyMemberRepository;
import com.familymanager.modules.media.dto.MediaDownload;
import com.familymanager.modules.media.dto.MediaResponse;
import com.familymanager.modules.media.entity.MediaFile;
import com.familymanager.modules.media.enums.MediaCategory;
import com.familymanager.modules.media.repository.MediaRepository;
import com.familymanager.modules.media.service.MediaService;
import com.familymanager.modules.media.service.storage.MediaStorageService;
import com.familymanager.modules.user.entity.User;
import com.familymanager.security.CurrentUserService;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@Service
public class MediaServiceImpl implements MediaService {

    private static final Logger log =
            LoggerFactory.getLogger(MediaServiceImpl.class);

    private static final long MAX_FILE_SIZE = 10L * 1024 * 1024;

    private final MediaRepository mediaRepository;
    private final FamilyMemberRepository familyMemberRepository;
    private final CurrentUserService currentUserService;
    private final MediaStorageService mediaStorageService;

    @PersistenceContext
    private EntityManager entityManager;

    public MediaServiceImpl(
            MediaRepository mediaRepository,
            FamilyMemberRepository familyMemberRepository,
            CurrentUserService currentUserService,
            MediaStorageService mediaStorageService
    ) {
        this.mediaRepository = mediaRepository;
        this.familyMemberRepository = familyMemberRepository;
        this.currentUserService = currentUserService;
        this.mediaStorageService = mediaStorageService;
    }

    @Override
    @Transactional
    public MediaResponse upload(
            UUID familyMemberId,
            MultipartFile file,
            MediaCategory category,
            String altText
    ) {
        UUID ownerId = currentUserService.getCurrentUserId();

        FamilyMember familyMember = findActiveFamilyMember(
                familyMemberId,
                ownerId
        );

        String detectedContentType = validateUpload(file, category);
        String originalFilename = sanitizeFilename(file.getOriginalFilename());
        String normalizedAltText = normalizeAltText(altText);

        String storageKey = UUID.randomUUID().toString();

        // Store the physical file before inserting its database record.
        mediaStorageService.store(storageKey, file);

        try {
            boolean isProfilePhoto =
                    category == MediaCategory.PROFILE_PHOTO;

            if (isProfilePhoto) {
                deactivateExistingProfilePhoto(ownerId, familyMemberId);
            }

            MediaFile mediaFile = new MediaFile();

            User ownerReference = entityManager.getReference(
                    User.class,
                    ownerId
            );

            mediaFile.setOwner(ownerReference);
            mediaFile.setFamilyMember(familyMember);
            mediaFile.setOriginalFilename(originalFilename);
            mediaFile.setStorageKey(storageKey);
            mediaFile.setContentType(detectedContentType);
            mediaFile.setFileSizeBytes(file.getSize());
            mediaFile.setMediaCategory(category);
            mediaFile.setCurrent(isProfilePhoto);
            mediaFile.setAltText(normalizedAltText);

            MediaFile saved = mediaRepository.saveAndFlush(mediaFile);

            return toResponse(saved);

        } catch (RuntimeException exception) {
            deleteStoredFileSafely(storageKey);
            throw exception;
        }
    }

    private void deactivateExistingProfilePhoto(
            UUID ownerId,
            UUID familyMemberId
    ) {
        mediaRepository
                .findByOwner_IdAndFamilyMember_IdAndMediaCategoryAndCurrentTrue(
                        ownerId,
                        familyMemberId,
                        MediaCategory.PROFILE_PHOTO
                )
                .ifPresent(existingPhoto -> {
                    existingPhoto.setCurrent(false);
                    mediaRepository.saveAndFlush(existingPhoto);
                });
    }

    @Override
    @Transactional(readOnly = true)
    public List<MediaResponse> getFamilyMemberMedia(UUID familyMemberId) {

        UUID ownerId = currentUserService.getCurrentUserId();

        findActiveFamilyMember(familyMemberId, ownerId);

        return mediaRepository
                .findAllByOwner_IdAndFamilyMember_IdOrderByCreatedAtDesc(
                        ownerId,
                        familyMemberId
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MediaDownload download(UUID mediaId) {

        UUID ownerId = currentUserService.getCurrentUserId();

        MediaFile mediaFile = findOwnedMedia(mediaId, ownerId);

        // Media belonging to soft-deleted profiles is inaccessible.
        findActiveFamilyMember(
                mediaFile.getFamilyMember().getId(),
                ownerId
        );

        Resource resource = mediaStorageService.loadAsResource(
                mediaFile.getStorageKey()
        );

        return new MediaDownload(
                resource,
                mediaFile.getOriginalFilename(),
                mediaFile.getContentType()
        );
    }

    @Override
    @Transactional
    public void delete(UUID mediaId) {

        UUID ownerId = currentUserService.getCurrentUserId();

        MediaFile mediaFile = findOwnedMedia(mediaId, ownerId);

        UUID familyMemberId = mediaFile.getFamilyMember().getId();
        boolean wasCurrentProfilePhoto =
                mediaFile.getMediaCategory() == MediaCategory.PROFILE_PHOTO
                        && mediaFile.isCurrent();

        String storageKey = mediaFile.getStorageKey();

        mediaRepository.delete(mediaFile);
        mediaRepository.flush();

        // If the current photo is deleted, promote the newest remaining one.
        if (wasCurrentProfilePhoto) {
            promoteMostRecentProfilePhoto(ownerId, familyMemberId);
        }

        // Physical cleanup happens only after the database commit succeeds.
        deleteFileAfterCommit(storageKey);
    }

    private void promoteMostRecentProfilePhoto(
            UUID ownerId,
            UUID familyMemberId
    ) {
        List<MediaFile> remainingPhotos =
                mediaRepository
                        .findAllByOwner_IdAndFamilyMember_IdAndMediaCategoryOrderByCreatedAtDesc(
                                ownerId,
                                familyMemberId,
                                MediaCategory.PROFILE_PHOTO
                        );

        if (!remainingPhotos.isEmpty()) {
            MediaFile newestPhoto = remainingPhotos.get(0);
            newestPhoto.setCurrent(true);
            mediaRepository.saveAndFlush(newestPhoto);
        }
    }

    private FamilyMember findActiveFamilyMember(
            UUID familyMemberId,
            UUID ownerId
    ) {
        return familyMemberRepository
                .findByIdAndOwner_IdAndDeletedAtIsNull(
                        familyMemberId,
                        ownerId
                )
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Active family member not found"
                ));
    }

    private MediaFile findOwnedMedia(UUID mediaId, UUID ownerId) {
        return mediaRepository.findByIdAndOwner_Id(mediaId, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Media file not found"
                ));
    }

    // --------------------------------------------------
    // FILE VALIDATION
    // --------------------------------------------------

    private String validateUpload(
            MultipartFile file,
            MediaCategory category
    ) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException(
                    "Please select a file to upload"
            );
        }

        if (category == null) {
            throw new BadRequestException(
                    "Media category is required"
            );
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BadRequestException(
                    "File size cannot exceed 10 MB"
            );
        }

        byte[] bytes;

        try {
            bytes = file.getBytes();
        } catch (IOException exception) {
            throw new BadRequestException(
                    "Could not read uploaded file"
            );
        }

        String detectedContentType = switch (category) {
            case PROFILE_PHOTO, GALLERY_IMAGE ->
                    detectImageContentType(bytes);

            case DOCUMENT ->
                    isValidPdf(bytes) ? "application/pdf" : null;
        };

        if (detectedContentType == null) {
            throw new BadRequestException(
                    "File type does not match the selected media category"
            );
        }

        return detectedContentType;
    }

    private String detectImageContentType(byte[] bytes) {
        if (isJpeg(bytes)) {
            return "image/jpeg";
        }

        if (isPng(bytes)) {
            return "image/png";
        }

        if (isWebp(bytes)) {
            return "image/webp";
        }

        return null;
    }

    private boolean isJpeg(byte[] bytes) {
        return bytes.length >= 3
                && (bytes[0] & 0xFF) == 0xFF
                && (bytes[1] & 0xFF) == 0xD8
                && (bytes[2] & 0xFF) == 0xFF;
    }

    private boolean isPng(byte[] bytes) {
        return bytes.length >= 8
                && (bytes[0] & 0xFF) == 0x89
                && bytes[1] == 0x50
                && bytes[2] == 0x4E
                && bytes[3] == 0x47
                && bytes[4] == 0x0D
                && bytes[5] == 0x0A
                && bytes[6] == 0x1A
                && bytes[7] == 0x0A;
    }

    private boolean isWebp(byte[] bytes) {
        return bytes.length >= 12
                && "RIFF".equals(
                new String(
                        bytes,
                        0,
                        4,
                        StandardCharsets.US_ASCII
                )
        )
                && "WEBP".equals(
                new String(
                        bytes,
                        8,
                        4,
                        StandardCharsets.US_ASCII
                )
        );
    }

    private boolean isValidPdf(byte[] bytes) {
        return bytes.length >= 5
                && "%PDF-".equals(
                new String(
                        bytes,
                        0,
                        5,
                        StandardCharsets.US_ASCII
                )
        );
    }

    // --------------------------------------------------
    // INPUT NORMALIZATION
    // --------------------------------------------------

    private String sanitizeFilename(String filename) {
        if (filename == null || filename.isBlank()) {
            throw new BadRequestException(
                    "Original filename is required"
            );
        }

        String sanitized = filename.replace('\\', '/');

        sanitized = sanitized.substring(
                sanitized.lastIndexOf('/') + 1
        ).trim();

        if (sanitized.isBlank() || sanitized.length() > 255) {
            throw new BadRequestException("Invalid filename");
        }

        if (sanitized.contains("..")) {
            throw new BadRequestException("Invalid filename");
        }

        return sanitized;
    }

    private String normalizeAltText(String altText) {
        if (altText == null || altText.isBlank()) {
            return null;
        }

        String normalized = altText.trim();

        if (normalized.length() > 255) {
            throw new BadRequestException(
                    "Alt text cannot exceed 255 characters"
            );
        }

        return normalized;
    }

    // --------------------------------------------------
    // STORAGE CLEANUP
    // --------------------------------------------------

    private void deleteFileAfterCommit(String storageKey) {

        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            log.warn(
                    "Transaction synchronization unavailable; media file cleanup skipped for key {}",
                    storageKey
            );
            return;
        }

        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        deleteStoredFileSafely(storageKey);
                    }
                }
        );
    }

    private void deleteStoredFileSafely(String storageKey) {
        try {
            mediaStorageService.delete(storageKey);
        } catch (RuntimeException exception) {
            log.error(
                    "Could not delete physical media file with storage key {}",
                    storageKey,
                    exception
            );
        }
    }

    // --------------------------------------------------
    // RESPONSE MAPPING
    // --------------------------------------------------

    private MediaResponse toResponse(MediaFile mediaFile) {
        return new MediaResponse(
                mediaFile.getId(),
                mediaFile.getFamilyMember().getId(),
                mediaFile.getOriginalFilename(),
                mediaFile.getContentType(),
                mediaFile.getFileSizeBytes(),
                mediaFile.getMediaCategory(),
                mediaFile.isCurrent(),
                mediaFile.getAltText(),
                mediaFile.getCreatedAt(),
                mediaFile.getUpdatedAt()
        );
    }
}
