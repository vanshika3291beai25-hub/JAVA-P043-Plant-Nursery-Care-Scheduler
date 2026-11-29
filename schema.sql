CREATE DATABASE IF NOT EXISTS nursery_db;
USE nursery_db;

CREATE TABLE IF NOT EXISTS plants (
    plant_id INT AUTO_INCREMENT PRIMARY KEY,
    species VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    quantity INT NOT NULL,
    purchase_cost DOUBLE NOT NULL,
    selling_price DOUBLE NOT NULL,
    watering_interval_days INT NOT NULL,
    fertilizing_interval_days INT NOT NULL,
    inspection_interval_days INT NOT NULL,
    days_since_last_care INT DEFAULT 0,
    damaged_count INT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS transactions (
    tx_id INT AUTO_INCREMENT PRIMARY KEY,
    plant_id INT,
    tx_type VARCHAR(20), -- 'SALE', 'DAMAGE', 'CARE_DONE'
    quantity_changed INT,
    amount DOUBLE,
    tx_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (plant_id) REFERENCES plants(plant_id) ON DELETE CASCADE
);