CREATE TABLE login_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    user_type VARCHAR(20) NOT NULL,
    login_timestamp TIMESTAMP NOT NULL,
    ip_address VARCHAR(45),
    device_id VARCHAR(255),
    device_name VARCHAR(255),
    device_type VARCHAR(50),
    browser VARCHAR(100),
    operating_system VARCHAR(100),
    user_agent TEXT,
    status VARCHAR(20) NOT NULL,
    failure_reason TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_login_user_id ON login_history(user_id);
CREATE INDEX idx_login_user_type ON login_history(user_type);
CREATE INDEX idx_login_timestamp ON login_history(login_timestamp);
