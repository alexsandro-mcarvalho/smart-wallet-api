package com.project.smart_wallet.interceptor;

import com.project.smart_wallet.annotation.Idempotent;
import com.project.smart_wallet.cache.dto.IdempotencyCacheEntry;
import com.project.smart_wallet.domain.IdempotencyRecord;
import com.project.smart_wallet.domain.IdempotencyStatus;
import com.project.smart_wallet.exception.ConflictException;
import com.project.smart_wallet.exception.PreconditionFailedException;
import com.project.smart_wallet.service.IdempotencyService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.lang.reflect.Method;

@Configuration
@RequiredArgsConstructor
public class IdempotencyInterceptor implements HandlerInterceptor {

    private final IdempotencyService idempotencyService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (handler instanceof HandlerMethod handlerMethod) {

            Method method = handlerMethod.getMethod();

            if (!method.isAnnotationPresent(Idempotent.class)) {
                return true;
            }

            String idempotencyKey = request.getHeader("Idempotency-Key");

            if (idempotencyKey == null || idempotencyKey.isBlank()) {
                throw new PreconditionFailedException("Idempotency-Key não informado.");
            }

            byte[] body = request.getInputStream().readAllBytes();
            String payloadHash = idempotencyService.generatePayloadHash(body);

            int acquiredLock = idempotencyService.markAsProcessing(idempotencyKey, payloadHash);

            if (acquiredLock == 1) {
                request.setAttribute("idempotencyLockAcquired", true);
                return true;
            }

            IdempotencyRecord idempotencyRecord = idempotencyService.getIdempotencyRecord(idempotencyKey);

            if (!idempotencyRecord.getPayloadHash().equals(payloadHash)) {
                throw new ConflictException("Idempotency-Key já utilizada para outra requisição.");
            }

            if (idempotencyRecord.getIdempotencyStatus() == IdempotencyStatus.PROCESSING) {
                throw new ConflictException("Já existe uma requisição em processamento.");
            }

            String idempotencyResponse = idempotencyRecord.getResponseBody();

            response.setStatus(idempotencyRecord.getResponseStatusCode());

            if (idempotencyResponse != null) {
                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                response.getWriter().write(idempotencyResponse);
            }

            return false;
        }

        return true;
    }

    @Override
    public void afterCompletion(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler,
            @Nullable Exception ex
    ) throws Exception {
        if (handler instanceof HandlerMethod handlerMethod) {
            Method method = handlerMethod.getMethod();

            if (method.isAnnotationPresent(Idempotent.class) && ex != null) {
                String idempotencyKey = request.getHeader("Idempotency-Key");

                idempotencyService.markAsFailed(idempotencyKey);
            }
        }
    }
}
