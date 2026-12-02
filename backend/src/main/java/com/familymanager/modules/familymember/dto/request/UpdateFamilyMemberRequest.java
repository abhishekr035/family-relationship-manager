
package com.familymanager.modules.familymember.dto.request;

import com.familymanager.modules.familymember.enums.Gender;
import com.familymanager.modules.familymember.enums.LivingStatus;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdateFamilyMemberRequest(

        @NotBlank(message = "Full name is required")
        @Size(max = 200)
        String fullName,

        LocalDate dateOfBirth,

        @NotNull(message = "Gender is required")
        Gender gender,

        String address,

        @Size(max = 30)
        String phoneNumber,

        @Email(message = "Please provide a valid email address")
        @Size(max = 255)
        String email,

        @Size(max = 200)
        String placeOfBirth,

        @Size(max = 200)
        String nativePlace,

        @Size(max = 150)
        String occupation,

        @Size(max = 150)
        String education,

        @Size(max = 10)
        String bloodGroup,

        @NotNull(message = "Living status is required")
        LivingStatus livingStatus,

        LocalDate dateOfDeath,

        String notes
) {
}
