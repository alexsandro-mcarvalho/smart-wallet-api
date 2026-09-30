package com.project.smart_wallet.repository;

import com.project.smart_wallet.domain.IdempotencyRecord;
import com.project.smart_wallet.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

public interface IdempotencyRecordRepository extends JpaRepository<IdempotencyRecord, Long> {

//    Optional<IdempotencyRecord> findByIdempotencyKey(String idempotencyKey);

    @Modifying
    @Transactional
    @Query(value = """
            INSERT INTO idempotency_records
                (idempotency_key, payload_hash, expires_at, idempotency_status, user_id)
            VALUES
                (:idempotencyKey, :payloadHash, :expiresAt, 'PROCESSING')
            ON CONFLICT (idempotency_key) DO NOTHING
            """, nativeQuery = true)
    int saveIfAbsent(@Param("idempotencyKey") String idempotencyKey,
                     @Param("payloadHash") String payloadHash,
                     @Param("expiresAt") Instant expiresAt,
                     @Param("user_id") Long userId
    );

    Optional<IdempotencyRecord> findByIdempotencyKeyAndUserId(String idempotencyKey, Long userId);

    void deleteByIdempotencyKeyAndUserId(String idempotencyKey, Long userId);
}
