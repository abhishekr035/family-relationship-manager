package com.familymanager.modules.media.service;

import com.familymanager.modules.media.dto.MediaDownload;
import com.familymanager.modules.media.dto.MediaResponse;
import com.familymanager.modules.media.enums.MediaCategory;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface MediaService {

    MediaResponse upload(
            UUID familyMemberId,
            MultipartFile file,
            MediaCategory category,
            String altText
    );

    List<MediaResponse> getFamilyMemberMedia(UUID familyMemberId);

    MediaDownload download(UUID mediaId);

    void delete(UUID mediaId);
}