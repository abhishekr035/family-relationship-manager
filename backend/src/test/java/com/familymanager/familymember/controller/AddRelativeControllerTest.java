
package com.familymanager.familymember.controller;

import com.familymanager.common.exception.GlobalExceptionHandler;
import com.familymanager.modules.familymember.controller.AddRelativeController;
import com.familymanager.modules.familymember.dto.response.AddRelativeResponse;
import com.familymanager.modules.familymember.dto.response.FamilyMemberResponse;
import com.familymanager.modules.familymember.enums.Gender;
import com.familymanager.modules.familymember.enums.LivingStatus;
import com.familymanager.modules.familymember.enums.RelativeType;
import com.familymanager.modules.familymember.service.AddRelativeService;
import com.familymanager.security.CustomUserDetailsService;
import com.familymanager.security.JwtAuthenticationFilter;
import com.familymanager.security.JwtService;
import com.familymanager.security.RestAuthenticationEntryPoint;
import com.familymanager.security.SecurityConfig;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AddRelativeController.class)
@Import({
        SecurityConfig.class,
        JwtAuthenticationFilter.class,
        RestAuthenticationEntryPoint.class,
        GlobalExceptionHandler.class
})
class AddRelativeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AddRelativeService addRelativeService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    private final UUID selectedMemberId = UUID.randomUUID();
    private final UUID relativeId = UUID.randomUUID();

    private static final String TOKEN = "test-jwt-token";
    private static final String EMAIL = "relative.test@example.com";

    private void authenticate() {

        when(jwtService.isTokenValid(TOKEN, EMAIL))
                .thenReturn(true);

        when(jwtService.extractUsername(TOKEN))
                .thenReturn(EMAIL);

        when(customUserDetailsService.loadUserByUsername(EMAIL))
                .thenReturn(
                        org.springframework.security.core.userdetails.User
                                .withUsername(EMAIL)
                                .password("encoded-password")
                                .authorities("ROLE_USER")
                                .build()
                );
    }

    private AddRelativeResponse response() {

        FamilyMemberResponse relative = new FamilyMemberResponse(
                relativeId,
                false,
                "Father",
                LocalDate.of(1965, 1, 1),
                Gender.MALE,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                LivingStatus.ALIVE,
                null,
                null,
                Instant.parse("2026-01-01T00:00:00Z"),
                Instant.parse("2026-01-01T00:00:00Z")
        );

        return new AddRelativeResponse(
                selectedMemberId,
                RelativeType.FATHER,
                relative,
                true,
                null,
                null
        );
    }

    @Test
    void shouldAddRelative() throws Exception {

        authenticate();

        when(addRelativeService.addRelative(
                eq(selectedMemberId),
                any()
        )).thenReturn(response());

        String requestJson = """
                {
                    "relativeType": "FATHER",
                    "newMember": {
                        "fullName": "Father",
                        "dateOfBirth": "1965-01-01",
                        "gender": "MALE"
                    },
                    "parentageType": "BIOLOGICAL"
                }
                """;

        mockMvc.perform(
                        post(
                                "/api/v1/family-members/{memberId}/relatives",
                                selectedMemberId
                        )
                                .header(
                                        "Authorization",
                                        "Bearer " + TOKEN
                                )
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestJson)
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Relative added successfully"))
                .andExpect(jsonPath("$.data.relativeType")
                        .value("FATHER"))
                .andExpect(jsonPath("$.data.relative.fullName")
                        .value("Father"))
                .andExpect(jsonPath("$.data.newlyCreated")
                        .value(true));

        verify(addRelativeService).addRelative(
                eq(selectedMemberId),
                any()
        );
    }

    @Test
    void shouldRejectInvalidRequest() throws Exception {

        authenticate();

        String requestJson = """
                {
                }
                """;

        mockMvc.perform(
                        post(
                                "/api/v1/family-members/{memberId}/relatives",
                                selectedMemberId
                        )
                                .header(
                                        "Authorization",
                                        "Bearer " + TOKEN
                                )
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestJson)
                )
                .andExpect(status().isBadRequest());

        verifyNoInteractions(addRelativeService);
    }
}
