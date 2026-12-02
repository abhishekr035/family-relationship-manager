package com.familymanager.modules.media.dto;

import org.springframework.core.io.Resource;

public record MediaDownload(
        Resource resource,
        String originalFilename,
        String contentType
) {
}