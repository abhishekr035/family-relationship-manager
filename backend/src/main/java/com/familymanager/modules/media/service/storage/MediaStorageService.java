package com.familymanager.modules.media.service.storage;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface MediaStorageService {

    void store(String storageKey, MultipartFile file);

    Resource loadAsResource(String storageKey);

    void delete(String storageKey);
}