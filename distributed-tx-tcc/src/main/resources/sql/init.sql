CREATE DATABASE IF NOT EXISTS distributed_tx_tcc DEFAULT CHARSET utf8mb4;

USE distributed_tx_tcc;

-- 订单表
CREATE TABLE IF NOT EXISTS t_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_tx_id (user_id, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 账户余额表
CREATE TABLE IF NOT EXISTS t_account (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    balance DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    frozen_balance DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- TCC事务状态表
CREATE TABLE IF NOT EXISTS t_tcc_transaction (
    tx_id VARCHAR(64) PRIMARY KEY,
    business_type VARCHAR(32) NOT NULL,
    status VARCHAR(20) NOT NULL,
    try_time DATETIME NOT NULL,
    confirm_time DATETIME,
    cancel_time DATETIME,
    retry_count INT NOT NULL DEFAULT 0,
    UNIQUE KEY uk_business (business_type, tx_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 初始化测试数据
INSERT INTO t_account (user_id, balance) VALUES (1, 1000.00)
ON DUPLICATE KEY UPDATE balance = balance;
