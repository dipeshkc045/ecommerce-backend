ALTER TABLE customers
ADD COLUMN date_of_birth DATE,
ADD COLUMN profile_picture_url VARCHAR(500),
ADD COLUMN gender VARCHAR(20),
ADD COLUMN preferred_language VARCHAR(10) DEFAULT 'en',
ADD COLUMN preferred_currency VARCHAR(10) DEFAULT 'USD',
ADD COLUMN timezone VARCHAR(50) DEFAULT 'UTC',
ADD COLUMN email_notifications_enabled BOOLEAN DEFAULT TRUE,
ADD COLUMN sms_notifications_enabled BOOLEAN DEFAULT TRUE,
ADD COLUMN push_notifications_enabled BOOLEAN DEFAULT TRUE,
ADD COLUMN marketing_emails_enabled BOOLEAN DEFAULT FALSE,
ADD COLUMN marketing_sms_enabled BOOLEAN DEFAULT FALSE,
ADD COLUMN privacy_policy_accepted BOOLEAN DEFAULT FALSE,
ADD COLUMN privacy_policy_accepted_at TIMESTAMP,
ADD COLUMN cookie_consent_given BOOLEAN DEFAULT FALSE,
ADD COLUMN cookie_consent_given_at TIMESTAMP,
ADD COLUMN data_processing_consent BOOLEAN DEFAULT FALSE,
ADD COLUMN mfa_enabled BOOLEAN DEFAULT FALSE,
ADD COLUMN mfa_secret VARCHAR(255),
ADD COLUMN mfa_backup_codes TEXT,
ADD COLUMN google_id VARCHAR(255),
ADD COLUMN facebook_id VARCHAR(255),
ADD COLUMN apple_id VARCHAR(255),
ADD COLUMN deactivated_at TIMESTAMP,
ADD COLUMN deactivation_reason TEXT,
ADD COLUMN deleted_at TIMESTAMP,
ADD COLUMN deleted BOOLEAN DEFAULT FALSE;

CREATE INDEX idx_customer_google_id ON customers(google_id);
CREATE INDEX idx_customer_facebook_id ON customers(facebook_id);
CREATE INDEX idx_customer_apple_id ON customers(apple_id);
CREATE INDEX idx_customer_deleted ON customers(deleted);
