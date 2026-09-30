package com.project.smart_wallet.service;

import com.project.smart_wallet.cache.IdempotencyCache;
import com.project.smart_wallet.cache.dto.IdempotencyCacheEntry;
import com.project.smart_wallet.cache.key.IdempotencyCacheKey;
import com.project.smart_wallet.config.properties.IdempotencyProperties;
import com.project.smart_wallet.domain.IdempotencyRecord;
import com.project.smart_wallet.domain.IdempotencyStatus;
import com.project.smart_wallet.domain.User;
import com.project.smart_wallet.repository.IdempotencyRecordRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.Instant;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class IdempotencyService {

    private final IdempotencyProperties idempotencyProperties;

    private final IdempotencyCache idempotencyCache;

    private final IdempotencyRecordRepository idempotencyRecordRepository;

    private final UserService userService;

    private final Clock clock;

    public int markAsProcessing(String idempotencyKey, String payloadHash) {
        Long userId = userService.getAuthenticatedUserId();

        return idempotencyRecordRepository.saveIfAbsent(
                idempotencyKey,
                payloadHash,
                Instant.now(clock).plus(idempotencyProperties.processingTtl()),
                userId
        );
    }

    public void markAsCompleted(String redisKey, HttpStatusCode statusCode, String body) {
        IdempotencyCacheEntry idempotencyCacheEntry = idempotencyCache.get(redisKey);
        idempotencyCacheEntry.setStatusCode(statusCode.value());
        idempotencyCacheEntry.setIdempotencyStatus(IdempotencyStatus.COMPLETED);
        idempotencyCacheEntry.setResponse(body);

        idempotencyCache.save(redisKey, idempotencyCacheEntry, idempotencyProperties.completedTtl());
    }

    public void markAsFailed(String idempotencyKey) {
        Long userId = userService.getAuthenticatedUserId();

        idempotencyRecordRepository.deleteByIdempotencyKeyAndUserId(idempotencyKey, userId);
    }

    public IdempotencyRecord getIdempotencyRecord(String idempotencyKey) {
        Long userId = userService.getAuthenticatedUserId();

        return idempotencyRecordRepository.findByIdempotencyKeyAndUserId(idempotencyKey, userId)
                .orElseThrow(() -> new IllegalStateException(
                        "Registro de idempotência não encontrado"
                ));
    }

    public String generatePayloadHash(byte[] body) throws NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] encodedHash = digest.digest(body);

        return HexFormat.of().formatHex(encodedHash);
    }
}
