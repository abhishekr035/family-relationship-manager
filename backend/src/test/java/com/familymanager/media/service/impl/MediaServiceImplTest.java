package com.familymanager.media.service.impl;

import com.familymanager.common.exception.BadRequestException;
import com.familymanager.common.exception.ResourceNotFoundException;
import com.familymanager.modules.familymember.entity.FamilyMember;
import com.familymanager.modules.familymember.repository.FamilyMemberRepository;
import com.familymanager.modules.media.dto.MediaDownload;
import com.familymanager.modules.media.dto.MediaResponse;
import com.familymanager.modules.media.entity.MediaFile;
import com.familymanager.modules.media.enums.MediaCategory;
import com.familymanager.modules.media.repository.MediaRepository;
import com.familymanager.modules.media.service.impl.MediaServiceImpl;
import com.familymanager.modules.media.service.storage.MediaStorageService;
import com.familymanager.modules.user.entity.User;
import com.familymanager.security.CurrentUserService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.multipart.MultipartFile;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MediaServiceImplTest {

    private final UUID ownerId = UUID.randomUUID();
    private final UUID familyMemberId = UUID.randomUUID();
    private final UUID mediaId = UUID.randomUUID();

    @Mock private MediaRepository mediaRepository;
    @Mock private FamilyMemberRepository familyMemberRepository;
    @Mock private CurrentUserService currentUserService;
    @Mock private MediaStorageService mediaStorageService;
    @Mock private EntityManager entityManager;
    @Mock private FamilyMember familyMember;
    @Mock private User owner;

    @InjectMocks private MediaServiceImpl mediaService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(mediaService, "entityManager", entityManager);
        lenient().when(currentUserService.getCurrentUserId()).thenReturn(ownerId);
        lenient().when(familyMember.getId()).thenReturn(familyMemberId);
        lenient().when(familyMemberRepository.findByIdAndOwner_IdAndDeletedAtIsNull(familyMemberId, ownerId))
                .thenReturn(Optional.of(familyMember));
        lenient().when(entityManager.getReference(User.class, ownerId)).thenReturn(owner);
    }

    @AfterEach
    void cleanTransactionSynchronization() {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void uploadValidJpegStoresFileAndCreatesCurrentProfilePhoto() {
        MockMultipartFile file = jpeg("/client/path/profile.jpg");
        when(mediaRepository.findByOwner_IdAndFamilyMember_IdAndMediaCategoryAndCurrentTrue(
                ownerId, familyMemberId, MediaCategory.PROFILE_PHOTO)).thenReturn(Optional.empty());
        when(mediaRepository.saveAndFlush(any(MediaFile.class))).thenAnswer(invocation -> invocation.getArgument(0));

        MediaResponse response = mediaService.upload(familyMemberId, file, MediaCategory.PROFILE_PHOTO, "  Profile photo  ");

        ArgumentCaptor<MediaFile> captor = ArgumentCaptor.forClass(MediaFile.class);
        verify(mediaRepository).saveAndFlush(captor.capture());
        MediaFile saved = captor.getValue();
        assertEquals("profile.jpg", saved.getOriginalFilename());
        assertEquals("image/jpeg", saved.getContentType());
        assertEquals(file.getSize(), saved.getFileSizeBytes());
        assertEquals(MediaCategory.PROFILE_PHOTO, saved.getMediaCategory());
        assertTrue(saved.isCurrent());
        assertEquals("Profile photo", saved.getAltText());
        assertSame(owner, saved.getOwner());
        assertSame(familyMember, saved.getFamilyMember());
        assertEquals("profile.jpg", response.originalFilename());
        assertTrue(response.current());
        verify(mediaStorageService).store(anyString(), same(file));
    }

    @Test
    void uploadGalleryImageDoesNotMarkItAsCurrentProfilePhoto() {
        MockMultipartFile file = png("gallery.png");
        when(mediaRepository.saveAndFlush(any(MediaFile.class))).thenAnswer(invocation -> invocation.getArgument(0));

        MediaResponse response = mediaService.upload(familyMemberId, file, MediaCategory.GALLERY_IMAGE, null);

        ArgumentCaptor<MediaFile> captor = ArgumentCaptor.forClass(MediaFile.class);
        verify(mediaRepository).saveAndFlush(captor.capture());
        assertFalse(captor.getValue().isCurrent());
        assertNull(captor.getValue().getAltText());
        assertEquals("image/png", response.contentType());
        verify(mediaRepository, never()).findByOwner_IdAndFamilyMember_IdAndMediaCategoryAndCurrentTrue(
                any(), any(), any());
    }

    @Test
    void uploadPdfDocumentDetectsPdfContentType() {
        MockMultipartFile file = new MockMultipartFile("file", "record.pdf", "application/octet-stream",
                "%PDF-1.7 sample".getBytes(StandardCharsets.US_ASCII));
        when(mediaRepository.saveAndFlush(any(MediaFile.class))).thenAnswer(invocation -> invocation.getArgument(0));

        MediaResponse response = mediaService.upload(familyMemberId, file, MediaCategory.DOCUMENT, "Document");

        assertEquals("application/pdf", response.contentType());
        assertEquals(MediaCategory.DOCUMENT, response.mediaCategory());
        assertFalse(response.current());
    }

    @Test
    void uploadDeactivatesPreviousCurrentProfilePhoto() {
        MockMultipartFile file = jpeg("new.jpg");
        MediaFile previous = mediaFile(UUID.randomUUID(), "old-key", MediaCategory.PROFILE_PHOTO, true);
        when(mediaRepository.findByOwner_IdAndFamilyMember_IdAndMediaCategoryAndCurrentTrue(
                ownerId, familyMemberId, MediaCategory.PROFILE_PHOTO)).thenReturn(Optional.of(previous));
        when(mediaRepository.saveAndFlush(any(MediaFile.class))).thenAnswer(invocation -> invocation.getArgument(0));

        mediaService.upload(familyMemberId, file, MediaCategory.PROFILE_PHOTO, null);

        assertFalse(previous.isCurrent());
        verify(mediaRepository, times(2)).saveAndFlush(any(MediaFile.class));
    }

    @Test
    void uploadRejectsEmptyFile() {
        MockMultipartFile file = new MockMultipartFile("file", "empty.jpg", "image/jpeg", new byte[0]);
        assertThrows(BadRequestException.class,
                () -> mediaService.upload(familyMemberId, file, MediaCategory.PROFILE_PHOTO, null));
        verify(mediaStorageService, never()).store(anyString(), any());
    }

    @Test
    void uploadRejectsMissingCategory() {
        assertThrows(BadRequestException.class,
                () -> mediaService.upload(familyMemberId, jpeg("photo.jpg"), null, null));
        verify(mediaStorageService, never()).store(anyString(), any());
    }

    @Test
    void uploadRejectsFileLargerThanTenMegabytes() {
        byte[] oversized = new byte[10 * 1024 * 1024 + 1];
        MockMultipartFile file = new MockMultipartFile("file", "large.jpg", "image/jpeg", oversized);
        assertThrows(BadRequestException.class,
                () -> mediaService.upload(familyMemberId, file, MediaCategory.PROFILE_PHOTO, null));
        verify(mediaStorageService, never()).store(anyString(), any());
    }

    @Test
    void uploadRejectsFileWhoseSignatureDoesNotMatchCategory() {
        MockMultipartFile file = new MockMultipartFile("file", "fake.jpg", "image/jpeg", "not an image".getBytes());
        assertThrows(BadRequestException.class,
                () -> mediaService.upload(familyMemberId, file, MediaCategory.PROFILE_PHOTO, null));
        verify(mediaStorageService, never()).store(anyString(), any());
    }

    @Test
    void uploadRejectsInvalidFilename() {
        MockMultipartFile file = jpeg("bad..jpg");
        assertThrows(BadRequestException.class,
                () -> mediaService.upload(familyMemberId, file, MediaCategory.PROFILE_PHOTO, null));
        verify(mediaStorageService, never()).store(anyString(), any());
    }

    @Test
    void uploadRejectsAltTextLongerThan255Characters() {
        String altText = "a".repeat(256);
        assertThrows(BadRequestException.class,
                () -> mediaService.upload(familyMemberId, jpeg("photo.jpg"), MediaCategory.PROFILE_PHOTO, altText));
        verify(mediaStorageService, never()).store(anyString(), any());
    }

    @Test
    void uploadRemovesStoredFileWhenDatabaseSaveFails() {
        MockMultipartFile file = jpeg("photo.jpg");
        when(mediaRepository.saveAndFlush(any(MediaFile.class))).thenThrow(new IllegalStateException("database failure"));

        assertThrows(IllegalStateException.class,
                () -> mediaService.upload(familyMemberId, file, MediaCategory.GALLERY_IMAGE, null));

        verify(mediaStorageService).store(anyString(), same(file));
        verify(mediaStorageService).delete(anyString());
    }

    @Test
    void uploadRejectsFamilyMemberNotOwnedByCurrentUserOrSoftDeleted() {
        when(familyMemberRepository.findByIdAndOwner_IdAndDeletedAtIsNull(familyMemberId, ownerId))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> mediaService.upload(familyMemberId, jpeg("photo.jpg"), MediaCategory.PROFILE_PHOTO, null));
        verify(mediaStorageService, never()).store(anyString(), any());
    }

    @Test
    void getFamilyMemberMediaReturnsOnlyRepositoryResultsForCurrentOwner() {
        MediaFile file = mediaFile(mediaId, "stored-key", MediaCategory.GALLERY_IMAGE, false);
        when(mediaRepository.findAllByOwner_IdAndFamilyMember_IdOrderByCreatedAtDesc(ownerId, familyMemberId))
                .thenReturn(List.of(file));

        List<MediaResponse> result = mediaService.getFamilyMemberMedia(familyMemberId);

        assertEquals(1, result.size());
        assertEquals(mediaId, result.get(0).id());
        assertEquals("stored-key.jpg", result.get(0).originalFilename());
    }

    @Test
    void getFamilyMemberMediaRejectsUnknownOrDeletedFamilyMember() {
        when(familyMemberRepository.findByIdAndOwner_IdAndDeletedAtIsNull(familyMemberId, ownerId))
                .thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> mediaService.getFamilyMemberMedia(familyMemberId));
    }

    @Test
    void downloadReturnsResourceAndStoredMetadata() {
        MediaFile file = mediaFile(mediaId, "stored-key", MediaCategory.GALLERY_IMAGE, false);
        ByteArrayResource resource = new ByteArrayResource(new byte[]{1, 2, 3});
        when(mediaRepository.findByIdAndOwner_Id(mediaId, ownerId)).thenReturn(Optional.of(file));
        when(mediaStorageService.loadAsResource("stored-key")).thenReturn(resource);

        MediaDownload result = mediaService.download(mediaId);

        assertSame(resource, result.resource());
        assertEquals("stored-key.jpg", result.originalFilename());
        assertEquals("image/jpeg", result.contentType());
    }

    @Test
    void downloadRejectsMediaOwnedByAnotherUserOrUnknownMedia() {
        when(mediaRepository.findByIdAndOwner_Id(mediaId, ownerId)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> mediaService.download(mediaId));
        verify(mediaStorageService, never()).loadAsResource(anyString());
    }

    @Test
    void downloadRejectsMediaForSoftDeletedFamilyMember() {
        MediaFile file = mediaFile(mediaId, "stored-key", MediaCategory.GALLERY_IMAGE, false);
        when(mediaRepository.findByIdAndOwner_Id(mediaId, ownerId)).thenReturn(Optional.of(file));
        when(familyMemberRepository.findByIdAndOwner_IdAndDeletedAtIsNull(familyMemberId, ownerId))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> mediaService.download(mediaId));
        verify(mediaStorageService, never()).loadAsResource(anyString());
    }

    @Test
    void deleteRemovesDatabaseRecordAndSchedulesPhysicalCleanupAfterCommit() {
        MediaFile file = mediaFile(mediaId, "stored-key", MediaCategory.GALLERY_IMAGE, false);
        when(mediaRepository.findByIdAndOwner_Id(mediaId, ownerId)).thenReturn(Optional.of(file));
        TransactionSynchronizationManager.initSynchronization();

        mediaService.delete(mediaId);

        verify(mediaRepository).delete(file);
        verify(mediaRepository).flush();
        verify(mediaStorageService, never()).delete(anyString());
        List<TransactionSynchronization> synchronizations = TransactionSynchronizationManager.getSynchronizations();
        synchronizations.forEach(TransactionSynchronization::afterCommit);
        verify(mediaStorageService).delete("stored-key");
    }

    @Test
    void deletingCurrentProfilePhotoPromotesNewestRemainingPhoto() {
        MediaFile current = mediaFile(mediaId, "current-key", MediaCategory.PROFILE_PHOTO, true);
        MediaFile previous = mediaFile(UUID.randomUUID(), "previous-key", MediaCategory.PROFILE_PHOTO, false);
        when(mediaRepository.findByIdAndOwner_Id(mediaId, ownerId)).thenReturn(Optional.of(current));
        when(mediaRepository.findAllByOwner_IdAndFamilyMember_IdAndMediaCategoryOrderByCreatedAtDesc(
                ownerId, familyMemberId, MediaCategory.PROFILE_PHOTO)).thenReturn(List.of(previous));
        TransactionSynchronizationManager.initSynchronization();

        mediaService.delete(mediaId);

        assertTrue(previous.isCurrent());
        verify(mediaRepository).saveAndFlush(previous);
        TransactionSynchronizationManager.getSynchronizations().forEach(TransactionSynchronization::afterCommit);
        verify(mediaStorageService).delete("current-key");
    }

    @Test
    void deletingNonCurrentMediaDoesNotQueryForPhotoPromotion() {
        MediaFile file = mediaFile(mediaId, "gallery-key", MediaCategory.GALLERY_IMAGE, false);
        when(mediaRepository.findByIdAndOwner_Id(mediaId, ownerId)).thenReturn(Optional.of(file));
        TransactionSynchronizationManager.initSynchronization();

        mediaService.delete(mediaId);

        verify(mediaRepository, never()).findAllByOwner_IdAndFamilyMember_IdAndMediaCategoryOrderByCreatedAtDesc(
                any(), any(), any());
        TransactionSynchronizationManager.getSynchronizations().forEach(TransactionSynchronization::afterCommit);
    }

    @Test
    void deleteRejectsMediaNotOwnedByCurrentUser() {
        when(mediaRepository.findByIdAndOwner_Id(mediaId, ownerId)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> mediaService.delete(mediaId));
        verify(mediaRepository, never()).delete(any());
    }

    private MediaFile mediaFile(UUID id, String storageKey, MediaCategory category, boolean current) {
        MediaFile file = new MediaFile();
        ReflectionTestUtils.setField(file, "id", id);
        file.setOwner(owner);
        file.setFamilyMember(familyMember);
        file.setStorageKey(storageKey);
        file.setOriginalFilename(storageKey + (category == MediaCategory.PROFILE_PHOTO ? ".jpg" : ".jpg"));
        file.setContentType("image/jpeg");
        file.setFileSizeBytes(3);
        file.setMediaCategory(category);
        file.setCurrent(current);
        return file;
    }

    private MockMultipartFile jpeg(String filename) {
        return new MockMultipartFile("file", filename, "image/jpeg", new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0x00});
    }

    private MockMultipartFile png(String filename) {
        return new MockMultipartFile("file", filename, "image/png",
                new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A});
    }
}
