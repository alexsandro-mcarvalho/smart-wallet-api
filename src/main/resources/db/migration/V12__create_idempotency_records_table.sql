CREATE TABLE idempotency_records (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    idempotency_key VARCHAR(255) NOT NULL,
    payload_hash VARCHAR(64) NOT NULL,
    idempotency_status VARCHAR(20) NOT NULL,
    response_status_code INTEGER,
    response_body TEXT,
    expires_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    user_id BIGINT NOT NULL,

    CONSTRAINT fk_idempotency_records_user
        FOREIGN KEY (user_id)
        REFERENCES users(id),

    CONSTRAINT uk_idempotency_records_key_user
        UNIQUE (idempotency_key, user_id)
);
