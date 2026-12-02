
package com.familymanager.modules.familymember.service;

import com.familymanager.modules.familymember.dto.request.CreateFamilyMemberRequest;
import com.familymanager.modules.familymember.dto.request.UpdateFamilyMemberRequest;
import com.familymanager.modules.familymember.dto.response.FamilyMemberResponse;

import java.util.List;
import java.util.UUID;

public interface FamilyMemberService {

    FamilyMemberResponse createSelf(
            CreateFamilyMemberRequest request
    );

    FamilyMemberResponse create(
            CreateFamilyMemberRequest request
    );

    List<FamilyMemberResponse> getAll();

    FamilyMemberResponse getById(UUID memberId);

    FamilyMemberResponse getSelf();

    FamilyMemberResponse update(
            UUID memberId,
            UpdateFamilyMemberRequest request
    );

    void delete(UUID memberId);

    FamilyMemberResponse restore(UUID memberId);
}
