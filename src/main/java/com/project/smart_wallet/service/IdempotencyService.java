package com.project.smart_wallet.service;

import com.project.smart_wallet.config.properties.IdempotencyProperties;
import com.project.smart_wallet.domain.IdempotencyRecord;
import com.project.smart_wallet.domain.IdempotencyStatus;
import com.project.smart_wallet.repository.IdempotencyRecordRepository;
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

    private final IdempotencyRecordRepository idempotencyRecordRepository;

    private final UserService userService;

    private final Clock clock;

    public int markAsProcessing(String idempotencyKey, String payloadHash) {
        return idempotencyRecordRepository.saveIfAbsent(
                idempotencyKey,
                payloadHash,
                Instant.now(clock).plus(idempotencyProperties.processingTtl()),
                userService.getAuthenticatedUserId()
        );
    }

    public void markAsCompleted(String idempotencyKey, HttpStatusCode statusCode, String body) {
        IdempotencyRecord idempotencyRecord = idempotencyRecordRepository.findByIdempotencyKeyAndUserId(
                idempotencyKey,
                userService.getAuthenticatedUserId()
        ).orElseThrow(() -> new IllegalStateException("Registro de idempotência não encontrado"));

        idempotencyRecord.setResponseStatusCode(statusCode.value());
        idempotencyRecord.setIdempotencyStatus(IdempotencyStatus.COMPLETED);
        idempotencyRecord.setResponseBody(body);
        idempotencyRecord.setExpiresAt(Instant.now(clock).plus(idempotencyProperties.completedTtl()));

        idempotencyRecordRepository.save(idempotencyRecord);
    }

    public void markAsFailed(String idempotencyKey) {
        idempotencyRecordRepository.deleteByIdempotencyKeyAndUserId(
                idempotencyKey,
                userService.getAuthenticatedUserId()
        );
    }

    public IdempotencyRecord getIdempotencyRecord(String idempotencyKey) {
        return idempotencyRecordRepository.findByIdempotencyKeyAndUserId(
                idempotencyKey,
                userService.getAuthenticatedUserId()
        ).orElseThrow(() -> new IllegalStateException("Registro de idempotência não encontrado"));
    }

    public String generatePayloadHash(byte[] body) throws NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] encodedHash = digest.digest(body);

        return HexFormat.of().formatHex(encodedHash);
    }
}
