package com.whut.lostfound.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.whut.lostfound.config.JwtAuthFilter;
import com.whut.lostfound.dto.ClaimRequest;
import com.whut.lostfound.entity.Claim;
import com.whut.lostfound.service.ClaimService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 认领控制器 Web 层测试：验证接口路由、身份透传与鉴权分支。
 */
@WebMvcTest(controllers = ClaimController.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE, classes = JwtAuthFilter.class))
@AutoConfigureMockMvc(addFilters = false)
class ClaimControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ClaimService claimService;

    @Test
    void create_withoutIdentity_returns401() throws Exception {
        ClaimRequest req = new ClaimRequest();
        req.setFoundItemId(10L);

        mockMvc.perform(post("/api/claims")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(401));
    }

    @Test
    void create_withIdentity_success() throws Exception {
        Claim claim = new Claim();
        claim.setId(1L);
        when(claimService.create(eq(1L), any(ClaimRequest.class))).thenReturn(claim);

        ClaimRequest req = new ClaimRequest();
        req.setFoundItemId(10L);

        mockMvc.perform(post("/api/claims")
                        .requestAttr("userId", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1));
    }

    @Test
    void mine_returnsList() throws Exception {
        when(claimService.listByApplicant(1L)).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/claims/mine").requestAttr("userId", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void approve_invokesReview() throws Exception {
        mockMvc.perform(put("/api/claims/5/approve").requestAttr("userId", 2L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
        verify(claimService).review(2L, 5L, true);
    }

    @Test
    void reject_withoutIdentity_returns401() throws Exception {
        mockMvc.perform(put("/api/claims/5/reject"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(401));
    }

    @Test
    void confirmReturn_invokesService() throws Exception {
        mockMvc.perform(put("/api/claims/5/return").requestAttr("userId", 2L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
        verify(claimService).confirmReturn(2L, 5L);
    }
}
