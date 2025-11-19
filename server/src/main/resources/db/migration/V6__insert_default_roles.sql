-- Insert default roles
INSERT INTO roles (name, created_by) VALUES
    ('ROLE_EMPLOYEE', 'system'),
    ('ROLE_MANAGER', 'system'),
    ('ROLE_COWORKER', 'system'),
    ('ROLE_ADMIN', 'system');

-- Insert default admin user (password: Admin@123)
-- BCrypt hash for 'Admin@123'
INSERT INTO users (username, email, password, created_by) VALUES
    ('admin', 'admin@company.com', '$2a$10$DMNcucgCGjCYqPpkRdM29.a15hSmiuspQYavFAnkwbnXjOY5VvtKG', 'system');

-- Assign ADMIN role to admin user
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM users u, roles r
WHERE u.username = 'admin' AND r.name = 'ROLE_ADMIN';

-- Create employee record for admin
INSERT INTO employees (user_id, first_name, last_name, email, hire_date, department, job_title, created_by)
SELECT u.id, 'System', 'Administrator', 'admin@company.com', CURRENT_DATE, 'IT', 'System Administrator', 'system'
FROM users u
WHERE u.username = 'admin';

-- Insert default manager user (password: Manager@123)
-- BCrypt hash for 'Manager@123'
INSERT INTO users (username, email, password, created_by) VALUES
    ('manager1', 'manager1@company.com', '$2a$10$zQX5VfZKCp5vY8FhZw8yQeJ7nK0YvM8L9xR3P6dT4bN2hQ1wE5vKm', 'system');

-- Assign MANAGER role to manager user
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM users u, roles r
WHERE u.username = 'manager1' AND r.name = 'ROLE_MANAGER';

-- Create employee record for manager
INSERT INTO employees (user_id, first_name, last_name, email, hire_date, department, job_title, created_by)
SELECT u.id, 'John', 'Manager', 'manager1@company.com', CURRENT_DATE, 'Engineering', 'Engineering Manager', 'system'
FROM users u
WHERE u.username = 'manager1';

-- Insert default employee users (password: Employee@123)
-- BCrypt hash for 'Employee@123'
INSERT INTO users (username, email, password, created_by) VALUES
    ('employee1', 'employee1@company.com', '$2a$10$vN5LhY9pZ8wR4xT3jK7mNOeP6sQ2nF8dM1bC4hL9uX7yV5wE3rG6a', 'system'),
    ('employee2', 'employee2@company.com', '$2a$10$vN5LhY9pZ8wR4xT3jK7mNOeP6sQ2nF8dM1bC4hL9uX7yV5wE3rG6a', 'system');

-- Assign EMPLOYEE role to employee users
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM users u, roles r
WHERE u.username IN ('employee1', 'employee2') AND r.name = 'ROLE_EMPLOYEE';

-- Create employee records for employees
INSERT INTO employees (user_id, first_name, last_name, email, hire_date, department, job_title, created_by)
SELECT u.id, 'Jane', 'Smith', 'employee1@company.com', CURRENT_DATE, 'Engineering', 'Software Engineer', 'system'
FROM users u
WHERE u.username = 'employee1';

INSERT INTO employees (user_id, first_name, last_name, email, hire_date, department, job_title, created_by)
SELECT u.id, 'Bob', 'Johnson', 'employee2@company.com', CURRENT_DATE, 'Engineering', 'Senior Software Engineer', 'system'
FROM users u
WHERE u.username = 'employee2';

-- Insert default coworker user (password: Coworker@123)
-- BCrypt hash for 'Coworker@123'
INSERT INTO users (username, email, password, created_by) VALUES
    ('coworker1', 'coworker1@company.com', '$2a$10$nM8KpY4sL6vR9xW2bT5hQeF3nJ7mP1dC8uV4hX6yQ9aE2wN5rK0Sa', 'system');

-- Assign COWORKER role to coworker user
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM users u, roles r
WHERE u.username = 'coworker1' AND r.name = 'ROLE_COWORKER';

-- Create employee record for coworker
INSERT INTO employees (user_id, first_name, last_name, email, hire_date, department, job_title, created_by)
SELECT u.id, 'Alice', 'Williams', 'coworker1@company.com', CURRENT_DATE, 'Engineering', 'Software Engineer', 'system'
FROM users u
WHERE u.username = 'coworker1';

-- Insert default feedback for manager
INSERT INTO feedback (from_employee_id, to_employee_id, message, created_by)
SELECT 
    admin_emp.id,
    e.id,
    'Excellent leadership skills and team management. Consistently delivers results and supports team growth.',
    'system'
FROM employees e
CROSS JOIN (SELECT id FROM employees WHERE email = 'admin@company.com') admin_emp
WHERE e.email = 'manager1@company.com';

INSERT INTO feedback (from_employee_id, to_employee_id, message, created_by)
SELECT 
    emp1.id,
    e.id,
    'Great manager who provides clear direction and valuable mentorship. Always available to help.',
    'system'
FROM employees e
CROSS JOIN (SELECT id FROM employees WHERE email = 'employee1@company.com') emp1
WHERE e.email = 'manager1@company.com';

-- Insert default absences for employees
INSERT INTO absences (employee_id, start_date, end_date, absence_type, reason, status, created_by)
SELECT 
    e.id,
    CURRENT_DATE + INTERVAL '7' DAY,
    CURRENT_DATE + INTERVAL '9' DAY,
    'VACATION',
    'Family vacation',
    'PENDING',
    'system'
FROM employees e
WHERE e.email = 'employee1@company.com';

INSERT INTO absences (employee_id, start_date, end_date, absence_type, reason, status, created_by)
SELECT 
    e.id,
    CURRENT_DATE + INTERVAL '14' DAY,
    CURRENT_DATE + INTERVAL '14' DAY,
    'PERSONAL',
    'Personal matters',
    'PENDING',
    'system'
FROM employees e
WHERE e.email = 'employee2@company.com';
