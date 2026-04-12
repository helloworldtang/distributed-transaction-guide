# XA分布式事务方案示例

## 核心原理

XA是X/Open组织定义的分布式事务协议，基于两阶段提交（2PC）。

### 2PC流程

**阶段一（Prepare）：** 协调者通知所有参与者"准备提交"，参与者执行SQL但不COMMIT。

**阶段二（Commit/Rollback）：** 所有参与者都准备好了→COMMIT，任何一个失败→ROLLBACK。

## 优势

- 实现简单，数据库原生支持
- 强一致性
- 对业务代码无侵入

## 劣势

- 性能差，锁持有时间长
- 单点故障风险
- 同步阻塞

## 适用场景

银行转账、证券交易等对一致性要求极高的场景。

## 快速开始

```bash
# 初始化数据库
mysql -u root -p < src/main/resources/sql/init.sql

# 运行应用
mvn spring-boot:run

# 测试接口
curl -X POST "http://localhost:8081/api/order/create?userId=1&amount=100"
```
