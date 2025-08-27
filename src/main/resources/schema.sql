CREATE TABLE IF NOT EXISTS url (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    original_url VARCHAR(2048) NOT NULL,
    short_code VARCHAR(12) NOT NULL UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expiration_date TIMESTAMP,
    created_by VARCHAR(255),
    is_custom BOOLEAN DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS url_stats (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    url_id BIGINT,
    access_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ip_address VARCHAR(50),
    user_agent VARCHAR(255),
    referrer VARCHAR(255),
    geo_location VARCHAR(255),
    FOREIGN KEY (url_id) REFERENCES url(id) ON DELETE CASCADE
);

CREATE INDEX idx_short_code ON url(short_code);
CREATE INDEX idx_url_id ON url_stats(url_id);