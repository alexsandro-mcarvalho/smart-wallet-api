package com.project.smart_wallet.service;

import com.project.smart_wallet.domain.CustomUser;
import com.project.smart_wallet.domain.User;
import com.project.smart_wallet.exception.NotFoundException;
import com.project.smart_wallet.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public User getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (authentication == null) {
            throw new RuntimeException();
        }

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new NotFoundException("Usuário não encontrado"));
    }

    public Long getAuthenticatedUserId() {
        Authentication authentication = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUser user)) {
            throw new AuthenticationCredentialsNotFoundException("Usuário não autenticado");
        }

        return user.getId();
    }
}
