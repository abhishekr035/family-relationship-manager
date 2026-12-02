
package com.familymanager.modules.marriage.service;

import com.familymanager.modules.marriage.dto.request.CreateMarriageRequest;
import com.familymanager.modules.marriage.dto.request.UpdateMarriageRequest;
import com.familymanager.modules.marriage.dto.response.MarriageResponse;

import java.util.List;
import java.util.UUID;

public interface MarriageService {

    MarriageResponse create(CreateMarriageRequest request);

    MarriageResponse update(
            UUID marriageId,
            UpdateMarriageRequest request
    );

    List<MarriageResponse> getAll();

    MarriageResponse getById(UUID marriageId);

    void delete(UUID marriageId);
}
