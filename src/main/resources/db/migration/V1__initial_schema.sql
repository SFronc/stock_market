CREATE TABLE bank_stock (
    name varchar(128) PRIMARY KEY,
    quantity BIGINT NOT NULL CHECK ( quantity >= 0 ),
    CHECK ( btrim(name) <> '' )
);

CREATE TABLE wallet (
    id VARCHAR(128) PRIMARY KEY,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CHECK ( btrim(id) <> '' )
);

CREATE TABLE wallet_stock (
    wallet_id VARCHAR(128) NOT NULL REFERENCES wallet(id) ON DELETE CASCADE,
    stock_name VARCHAR(128) NOT NULL,
    quantity BIGINT NOT NULL CHECK ( quantity >= 0 ),
    PRIMARY KEY (wallet_id, stock_name),
    CHECK ( btrim(stock_name) <> '' )
);

CREATE TABLE audit_log (
    id BIGSERIAL PRIMARY KEY,
    type VARCHAR(4) NOT NULL CHECK ( type IN ('buy', 'sell') ),
    wallet_id VARCHAR(128) NOT NULL,
    stock_name VARCHAR(128) NOT NULL,
    occurred_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_audit_log_wallet_id ON audit_log(wallet_id);
CREATE INDEX idx_wallet_stock_stock_name ON wallet_stock(stock_name);