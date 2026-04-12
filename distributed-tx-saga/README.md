# Saga分布式事务方案示例

## 核心原理

Saga把长事务拆成多个本地事务，失败时逆序执行补偿操作。

### 补偿流程

正向：T1 → T2 → T3
补偿（T3失败）：C2 ← C1

**注意：C2是"反向操作"，不是"回滚"**。比如T2是"扣10个库存"，C2是"加10个库存"。

## 适用场景

业务流程长、步骤多的场景（旅行预订、保险理赔）。

## 快速开始

```bash
mysql -u root -p < src/main/resources/sql/init.sql
mvn spring-boot:run
```
