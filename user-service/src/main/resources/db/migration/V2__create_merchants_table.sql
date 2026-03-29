CREATE TABLE merchants (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) NOT NULL UNIQUE,
    phone VARCHAR(20) NOT NULL UNIQUE,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    keycloak_id VARCHAR(255) UNIQUE,
    business_name VARCHAR(100) NOT NULL,
    tax_id VARCHAR(50) UNIQUE,
    business_address TEXT,
    business_city VARCHAR(100),
    business_state VARCHAR(100),
    business_country VARCHAR(100),
    business_zip_code VARCHAR(20),
    bank_account_number VARCHAR(50),
    bank_name VARCHAR(100),
    bank_ifsc_code VARCHAR(20),
    kyc_status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING_VERIFICATION',
    email_verified BOOLEAN NOT NULL DEFAULT FALSE,
    phone_verified BOOLEAN NOT NULL DEFAULT FALSE,
    email_verification_token VARCHAR(255),
    phone_verification_otp VARCHAR(10),
    phone_verification_otp_expiry TIMESTAMP,
    kyc_document_path VARCHAR(500),
    kyc_rejection_reason TEXT,
    last_login_at TIMESTAMP,
    last_login_ip VARCHAR(45),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_merchant_email ON merchants(email);
CREATE INDEX idx_merchant_phone ON merchants(phone);
CREATE INDEX idx_merchant_business_name ON merchants(business_name);
CREATE INDEX idx_merchant_tax_id ON merchants(tax_id);
CREATE INDEX idx_merchant_keycloak_id ON merchants(keycloak_id);
