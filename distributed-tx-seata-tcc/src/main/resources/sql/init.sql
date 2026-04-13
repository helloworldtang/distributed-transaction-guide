CREATE DATABASE IF NOT EXISTS distributed_tx_seata_tcc DEFAULT CHARSET utf8mb4;

USE distributed_tx_seata_tcc;

-- 订单表
CREATE TABLE IF NOT EXISTS t_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    count INT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 库存表
CREATE TABLE IF NOT EXISTS t_inventory (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL UNIQUE,
    stock INT NOT NULL DEFAULT 0,
    frozen_stock INT NOT NULL DEFAULT 0,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 账户余额表
CREATE TABLE IF NOT EXISTS t_account (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    balance DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    frozen_balance DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Seata TCC框架表（必需）
CREATE TABLE IF NOT EXISTS tcc_fence_log (
    xid VARCHAR(128) NOT NULL COMMENT 'global transaction id',
    branch_id BIGINT NOT NULL COMMENT 'branch transaction id',
    action_name VARCHAR(64) NOT NULL COMMENT 'TCC action name',
    status TINYINT NOT NULL COMMENT 'status: 0 - Started, 1 - Committed, 2 - Rollbacked, 3 - Suspended',
    gmt_create DATETIME NOT NULL,
    gmt_modified DATETIME NOT NULL,
    PRIMARY KEY (xid, branch_id),
    UNIQUE KEY ux_xid_branch (xid, branch_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 初始化测试数据
INSERT INTO t_inventory (product_id, stock) VALUES (1, 100) ON DUPLICATE KEY UPDATE stock = stock;
INSERT INTO t_account (user_id, balance) VALUES (1, 1000.00) ON DUPLICATE KEY UPDATE balance = balance;
