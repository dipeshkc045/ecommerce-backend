CREATE TABLE suspicious_activities (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    activity_type VARCHAR(50) NOT NULL,
    description TEXT,
    ip_address VARCHAR(45),
    device_id VARCHAR(255),
    location VARCHAR(255),
    status VARCHAR(20) NOT NULL DEFAULT 'DETECTED',
    action_taken TEXT,
    resolved_at TIMESTAMP,
    resolved_by VARCHAR(255),
    detected_at TIMESTAMP NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_suspicious_user_id ON suspicious_activities(user_id);
CREATE INDEX idx_suspicious_status ON suspicious_activities(status);
CREATE INDEX idx_suspicious_timestamp ON suspicious_activities(detected_at);
