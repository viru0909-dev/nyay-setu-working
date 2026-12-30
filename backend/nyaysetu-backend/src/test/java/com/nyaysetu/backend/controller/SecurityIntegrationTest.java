package com.nyaysetu.backend.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * High-utility integration test suite for authentication-protected backend endpoints.
 * Placed correctly inside the src/test/java directory boundary layer.
 */
@SpringBootTest
@ActiveProfiles("test")
public class SecurityIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    /**
     * Requirement validation check: Unauthenticated requests to protected endpoints 
     * must be rejected (401 Unauthorized, 403 Forbidden, or 302 redirect to OAuth2 login).
     */
    @Test
    public void unauthenticatedAccessToCasesPendingAssignment_ShouldBeRejected() throws Exception {
        mockMvc.perform(get("/api/v1/cases/pending-assignment")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(result -> {
                    int s = result.getResponse().getStatus();
                    assertTrue(s == 401 || s == 403 || s == 302,
                            "Expected unauthenticated request to be rejected, got " + s);
                });
    }

    /**
     * Requirement validation check: Authenticated users lacking proper high-privilege 
     * roles must hit a strict 403 Forbidden interceptor blockage on secure admin paths.
     */
    @Test
    @WithMockUser(roles = "LITIGANT")
    public void litigantAccessToJudgeWorkload_ShouldReturnForbidden() throws Exception {
        mockMvc.perform(get("/api/v1/cases/judge-workload")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    /**
     * Requirement validation check: Authenticated users possessing authorized role mappings 
     * (e.g., ADMIN) must pass structural request-time validation filters smoothly.
     */
    @Test
    @WithMockUser(roles = "ADMIN")
    public void adminAccessToPendingAssignmentCases_ShouldPassAuthorization() throws Exception {
        mockMvc.perform(get("/api/v1/cases/pending-assignment")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    /**
     * Requirement validation check: Unauthenticated traffic trying to upload files to the 
     * case evidence repository must be instantly dropped at the filter perimeter.
     */
    @Test
    public void unauthenticatedAccessToEvidenceUpload_ShouldBeRejected() throws Exception {
        mockMvc.perform(post("/api/v1/cases/123e4567-e89b-12d3-a456-426614174000/evidence")
                .contentType(MediaType.MULTIPART_FORM_DATA_VALUE))
                .andExpect(result -> {
                    int s = result.getResponse().getStatus();
                    assertTrue(s == 401 || s == 403 || s == 302,
                            "Expected unauthenticated request to be rejected, got " + s);
                });
    }
}
