-- Insert default admin user
INSERT INTO users (username, password, role) VALUES ('admin', '{noop}admin', 'ROLE_ADMIN');

-- Insert sample departments
INSERT INTO departments (name, description) VALUES ('Engineering', 'Software development and technical operations');
INSERT INTO departments (name, description) VALUES ('Human Resources', 'Employee management and recruitment');
INSERT INTO departments (name, description) VALUES ('Sales', 'Sales and business development');

-- Insert sample employees
INSERT INTO employees (name, email, department_id) VALUES ('John Doe', 'john.doe@example.com', 1);
INSERT INTO employees (name, email, department_id) VALUES ('Jane Smith', 'jane.smith@example.com', 2);
INSERT INTO employees (name, email, department_id) VALUES ('Bob Johnson', 'bob.johnson@example.com', 3);