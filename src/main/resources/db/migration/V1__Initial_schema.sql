-- Customers table
CREATE TABLE customers (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    name VARCHAR(255),
    shopify_customer_id VARCHAR(100),
    airtable_record_id VARCHAR(100),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_customers_email ON customers(email);
CREATE INDEX idx_customers_shopify_id ON customers(shopify_customer_id);

-- Emails table
CREATE TABLE emails (
    id BIGSERIAL PRIMARY KEY,
    gmail_message_id VARCHAR(255) NOT NULL UNIQUE,
    gmail_thread_id VARCHAR(255),
    customer_id BIGINT REFERENCES customers(id),
    from_email VARCHAR(255) NOT NULL,
    from_name VARCHAR(255),
    subject VARCHAR(500),
    body_text TEXT,
    body_html TEXT,
    received_at TIMESTAMP NOT NULL,
    processed_at TIMESTAMP,
    status VARCHAR(50) NOT NULL DEFAULT 'NEW',
    -- Status: NEW, PROCESSING, PENDING_REVIEW, APPROVED, SENT, REJECTED, ERROR
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_emails_gmail_message_id ON emails(gmail_message_id);
CREATE INDEX idx_emails_customer_id ON emails(customer_id);
CREATE INDEX idx_emails_status ON emails(status);
CREATE INDEX idx_emails_received_at ON emails(received_at DESC);

-- AI Generated Responses table
CREATE TABLE email_responses (
    id BIGSERIAL PRIMARY KEY,
    email_id BIGINT NOT NULL REFERENCES emails(id),
    response_text TEXT NOT NULL,
    ai_model VARCHAR(100),
    confidence_score DECIMAL(3,2),
    prompt_used TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    approved BOOLEAN DEFAULT FALSE,
    approved_by VARCHAR(255),
    approved_at TIMESTAMP,
    sent_at TIMESTAMP
);

CREATE INDEX idx_email_responses_email_id ON email_responses(email_id);
CREATE INDEX idx_email_responses_approved ON email_responses(approved);

-- Email Actions table (track actions suggested/taken)
CREATE TABLE email_actions (
    id BIGSERIAL PRIMARY KEY,
    email_id BIGINT NOT NULL REFERENCES emails(id),
    action_type VARCHAR(100) NOT NULL,
    -- Action types: UPDATE_SHOPIFY_ORDER, CREATE_AIRTABLE_RECORD, UPDATE_AIRTABLE_RECORD,
    -- CREATE_SHIPMENT, UPDATE_CUSTOMER, REFUND_ORDER, etc.
    action_data JSONB,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    -- Status: PENDING, APPROVED, EXECUTED, FAILED, REJECTED
    executed_at TIMESTAMP,
    error_message TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_email_actions_email_id ON email_actions(email_id);
CREATE INDEX idx_email_actions_status ON email_actions(status);
CREATE INDEX idx_email_actions_type ON email_actions(action_type);

-- Review Queue table
CREATE TABLE review_queue (
    id BIGSERIAL PRIMARY KEY,
    email_id BIGINT NOT NULL UNIQUE REFERENCES emails(id),
    priority INTEGER DEFAULT 0,
    assigned_to VARCHAR(255),
    notes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_review_queue_priority ON review_queue(priority DESC, created_at ASC);
CREATE INDEX idx_review_queue_assigned_to ON review_queue(assigned_to);

-- API Logs table (for debugging and monitoring)
CREATE TABLE api_logs (
    id BIGSERIAL PRIMARY KEY,
    api_name VARCHAR(50) NOT NULL,
    -- API names: GMAIL, SHOPIFY, AIRTABLE, WEBSHIPPER, OPENAI
    endpoint VARCHAR(255),
    method VARCHAR(10),
    request_data JSONB,
    response_data JSONB,
    status_code INTEGER,
    error_message TEXT,
    duration_ms INTEGER,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_api_logs_api_name ON api_logs(api_name);
CREATE INDEX idx_api_logs_created_at ON api_logs(created_at DESC);
CREATE INDEX idx_api_logs_status_code ON api_logs(status_code);
