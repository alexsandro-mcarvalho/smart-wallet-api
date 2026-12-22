package com.project.smart_wallet.controller;

import static com.project.smart_wallet.testDataBuilder.domain.UserBuilder.aUser;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.project.smart_wallet.config.WithWebMvcMocks;
import com.project.smart_wallet.domain.User;
import com.project.smart_wallet.repository.UserRepository;
import com.project.smart_wallet.service.AuthService;
import com.project.smart_wallet.service.security.TokenService;
import jakarta.servlet.http.Cookie;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

@WebMvcTest(AuthController.class)
@WithWebMvcMocks
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private UserRepository userRepository;

    @MockitoBean
    private AuthService authService;

    @Test
    @DisplayName("me should return 200 OK with the authenticated user's username and email")
    void shouldReturnAuthenticatedUserWhenAccessTokenIsValid() throws Exception {
        User user = aUser().build();
        when(tokenService.validateToken(anyString())).thenReturn("1");
        when(userRepository.findById(anyLong())).thenReturn(Optional.of(user));

        mockMvc.perform(get("/api/v1/auth/me").cookie(new Cookie("accessToken", "valid-token")))
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.username").value(user.getUsername()))
                .andExpect(jsonPath("$.email").value(user.getEmail()));
    }

    @Test
    @DisplayName("me should return 403 Forbidden when the user is not authenticated")
    void shouldReturnForbiddenWhenUserIsNotAuthenticated() throws Exception {
        mockMvc.perform(get("/api/v1/auth/me")).andExpect(status().isForbidden());
    }
}
