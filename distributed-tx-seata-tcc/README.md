# Seata TCC模式示例

## 核心原理

Seata TCC模式与原生TCC的区别在于：Seata帮你管理TCC的流程和状态。

### Seata TCC的优势

- **自动幂等：** Seata记录状态，重复调用自动过滤
- **自动空回滚：** Try没执行但Cancel到了，自动处理
- **自动悬挂检查：** Cancel已执行Try到了，自动拒绝

## 注解示例

```java
@LocalTCC
public class InventoryService {
    @TwoPhaseBusinessAction(
        name = "decreaseStock",
        commitMethod = "confirm",
        rollbackMethod = "cancel"
    )
    public boolean tryDecreaseStock(Long productId, int count) { ... }
    
    public boolean confirm(BusinessActionContext context) { ... }
    
    public boolean cancel(BusinessActionContext context) { ... }
}
```

## 适用场景

需要TCC但不想自己管理流程和状态。

## 快速开始

```bash
# 启动Seata Server
# 下载：https://seata.io/zh-cn/

mysql -u root -p < src/main/resources/sql/init.sql
mvn spring-boot:run
```
