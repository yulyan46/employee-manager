-- Create absences table
CREATE TABLE absences (
    id BIGSERIAL PRIMARY KEY,
    employee_id BIGINT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    absence_type VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    reason TEXT,
    approved_by_id BIGINT,
    approved_at TIMESTAMP,
    rejection_reason TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by VARCHAR(100),
    CONSTRAINT fk_absence_employee FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE,
    CONSTRAINT fk_absence_approved_by FOREIGN KEY (approved_by_id) REFERENCES employees(id) ON DELETE SET NULL,
    CONSTRAINT chk_absence_dates CHECK (end_date >= start_date)
);

-- Create indexes on absences table
CREATE INDEX idx_absences_employee_id ON absences(employee_id);
CREATE INDEX idx_absences_status ON absences(status);
CREATE INDEX idx_absences_start_date ON absences(start_date);
CREATE INDEX idx_absences_end_date ON absences(end_date);
CREATE INDEX idx_absences_approved_by_id ON absences(approved_by_id);
CREATE INDEX idx_absences_absence_type ON absences(absence_type);
