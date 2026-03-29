CREATE TABLE loyalty_points (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL UNIQUE,
    current_balance DECIMAL(10, 2) NOT NULL DEFAULT 0,
    total_earned DECIMAL(10, 2) NOT NULL DEFAULT 0,
    total_redeemed DECIMAL(10, 2) NOT NULL DEFAULT 0,
    tier VARCHAR(20) NOT NULL DEFAULT 'BRONZE',
    referral_code VARCHAR(50),
    referral_count INTEGER DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE loyalty_transactions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    transaction_type VARCHAR(20) NOT NULL,
    points DECIMAL(10, 2) NOT NULL,
    description TEXT,
    reference_id VARCHAR(255),
    transaction_timestamp TIMESTAMP NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_loyalty_user_id ON loyalty_points(user_id);
CREATE INDEX idx_loyalty_tier ON loyalty_points(tier);
CREATE INDEX idx_loyalty_txn_user_id ON loyalty_transactions(user_id);
CREATE INDEX idx_loyalty_txn_type ON loyalty_transactions(transaction_type);
CREATE INDEX idx_loyalty_txn_timestamp ON loyalty_transactions(transaction_timestamp);
