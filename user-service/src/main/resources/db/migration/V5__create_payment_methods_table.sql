CREATE TABLE payment_methods (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    user_type VARCHAR(20) NOT NULL,
    type VARCHAR(20) NOT NULL,
    token VARCHAR(255) NOT NULL UNIQUE,
    last4_digits VARCHAR(4),
    card_holder_name VARCHAR(100),
    brand VARCHAR(50),
    expiry_date DATE,
    billing_address_id VARCHAR(255),
    is_default BOOLEAN NOT NULL DEFAULT FALSE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    expiry_alert_sent_at DATE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_payment_user_id ON payment_methods(user_id);
CREATE INDEX idx_payment_user_type ON payment_methods(user_type);
CREATE INDEX idx_payment_default ON payment_methods(is_default);
CREATE INDEX idx_payment_token ON payment_methods(token);
