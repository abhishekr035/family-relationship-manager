
package com.familymanager.modules.marriage.mapper;

import com.familymanager.modules.marriage.dto.response.MarriageResponse;
import com.familymanager.modules.marriage.entity.Marriage;

import org.springframework.stereotype.Component;

@Component
public class MarriageMapper {

    public MarriageResponse toResponse(Marriage marriage) {

        return new MarriageResponse(
                marriage.getId(),

                marriage.getPartnerOne().getId(),
                marriage.getPartnerOne().getFullName(),

                marriage.getPartnerTwo().getId(),
                marriage.getPartnerTwo().getFullName(),

                marriage.getMarriageDate(),
                marriage.getEndDate(),

                marriage.getMarriageStatus(),

                marriage.getNotes(),

                marriage.getCreatedAt(),
                marriage.getUpdatedAt()
        );
    }
}
