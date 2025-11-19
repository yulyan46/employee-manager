-- Create feedback table
CREATE TABLE feedback (
    id BIGSERIAL PRIMARY KEY,
    from_employee_id BIGINT,
    to_employee_id BIGINT NOT NULL,
    message TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by VARCHAR(100),
    CONSTRAINT fk_feedback_from_employee FOREIGN KEY (from_employee_id) REFERENCES employees(id) ON DELETE SET NULL,
    CONSTRAINT fk_feedback_to_employee FOREIGN KEY (to_employee_id) REFERENCES employees(id) ON DELETE CASCADE
);

-- Create indexes on feedback table
CREATE INDEX idx_feedback_from_employee_id ON feedback(from_employee_id);
CREATE INDEX idx_feedback_to_employee_id ON feedback(to_employee_id);
CREATE INDEX idx_feedback_created_at ON feedback(created_at);
