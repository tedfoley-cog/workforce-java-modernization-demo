-- Seed reference data for the Globex Workforce monolith (H2).

INSERT INTO departments (code, name, cost_center) VALUES ('ENG', 'Engineering', 'CC-1000');
INSERT INTO departments (code, name, cost_center) VALUES ('FIN', 'Finance', 'CC-2000');
INSERT INTO departments (code, name, cost_center) VALUES ('OPS', 'Operations', 'CC-3000');

INSERT INTO employees (employee_number, first_name, last_name, email, hire_date, annual_salary, status, accrued_leave_days, department_id)
VALUES ('E-0001', 'Maria', 'Alvarez', 'maria.alvarez@globex.example', '2016-03-14', 132000.00, 'ACTIVE', 18, 1);
INSERT INTO employees (employee_number, first_name, last_name, email, hire_date, annual_salary, status, accrued_leave_days, department_id)
VALUES ('E-0002', 'James', 'Becker', 'james.becker@globex.example', '2019-07-01', 98000.00, 'ACTIVE', 12, 1);
INSERT INTO employees (employee_number, first_name, last_name, email, hire_date, annual_salary, status, accrued_leave_days, department_id)
VALUES ('E-0003', 'Wei', 'Chen', 'wei.chen@globex.example', '2021-11-22', 76000.00, 'ON_LEAVE', 8, 2);
INSERT INTO employees (employee_number, first_name, last_name, email, hire_date, annual_salary, status, accrued_leave_days, department_id)
VALUES ('E-0004', 'Aisha', 'Diallo', 'aisha.diallo@globex.example', '2014-01-09', 154000.00, 'ACTIVE', 20, 2);
INSERT INTO employees (employee_number, first_name, last_name, email, hire_date, annual_salary, status, accrued_leave_days, department_id)
VALUES ('E-0005', 'Tom', 'Egan', 'tom.egan@globex.example', '2023-02-27', 64000.00, 'ACTIVE', 3, 3);
INSERT INTO employees (employee_number, first_name, last_name, email, hire_date, annual_salary, status, accrued_leave_days, department_id)
VALUES ('E-0006', 'Priya', 'Fernandes', 'priya.fernandes@globex.example', '2018-09-03', 110000.00, 'TERMINATED', 0, 3);

INSERT INTO payroll_runs (period_start, period_end, run_date, status)
VALUES ('2024-05-01', '2024-05-15', '2024-05-16 09:00:00', 'FINALIZED');
INSERT INTO payroll_runs (period_start, period_end, run_date, status)
VALUES ('2024-05-16', '2024-05-31', NULL, 'DRAFT');

INSERT INTO leave_requests (employee_id, leave_type, start_date, end_date, status)
VALUES (3, 'SICK', '2024-05-20', '2024-05-24', 'PENDING');
INSERT INTO leave_requests (employee_id, leave_type, start_date, end_date, status)
VALUES (2, 'VACATION', '2024-06-10', '2024-06-14', 'PENDING');
INSERT INTO leave_requests (employee_id, leave_type, start_date, end_date, status)
VALUES (1, 'PERSONAL', '2024-04-02', '2024-04-02', 'APPROVED');
