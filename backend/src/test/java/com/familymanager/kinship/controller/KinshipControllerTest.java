
package com.familymanager.kinship.controller;

import com.familymanager.modules.kinship.controller.KinshipController;
import com.familymanager.modules.kinship.dto.KinshipResult;
import com.familymanager.modules.kinship.enums.KinshipType;
import com.familymanager.modules.kinship.service.KinshipService;
import com.familymanager.security.CurrentUserService;
import com.familymanager.security.CustomUserDetailsService;
import com.familymanager.security.JwtAuthenticationFilter;
import com.familymanager.security.JwtService;
import com.familymanager.security.RestAuthenticationEntryPoint;
import com.familymanager.security.SecurityConfig;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.User;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(KinshipController.class)
@Import({
        SecurityConfig.class,
        JwtAuthenticationFilter.class,
        RestAuthenticationEntryPoint.class
})
class KinshipControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private KinshipService kinshipService;

    @MockitoBean
    private CurrentUserService currentUserService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService userDetailsService;

    private final UUID userId = UUID.randomUUID();
    private final UUID selfId = UUID.randomUUID();

    private static final String TOKEN = "valid-test-token";
    private static final String EMAIL = "test@example.com";

    @BeforeEach
    void setUp() {

        when(jwtService.extractUsername(TOKEN))
                .thenReturn(EMAIL);

        when(userDetailsService.loadUserByUsername(EMAIL))
                .thenReturn(
                        User.withUsername(EMAIL)
                                .password("test-password")
                                .authorities("ROLE_USER")
                                .build()
                );

        when(jwtService.isTokenValid(TOKEN, EMAIL))
                .thenReturn(true);

        when(currentUserService.getCurrentUserId())
                .thenReturn(userId);
    }

    @Test
    void shouldReturnKinshipForAuthenticatedUser() throws Exception {

        List<KinshipResult> results = List.of(
                new KinshipResult(
                        selfId,
                        "Self",
                        List.of(KinshipType.SELF)
                )
        );

        when(kinshipService.calculateKinship(userId))
                .thenReturn(results);

        mockMvc.perform(
                        get("/api/v1/kinship")
                                .header(
                                        "Authorization",
                                        "Bearer " + TOKEN
                                )
                                .accept(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Kinship relationships calculated successfully"))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].memberId")
                        .value(selfId.toString()))
                .andExpect(jsonPath("$.data[0].fullName")
                        .value("Self"))
                .andExpect(jsonPath("$.data[0].relationships[0]")
                        .value("SELF"))
                .andExpect(jsonPath("$.timestamp").exists());

        verify(currentUserService).getCurrentUserId();
        verify(kinshipService).calculateKinship(userId);
    }

    @Test
    void shouldRejectRequestWithoutAuthentication() throws Exception {

        mockMvc.perform(
                        get("/api/v1/kinship")
                                .accept(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Unauthorized"))
                .andExpect(jsonPath("$.message")
                        .value("Authentication is required or the access token is invalid"))
                .andExpect(jsonPath("$.path")
                        .value("/api/v1/kinship"));

        verifyNoInteractions(currentUserService, kinshipService);
    }

    @Test
    void shouldRejectRequestWithInvalidToken() throws Exception {

        when(jwtService.extractUsername("invalid-token"))
                .thenThrow(new io.jsonwebtoken.JwtException(
                        "Invalid token"
                ));

        mockMvc.perform(
                        get("/api/v1/kinship")
                                .header(
                                        "Authorization",
                                        "Bearer invalid-token"
                                )
                                .accept(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message")
                        .value("Authentication is required or the access token is invalid"));

        verifyNoInteractions(currentUserService, kinshipService);
    }
}
