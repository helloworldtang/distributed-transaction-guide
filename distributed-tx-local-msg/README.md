# 本地消息表方案示例

## 核心原理

把分布式事务拆成本地事务+消息队列。

### 四步流程

1. 业务操作和写消息表在同一本地事务
2. 后台线程轮询消息表，推送到MQ
3. 消费者消费消息，执行操作
4. 消费成功后更新消息状态

## 优势

- 实现简单
- 可靠性高
- 天然支持重试

## 适用场景

中小型项目、对实时性要求不高的场景。

## 快速开始

```bash
# 启动RocketMQ
# 1. 启动NameServer: sh mqnamesrv
# 2. 启动Broker: sh mqbroker -n localhost:9876

mysql -u root -p < src/main/resources/sql/init.sql
mvn spring-boot:run
```
