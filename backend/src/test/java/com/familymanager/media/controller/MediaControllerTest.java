package com.familymanager.media.controller;

import com.familymanager.modules.media.controller.MediaController;
import com.familymanager.modules.media.dto.MediaDownload;
import com.familymanager.modules.media.dto.MediaResponse;
import com.familymanager.modules.media.enums.MediaCategory;
import com.familymanager.modules.media.service.MediaService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MediaControllerTest {

    @Mock private MediaService mediaService;
    @InjectMocks private MediaController mediaController;

    @Test
    void uploadReturnsCreatedResponseAndDelegatesRequest() {
        UUID memberId = UUID.randomUUID();
        MediaResponse expected = response(memberId, MediaCategory.PROFILE_PHOTO, true);
        MockMultipartFile file = new MockMultipartFile("file", "profile.jpg", "image/jpeg", new byte[]{1});
        when(mediaService.upload(memberId, file, MediaCategory.PROFILE_PHOTO, "Profile"))
                .thenReturn(expected);

        var result = mediaController.upload(memberId, file, MediaCategory.PROFILE_PHOTO, "Profile");

        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertNotNull(result.getBody());
        assertTrue(result.getBody().success());
        assertEquals("Media uploaded successfully", result.getBody().message());
        assertEquals(expected, result.getBody().data());
        verify(mediaService).upload(memberId, file, MediaCategory.PROFILE_PHOTO, "Profile");
    }

    @Test
    void getFamilyMemberMediaReturnsOkResponse() {
        UUID memberId = UUID.randomUUID();
        List<MediaResponse> expected = List.of(response(memberId, MediaCategory.GALLERY_IMAGE, false));
        when(mediaService.getFamilyMemberMedia(memberId)).thenReturn(expected);

        var result = mediaController.getFamilyMemberMedia(memberId);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals("Media retrieved successfully", result.getBody().message());
        assertEquals(expected, result.getBody().data());
    }

    @Test
    void downloadReturnsResourceContentTypeAndAttachmentFilename() {
        UUID mediaId = UUID.randomUUID();
        ByteArrayResource resource = new ByteArrayResource(new byte[]{1, 2, 3});
        when(mediaService.download(mediaId)).thenReturn(new MediaDownload(resource, "profile photo.jpg", "image/jpeg"));

        var result = mediaController.download(mediaId);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(MediaType.IMAGE_JPEG, result.getHeaders().getContentType());
        assertEquals(resource, result.getBody());
        assertTrue(result.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION).contains("attachment"));
        assertTrue(result.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION).contains("profile photo.jpg"));
    }

    @Test
    void downloadUsesOctetStreamForUnrecognizedContentType() {
        UUID mediaId = UUID.randomUUID();
        ByteArrayResource resource = new ByteArrayResource(new byte[]{1});
        when(mediaService.download(mediaId)).thenReturn(new MediaDownload(resource, "unknown.bin", "not a valid content type"));

        var result = mediaController.download(mediaId);

        assertEquals(MediaType.APPLICATION_OCTET_STREAM, result.getHeaders().getContentType());
    }

    @Test
    void deleteReturnsOkAndDelegatesRequest() {
        UUID mediaId = UUID.randomUUID();

        var result = mediaController.delete(mediaId);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals("Media deleted successfully", result.getBody().message());
        assertNull(result.getBody().data());
        verify(mediaService).delete(mediaId);
    }

    private MediaResponse response(UUID memberId, MediaCategory category, boolean current) {
        return new MediaResponse(UUID.randomUUID(), memberId, "photo.jpg", "image/jpeg", 128,
                category, current, "Alt text", Instant.now(), Instant.now());
    }
}
