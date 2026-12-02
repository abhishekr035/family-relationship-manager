package com.familymanager.modules.media.controller;

import com.familymanager.common.response.ApiResponse;
import com.familymanager.modules.media.dto.MediaDownload;
import com.familymanager.modules.media.dto.MediaResponse;
import com.familymanager.modules.media.enums.MediaCategory;
import com.familymanager.modules.media.service.MediaService;

import jakarta.validation.constraints.NotNull;

import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/media")
@Validated
public class MediaController {

    private final MediaService mediaService;

    public MediaController(MediaService mediaService) {
        this.mediaService = mediaService;
    }

    @PostMapping(
            value = "/family-members/{familyMemberId}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<ApiResponse<MediaResponse>> upload(
            @PathVariable UUID familyMemberId,
            @RequestPart("file") @NotNull MultipartFile file,
            @RequestParam MediaCategory category,
            @RequestParam(required = false) String altText
    ) {
        MediaResponse response = mediaService.upload(
                familyMemberId,
                file,
                category,
                altText
        );

        return ResponseEntity.status(201).body(
                ApiResponse.success("Media uploaded successfully", response)
        );
    }

    @GetMapping("/family-members/{familyMemberId}")
    public ResponseEntity<ApiResponse<List<MediaResponse>>> getFamilyMemberMedia(
            @PathVariable UUID familyMemberId
    ) {
        List<MediaResponse> response =
                mediaService.getFamilyMemberMedia(familyMemberId);

        return ResponseEntity.ok(
                ApiResponse.success("Media retrieved successfully", response)
        );
    }

    @GetMapping("/{mediaId}/download")
    public ResponseEntity<Resource> download(
            @PathVariable UUID mediaId
    ) {
        MediaDownload download = mediaService.download(mediaId);

        MediaType contentType = MediaType.APPLICATION_OCTET_STREAM;

        try {
            contentType = MediaType.parseMediaType(download.contentType());
        } catch (IllegalArgumentException ignored) {
            // Use application/octet-stream for an unrecognized content type.
        }

        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(download.originalFilename(), StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .contentType(contentType)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        disposition.toString()
                )
                .body(download.resource());
    }

    @DeleteMapping("/{mediaId}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable UUID mediaId
    ) {
        mediaService.delete(mediaId);

        return ResponseEntity.ok(
                ApiResponse.success("Media deleted successfully", null)
        );
    }
}