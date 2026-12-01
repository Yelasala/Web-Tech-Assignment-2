INSERT INTO users (username, password_hash, full_name, role) VALUES 
('student1', '4f8a1c2e9b703d11:1705bcdf6a297c1c9ee24e3f24c642b9179ad19078ef7f7dba85695297f44aa4', 'AHMED MANSOOR', 'PATIENT'),
('doctor1', 'd92e7b4410a65c88:e573d75ab97cedf684427bcaf4e5324a09ac1497c4df960535ff99bce79e1366', 'DR. KHALID', 'STAFF');

INSERT INTO appointments (patient_username, department, appointment_date, symptoms, status) VALUES 
('student1', 'General Medicine', '2026-11-28', 'Mild fever and headache', 'PENDING');