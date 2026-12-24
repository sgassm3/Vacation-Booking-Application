CREATE TABLE IF NOT EXISTS checkout_requests (
    key_hash CHAR(64) PRIMARY KEY,
    request_hash CHAR(64) NOT NULL,
    tracking_number VARCHAR(36)
);
