package com.project.smart_wallet.config;

import com.project.smart_wallet.config.security.SecurityConfig;
import com.project.smart_wallet.repository.UserRepository;
import com.project.smart_wallet.service.IdempotencyService;
import com.project.smart_wallet.service.security.TokenService;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Import(SecurityConfig.class)
@MockitoBean(types = {UserRepository.class, TokenService.class, IdempotencyService.class})
public @interface WithWebMvcMocks {}
