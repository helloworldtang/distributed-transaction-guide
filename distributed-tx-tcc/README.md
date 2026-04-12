# TCC分布式事务方案示例

## 核心原理

TCC（Try-Confirm-Cancel）是业务层面的分布式事务方案。

### 三阶段

- **Try：** 预留资源，不真扣
- **Confirm：** 确认执行，必须幂等
- **Cancel：** 取消回滚，必须幂等

### 三大坑

1. **空回滚**：Try没到但Cancel到了
2. **幂等性**：Confirm/Cancel可能重复调用
3. **悬挂**：Cancel先到Try后到

## 适用场景

高并发金融交易、电商核心链路。

## 快速开始

```bash
mysql -u root -p < src/main/resources/sql/init.sql
mvn spring-boot:run
curl -X POST "http://localhost:8082/api/order/create?userId=1&amount=100"
```
