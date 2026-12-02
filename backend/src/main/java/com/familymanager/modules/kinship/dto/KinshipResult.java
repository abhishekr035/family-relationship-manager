package com.familymanager.modules.kinship.dto;

import com.familymanager.modules.kinship.enums.KinshipType;

import java.util.List;
import java.util.UUID;

public record KinshipResult(
        UUID memberId,
        String fullName,
        List<KinshipType> relationships
) {
}