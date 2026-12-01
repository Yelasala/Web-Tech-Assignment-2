/**
 * Author:  AD
 * Created: Nov 20, 2026
 */


CREATE TABLE users (
    user_id INT NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL
);

CREATE TABLE appointments (
    appointment_id INT NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    patient_username VARCHAR(50) NOT NULL,
    department VARCHAR(100) NOT NULL,
    appointment_date VARCHAR(20) NOT NULL,
    symptoms VARCHAR(500) NOT NULL,
    status VARCHAR(20) DEFAULT 'PENDING',
    FOREIGN KEY (patient_username) REFERENCES users(username)
);
