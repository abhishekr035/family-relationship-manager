
package com.familymanager.modules.familymember.mapper;

import com.familymanager.modules.familymember.dto.request.CreateFamilyMemberRequest;
import com.familymanager.modules.familymember.dto.request.UpdateFamilyMemberRequest;
import com.familymanager.modules.familymember.dto.response.FamilyMemberResponse;
import com.familymanager.modules.familymember.entity.FamilyMember;
import com.familymanager.modules.familymember.enums.LivingStatus;

import org.springframework.stereotype.Component;

@Component
public class FamilyMemberMapper {

    public FamilyMember toEntity(CreateFamilyMemberRequest request) {

        FamilyMember member = new FamilyMember();

        member.setFullName(request.fullName().trim());
        member.setDateOfBirth(request.dateOfBirth());
        member.setGender(request.gender());
        member.setAddress(request.address());
        member.setPhoneNumber(request.phoneNumber());
        member.setEmail(request.email());
        member.setPlaceOfBirth(request.placeOfBirth());
        member.setNativePlace(request.nativePlace());
        member.setOccupation(request.occupation());
        member.setEducation(request.education());
        member.setBloodGroup(request.bloodGroup());
        member.setLivingStatus(
                request.livingStatus() == null
                        ? LivingStatus.ALIVE
                        : request.livingStatus()
        );
        member.setDateOfDeath(request.dateOfDeath());
        member.setNotes(request.notes());

        return member;
    }

    public void updateEntity(
            FamilyMember member,
            UpdateFamilyMemberRequest request
    ) {
        member.setFullName(request.fullName().trim());
        member.setDateOfBirth(request.dateOfBirth());
        member.setGender(request.gender());
        member.setAddress(request.address());
        member.setPhoneNumber(request.phoneNumber());
        member.setEmail(request.email());
        member.setPlaceOfBirth(request.placeOfBirth());
        member.setNativePlace(request.nativePlace());
        member.setOccupation(request.occupation());
        member.setEducation(request.education());
        member.setBloodGroup(request.bloodGroup());
        member.setLivingStatus(request.livingStatus());
        member.setDateOfDeath(request.dateOfDeath());
        member.setNotes(request.notes());
    }

    public FamilyMemberResponse toResponse(FamilyMember member) {

        return new FamilyMemberResponse(
                member.getId(),
                member.isSelf(),
                member.getFullName(),
                member.getDateOfBirth(),
                member.getGender(),
                member.getAddress(),
                member.getPhoneNumber(),
                member.getEmail(),
                member.getPlaceOfBirth(),
                member.getNativePlace(),
                member.getOccupation(),
                member.getEducation(),
                member.getBloodGroup(),
                member.getLivingStatus(),
                member.getDateOfDeath(),
                member.getNotes(),
                member.getCreatedAt(),
                member.getUpdatedAt()
        );
    }
}
