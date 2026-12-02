
package com.familymanager.modules.familymember.service;

import com.familymanager.modules.familymember.dto.request.AddRelativeRequest;
import com.familymanager.modules.familymember.dto.response.AddRelativeResponse;

import java.util.UUID;

public interface AddRelativeService {

    AddRelativeResponse addRelative(
            UUID selectedMemberId,
            AddRelativeRequest request
    );
}
