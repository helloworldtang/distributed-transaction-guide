# Seata AT模式示例

## 核心原理

Seata AT是对2PC的优化，核心思想：**一阶段提交本地事务，二阶段异步回滚或提交**。

### 工作机制

**一阶段：**
1. 解析SQL
2. 查询前镜像
3. 执行业务SQL
4. 查询后镜像
5. 生成UNDO LOG
6. 提交本地事务（业务数据+UNDO LOG）

**二阶段-回滚：**
根据UNDO LOG生成回滚SQL并执行

**二阶段-提交：**
异步删除UNDO LOG

## 优势

- 开箱即用，一个注解搞定
- 对业务代码侵入小
- 支持自动回滚

## 适用场景

基于关系型数据库的微服务系统。

## 快速开始

```bash
# 1. 下载并启动Seata Server
# https://seata.io/zh-cn/

mysql -u root -p < src/main/resources/sql/init.sql
mvn spring-boot:run
```
