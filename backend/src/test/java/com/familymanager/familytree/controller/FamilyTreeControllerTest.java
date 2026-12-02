package com.familymanager.familytree.controller;

import com.familymanager.modules.familytree.controller.FamilyTreeController;
import com.familymanager.modules.familytree.dto.FamilyTreeResponse;
import com.familymanager.modules.familytree.service.FamilyTreeService;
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

@WebMvcTest(FamilyTreeController.class)
@Import({
        SecurityConfig.class,
        JwtAuthenticationFilter.class,
        RestAuthenticationEntryPoint.class
})
class FamilyTreeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FamilyTreeService familyTreeService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService userDetailsService;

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
    }

    @Test
    void shouldReturnFamilyTreeForAuthenticatedUser() throws Exception {
        FamilyTreeResponse response = new FamilyTreeResponse(
                selfId,
                List.of(),
                List.of(),
                List.of()
        );

        when(familyTreeService.getFamilyTree()).thenReturn(response);

        mockMvc.perform(
                        get("/api/v1/family-tree")
                                .header("Authorization", "Bearer " + TOKEN)
                                .accept(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Family tree retrieved successfully"))
                .andExpect(jsonPath("$.data.rootMemberId")
                        .value(selfId.toString()))
                .andExpect(jsonPath("$.data.members").isArray())
                .andExpect(jsonPath("$.data.relationships").isArray())
                .andExpect(jsonPath("$.data.marriages").isArray())
                .andExpect(jsonPath("$.timestamp").exists());

        verify(familyTreeService).getFamilyTree();
    }

    @Test
    void shouldRejectRequestWithoutAuthentication() throws Exception {
        mockMvc.perform(
                        get("/api/v1/family-tree")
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
                .andExpect(jsonPath("$.path").value("/api/v1/family-tree"));

        verifyNoInteractions(familyTreeService);
    }

    @Test
    void shouldRejectRequestWithInvalidToken() throws Exception {
        when(jwtService.extractUsername("invalid-token"))
                .thenThrow(new io.jsonwebtoken.JwtException("Invalid token"));

        mockMvc.perform(
                        get("/api/v1/family-tree")
                                .header("Authorization", "Bearer invalid-token")
                                .accept(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message")
                        .value("Authentication is required or the access token is invalid"));

        verifyNoInteractions(familyTreeService);
    }
}
