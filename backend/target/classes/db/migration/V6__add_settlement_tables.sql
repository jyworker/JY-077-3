CREATE SEQUENCE IF NOT EXISTS settlement_batch_seq START WITH 1 INCREMENT BY 1;

CREATE SEQUENCE IF NOT EXISTS settlement_result_seq START WITH 1 INCREMENT BY 1;

CREATE SEQUENCE IF NOT EXISTS reconciliation_diff_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE settlement_batch
(
    id              BIGINT                      NOT NULL,
    batch_id        VARCHAR(64)                 NOT NULL,
    settlement_date DATE                        NOT NULL,
    status          VARCHAR(20)                 NOT NULL,
    total_records   INT                         NOT NULL DEFAULT 0,
    success_count   INT                         NOT NULL DEFAULT 0,
    fail_count      INT                         NOT NULL DEFAULT 0,
    checkpoint      INT                         NOT NULL DEFAULT 0,
    retry_count     INT                         NOT NULL DEFAULT 0,
    error_message   TEXT,
    started_at      TIMESTAMP WITHOUT TIME ZONE,
    completed_at    TIMESTAMP WITHOUT TIME ZONE,
    created_at      TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_settlement_batch PRIMARY KEY (id)
);

CREATE TABLE settlement_result
(
    id              BIGINT                      NOT NULL,
    batch_id        VARCHAR(64)                 NOT NULL,
    settlement_date DATE                        NOT NULL,
    wallet_id       BIGINT                      NOT NULL,
    total_debit     DECIMAL                     NOT NULL DEFAULT 0,
    total_credit    DECIMAL                     NOT NULL DEFAULT 0,
    net_amount      DECIMAL                     NOT NULL DEFAULT 0,
    tx_count        INT                         NOT NULL DEFAULT 0,
    created_at      TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_settlement_result PRIMARY KEY (id)
);

CREATE TABLE reconciliation_diff
(
    id                BIGINT                      NOT NULL,
    batch_id          VARCHAR(64)                 NOT NULL,
    settlement_date   DATE                        NOT NULL,
    transaction_id    BIGINT,
    wallet_id         BIGINT,
    diff_type         VARCHAR(30)                 NOT NULL,
    expected_amount   DECIMAL,
    actual_amount     DECIMAL,
    diff_amount       DECIMAL,
    error_detail      TEXT,
    resolved          BOOLEAN                     NOT NULL DEFAULT FALSE,
    created_at        TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT pk_reconciliation_diff PRIMARY KEY (id)
);

ALTER TABLE settlement_batch
    ADD CONSTRAINT uc_settlement_batch_batch_id UNIQUE (batch_id);

ALTER TABLE settlement_batch
    ADD CONSTRAINT uc_settlement_batch_date UNIQUE (settlement_date);

CREATE INDEX idx_settlement_batch_status ON settlement_batch (status);

CREATE INDEX idx_settlement_result_batch_id ON settlement_result (batch_id);

CREATE INDEX idx_settlement_result_wallet_id ON settlement_result (wallet_id);

CREATE INDEX idx_settlement_result_date ON settlement_result (settlement_date);

CREATE UNIQUE INDEX uc_settlement_result_batch_wallet ON settlement_result (batch_id, wallet_id);

CREATE INDEX idx_reconciliation_diff_batch_id ON reconciliation_diff (batch_id);

CREATE INDEX idx_reconciliation_diff_resolved ON reconciliation_diff (resolved);

CREATE INDEX idx_reconciliation_diff_type ON reconciliation_diff (diff_type);

CREATE INDEX idx_transaction_created_at ON transaction (created_at);

CREATE INDEX idx_transaction_status ON transaction (status);
