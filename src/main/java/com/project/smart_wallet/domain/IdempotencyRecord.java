package com.project.smart_wallet.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Duration;
import java.time.Instant;

@Entity
@Table(name = "idempotency_records")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class IdempotencyRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Getter
    private String idempotencyKey;

    @Setter
    @Getter
    @Enumerated(EnumType.STRING)
    private IdempotencyStatus idempotencyStatus;

    @Getter
    private String payloadHash;

    @Setter
    @Getter
    private Integer responseStatusCode;

    @Setter
    @Getter
    private String responseBody;

    @Getter
    private Instant expiresAt;

    private Instant createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    public IdempotencyRecord(String idempotencyKey, String payloadHash, User user, Instant expiresAt) {
        this.idempotencyKey = idempotencyKey;
        this.payloadHash = payloadHash;
        this.user = user;
        this.expiresAt = expiresAt;
    }
}
