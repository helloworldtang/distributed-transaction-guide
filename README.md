# Distributed Transaction Guide

分布式事务方案示例项目，包含XA、TCC、Saga、本地消息表、Seata AT、Seata TCC六种方案的完整示例代码。

## 技术栈

- Java 17
- Spring Boot 3.2.5
- MySQL 8.0.36
- Seata 2.0.0
- RocketMQ 5.2.0

## 项目结构

- `distributed-tx-xa/` - XA方案示例
- `distributed-tx-tcc/` - TCC方案示例
- `distributed-tx-saga/` - Saga方案示例
- `distributed-tx-local-msg/` - 本地消息表方案示例
- `distributed-tx-seata-at/` - Seata AT模式示例
- `distributed-tx-seata-tcc/` - Seata TCC模式示例

## 快速开始

每个module都有独立的README说明，请参考对应目录下的README.md。

## License

MIT License
