# fyErp

> 基于 Spring Cloud Alibaba 的微服务 ERP 学习/实践项目，覆盖「销售—采购—库存—财务」主闭环，并集成 Flowable 工作流、RocketMQ 事件驱动与 Spring AI + PgVector 知识库能力。

## 目录

1. [项目定位](#1-项目定位)
2. [架构总览](#2-架构总览)
3. [技术选型](#3-技术选型)
4. [工程结构（Maven 多模块）](#4-工程结构maven-多模块)
5. [包名与分层规范](#5-包名与分层规范)
6. [各服务职责与包结构](#6-各服务职责与包结构)
7. [关键代码示例](#7-关键代码示例)
8. [横切能力设计](#8-横切能力设计)
9. [数据库与中间件](#9-数据库与中间件)
10. [开发与部署约定](#10-开发与部署约定)

---

## 1. 项目定位

fyErp 是一个**面向学习与小规模落地**的 ERP 微服务骨架，设计目标有三条：

- **边界清晰**：按业务能力（销售、采购、库存、财务、主数据）拆分服务，服务间只通过 API 或消息通信，不共享数据库表。
- **事件驱动**：跨服务的状态推进（订单确认 → 库存预留 → 应收暂估）统一走 RocketMQ，避免长链条同步调用。
- **可裁剪**：生产（Production）、仓储（WMS）为可选模块，专注进销存时可先不启用。

---

## 2. 架构总览

```mermaid
graph TB
    subgraph 客户端
        Web[Vue3 + Element Plus]
    end

    subgraph 接入层
        GW[fyerp-gateway<br/>Spring Cloud Gateway]
    end

    subgraph 治理层
        Nacos[Nacos<br/>注册中心 + 配置中心]
        Auth[fyerp-auth<br/>Sa-Token 鉴权]
    end

    subgraph 业务服务
        Sales[fyerp-sales]
        Proc[fyerp-procurement]
        Inv[fyerp-inventory]
        Fin[fyerp-finance]
        Md[fyerp-master-data]
        Wf[fyerp-workflow<br/>Flowable]
        Prod[fyerp-production 可选]
        Wms[fyerp-wms 可选]
    end

    subgraph 支撑服务
        Notify[fyerp-notification]
        Ai[fyerp-ai<br/>Spring AI + PgVector]
    end

    subgraph 基础设施
        MQ[RocketMQ]
        PG[(PostgreSQL + PgVector)]
        Redis[(Redis)]
    end

    Web --> GW --> Auth
    GW --> Sales & Proc & Inv & Fin & Md & Wf & Prod & Wms & Ai
    Sales & Proc & Inv & Fin & Wf & Prod & Wms -.发布事件.-> MQ
    MQ -.消费.-> Inv & Fin & Notify & Sales & Proc
    Sales & Proc & Inv & Fin & Md --> PG
    Ai --> PG
    业务服务 -.注册/配置.-> Nacos
    业务服务 -.缓存/分布式锁.-> Redis
```

**核心调用原则**

| 场景 | 方式 | 说明 |
|---|---|---|
| 同步查询主数据（客户/物料/供应商） | OpenFeign 调用主数据服务 | 只读，带本地缓存 |
| 跨服务状态推进 | RocketMQ 异步事件 | 至少一次投递 + 消费幂等 |
| 库存扣减等强一致操作 | 本地事务 + Redis 分布式锁 / Lua 原子脚本 | 不跨服务分布式事务 |
| 审批流转 | 业务服务发起流程 → Flowable 流转 → 结果事件回调 | 流程表与业务表物理分离 |

---

## 3. 技术选型

### 3.1 版本矩阵

| 分类 | 组件 | 版本（参考） | 选型理由 |
|---|---|---|---|
| 语言/运行时 | Java | 21+（建议 21 LTS） | Spring Boot 4 的最低要求，虚拟线程利于 IO 密集场景 |
| 微服务底座 | Spring Boot | 4.0.x | 基于 Spring Framework 7，Jakarta EE 11，启动与内存表现更优 |
| 微服务底座 | Spring Cloud | 2025.x | 与 Spring Boot 4 配套的官方版本线 |
| 微服务底座 | Spring Cloud Alibaba | 2025.0.x | Nacos / Sentinel 等阿里生态的官方适配版本 |
| 注册 & 配置 | Nacos | 2.x（服务端独立部署） | 注册发现 + 动态配置一体化，运维成本低于 Eureka + Config 组合 |
| 网关 | Spring Cloud Gateway（WebFlux） | 随 Spring Cloud | 响应式模型，适合高并发转发；与 MVC 服务隔离 |
| 鉴权 | Sa-Token | 1.4x+ | 轻量、API 简洁；提供 Reactor 适配 starter，可在网关侧做前置校验 |
| 服务调用 | OpenFeign + LoadBalancer | 随 Spring Cloud | 声明式调用，配合 Fallback 做降级 |
| 消息中间件 | RocketMQ | 5.x | 支持事务消息与顺序消息，适合「订单—库存—财务」的最终一致 |
| 工作流 | Flowable | 7.x | BPMN 2.0 标准、表结构清晰、与 Spring Boot 集成成熟 |
| 持久层 | MyBatis-Plus | 3.5.x+ | 单表 CRUD 零 SQL，多表/复杂查询仍写 XML，可控性好 |
| 数据库 | PostgreSQL | 16+ | 一个库同时承载业务数据与向量数据，减少组件数量 |
| 向量检索 | PgVector | 0.7+（扩展） | 与 PG 同实例，事务与备份统一，省去独立向量库运维 |
| 缓存 | Redis | 7.x | 缓存、分布式锁、限流计数、Sa-Token 会话存储 |
| AI 框架 | Spring AI | 1.x（与 Boot 4 适配的 BOM） | 统一的 Chat / Embedding / VectorStore 抽象，便于切换模型供应商 |
| 前端 | Vue 3 + TypeScript + Element Plus | 3.x / 5.x / 2.x | 组合式 API + 类型安全，Element Plus 生态成熟 |
| 接口文档 | SpringDoc OpenAPI | 2.x | 注解式生成，网关聚合各服务文档 |
| 可观测 | Micrometer + Prometheus + Grafana | — | 指标采集与告警 |

> **版本约束提醒**：Spring Boot 4 属于较新的版本线，各三方 starter（MyBatis-Plus、Sa-Token、Spring AI、Flowable）对 Boot 4 的适配进度不同。落地前请以各组件官方 BOM 与 changelog 为准，必要时在父 POM 中用 `dependencyManagement` 锁定版本，避免传递依赖冲突。

### 3.2 关键取舍说明

**为什么用 Nacos 而不是 Eureka + Config？**
Nacos 同时提供注册发现与配置管理，且支持配置热更新与灰度发布，减少一套组件；缺点是需自行保证集群与持久化（建议外置 MySQL 或 PG 作为 Nacos 存储）。

**为什么网关用 WebFlux、业务服务用 MVC？**
网关只做路由、鉴权、限流，是典型 IO 转发场景，响应式收益明显；业务服务存在大量 JDBC、MyBatis 阻塞调用，强行全链路 Reactive 会显著增加复杂度与调试成本。

**为什么财务服务不直接查业务库？**
财务是「业财翻译层」，一旦直连业务库，业务表结构变更就会击穿财务模块。这里约定：财务只消费 RocketMQ 事件（应收/应付/成本变动），必要时通过业务服务的只读接口补数，保持数据独立性。

**为什么库存要单独强调一致性？**
库存是 ERP 并发冲突最集中的地方。约定：扣减走「本地事务 + Redis 分布式锁（或 Lua 原子扣减）」，跨服务不做分布式事务，靠消息 + 幂等 + 补偿达成最终一致。

---

## 4. 工程结构（Maven 多模块）

**Maven 坐标约定**

- `groupId`：`com.fyerp`
- `artifactId`：模块名，如 `fyerp-gateway`、`fyerp-common-core`
- `version`：`1.0.0-SNAPSHOT`
- 根 POM：`fyerp`（`packaging = pom`），统一 `dependencyManagement` 与插件配置

```
fyerp/                              # 根聚合工程（pom）
├── pom.xml                         # 父 POM：版本锁定、插件、仓库
├── docker-compose.yml              # Nacos / RocketMQ / PG / Redis 一键起
├── sql/                            # 建库脚本、Flyway 迁移脚本
│   ├── V1__init_master_data.sql
│   └── V2__init_sales.sql
│
├── fyerp-common/                   # 公共模块（不单独启动）
│   ├── fyerp-common-core           # 统一返回体、异常、工具类、常量
│   ├── fyerp-common-security       # Sa-Token 集成、权限注解、上下文
│   ├── fyerp-common-mybatis        # MyBatis-Plus 配置、审计填充、分页
│   ├── fyerp-common-redis          # Redis 模板、分布式锁、缓存注解
│   ├── fyerp-common-mq             # RocketMQ 封装、事务消息、幂等消费
│   ├── fyerp-common-log            # 操作日志、链路追踪、MDC
│   ├── fyerp-common-web            # 全局异常处理、参数校验、OpenAPI 配置
│   └── fyerp-common-api            # 各服务 Feign 接口 + DTO（对外契约）
│
├── fyerp-gateway/                  # 网关服务
├── fyerp-auth/                     # 认证与权限服务
├── fyerp-master-data/              # 主数据服务（客户/供应商/物料/组织/仓库）
├── fyerp-sales/                    # 销售服务
├── fyerp-procurement/              # 采购服务
├── fyerp-inventory/                # 库存服务
├── fyerp-finance/                  # 财务服务
├── fyerp-workflow/                 # 流程编排服务（Flowable）
├── fyerp-notification/             # 通知服务
├── fyerp-ai/                       # AI 助手 / 知识库服务
├── fyerp-production/               # 生产服务（可选）
└── fyerp-wms/                      # 仓储服务（可选）
```

**父 POM 关键片段**

```xml
<project>
    <groupId>com.fyerp</groupId>
    <artifactId>fyerp</artifactId>
    <version>1.0.0-SNAPSHOT</version>
    <packaging>pom</packaging>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>4.0.0</version>
        <relativePath/>
    </parent>

    <properties>
        <java.version>21</java.version>
        <spring-cloud.version>2025.0.0</spring-cloud.version>
        <spring-cloud-alibaba.version>2025.0.0.0</spring-cloud-alibaba.version>
        <mybatis-plus.version>3.5.9</mybatis-plus.version>
        <sa-token.version>1.42.0</sa-token.version>
        <rocketmq-spring.version>2.3.1</rocketmq-spring.version>
        <flowable.version>7.1.0</flowable.version>
        <spring-ai.version>1.0.0</spring-ai.version>
    </properties>

    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>org.springframework.cloud</groupId>
                <artifactId>spring-cloud-dependencies</artifactId>
                <version>${spring-cloud.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
            <dependency>
                <groupId>com.alibaba.cloud</groupId>
                <artifactId>spring-cloud-alibaba-dependencies</artifactId>
                <version>${spring-cloud-alibaba.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
            <dependency>
                <groupId>com.fyerp</groupId>
                <artifactId>fyerp-common-core</artifactId>
                <version>${project.version}</version>
            </dependency>
            <!-- 其余 common 模块同理 -->
        </dependencies>
    </dependencyManagement>
</project>
```

---

## 5. 包名与分层规范

### 5.1 包名规则

- 根包：`com.fyerp`
- 二级包：模块名（短横线转小写连写），如 `com.fyerp.sales`、`com.fyerp.masterdata`
- 三级包：职责分层，全小写、名词复数（`controller` / `service` / `mapper` / `entity`）
- 禁止出现 `com.fyerp.sales.utils2`、`com.fyerp.common.test` 这类临时包

### 5.2 标准分层（以销售服务为例）

```
com.fyerp.sales
├── SalesApplication.java            # 启动类
├── config/                          # 服务内配置（Sa-Token、线程池、Swagger）
├── controller/                      # REST 接口，只做参数校验与结果封装
│   └── SalesOrderController.java
├── service/                         # 业务接口
│   ├── SalesOrderService.java
│   └── impl/
│       └── SalesOrderServiceImpl.java
├── mapper/                          # MyBatis-Plus Mapper 接口
│   └── SalesOrderMapper.java
├── entity/                          # 数据库实体（PO）
│   └── SalesOrder.java
├── dto/                             # 入参对象（Create/Update/Query）
├── vo/                              # 出参对象
├── feign/                           # 调用其他服务的 Feign 客户端 + Fallback
│   ├── MasterDataClient.java
│   └── MasterDataClientFallback.java
├── mq/
│   ├── producer/                    # 事件生产者
│   │   └── SalesOrderEventProducer.java
│   └── consumer/                    # 事件消费者
│       └── InventoryReservedConsumer.java
├── job/                             # 定时任务（超时未确认订单等）
├── enums/                           # 业务枚举（订单状态、单据类型）
├── constant/                        # 服务内常量
└── exception/                       # 服务内业务异常
```

### 5.3 命名约定

| 类型 | 规则 | 示例 |
|---|---|---|
| 控制器 | `XxxController` | `SalesOrderController` |
| 服务接口/实现 | `XxxService` / `XxxServiceImpl` | `SalesOrderService` |
| 实体 | 单数名词，与表名对应 | `SalesOrder`  `t_sales_order` |
| 入参 | `XxxCreateDTO` / `XxxUpdateDTO` / `XxxQueryDTO` | `SalesOrderCreateDTO` |
| 出参 | `XxxVO` | `SalesOrderDetailVO` |
| Feign 客户端 | `XxxClient`（放在 `fyerp-common-api`） | `MasterDataClient` |
| 事件 | `XxxEvent`，命名带业务语义 | `SalesOrderConfirmedEvent` |
| Topic | `fyerp-{域}-{事件}` | `fyerp-sales-order-confirmed` |
| 消费者组 | `GID_{服务}_{事件}` | `GID_INVENTORY_ORDER_CONFIRMED` |

---

## 6. 各服务职责与包结构

### 6.1 网关服务 `fyerp-gateway`

包：`com.fyerp.gateway`

- `route/`：动态路由（从 Nacos 配置加载）
- `filter/`：全局过滤器（鉴权前置、限流、日志、跨域）
- `handler/`：异常与降级处理

职责：统一入口、路由转发、Token 初步校验、限流熔断。**不做业务逻辑**，细粒度权限判断交给业务服务或统一权限服务。

### 6.2 认证与权限服务 `fyerp-auth`

包：`com.fyerp.auth`

- `controller/`：登录、登出、刷新 Token、验证码
- `service/`：用户认证、角色权限、Sa-Token 会话管理
- `entity/`：`SysUser`、`SysRole`、`SysPermission`、`UserRole`

职责：登录与 Token 签发校验、用户—角色—权限管理。会话数据存 Redis，支持踢人下线与续期。

### 6.3 主数据服务 `fyerp-master-data`

包：`com.fyerp.masterdata`

子域包：`customer/`、`supplier/`、`material/`、`org/`、`warehouse/`，每个子域内部再按 `controller/service/mapper/entity` 分层。

职责：统一管理客户、供应商、物料、组织、仓库等共享数据。**其他服务只引用 ID，不各自维护副本表**，这是避免数据复制失控的关键。

### 6.4 销售服务 `fyerp-sales`

包：`com.fyerp.sales`

核心表：`t_sales_order`、`t_sales_order_item`、`t_sales_quotation`

职责：报价 → 订单确认 → 价格计算（折扣规则入口）→ 发货指令触发。订单确认后发布 `SalesOrderConfirmedEvent`，由库存、财务各自消费，**不同步调用**。

### 6.5 采购服务 `fyerp-procurement`

包：`com.fyerp.procurement`

核心表：`t_purchase_request`、`t_purchase_order`、`t_purchase_receipt`

职责：采购申请、采购订单、供应商选择、到货跟踪。审批通过后发布事件，通知库存做「预计入库」、财务做「应付暂估」。供应商主数据引用主数据服务。

### 6.6 库存服务 `fyerp-inventory`

包：`com.fyerp.inventory`

核心表：`t_inventory_stock`、`t_inventory_reservation`、`t_inventory_transaction`

职责：实时库存、在途库存、预留库存、安全库存。库存扣减采用本地事务 + 分布式锁/Redis 原子操作。库存服务不感知订单实体，只响应消息或 API。

### 6.7 财务服务 `fyerp-finance`

包：`com.fyerp.finance`

核心表：`t_finance_receivable`、`t_finance_payable`、`t_finance_voucher`、`t_finance_cost_record`

职责：业财一体化翻译层。消费应收/应付/成本变动事件生成凭证与流水，**不直连业务库**。

### 6.8 流程编排服务 `fyerp-workflow`

包：`com.fyerp.workflow`

- `bpmn/`：流程定义文件（`.bpmn20.xml`）
- `listener/`：Flowable 监听器（任务创建、超时、流程结束）
- `service/`：流程发起、待办查询、审批操作

职责：把审批从业务服务剥离。业务服务只发起流程实例并传业务上下文，Flowable 负责流转、待办、超时提醒；流程结束发布「审批结果事件」，业务服务消费后回写状态。Flowable 表与业务表物理分离（独立 schema 或独立库）。

### 6.9 通知服务 `fyerp-notification`

包：`com.fyerp.notification`

- `channel/`：站内信、邮件、短信、推送的策略实现
- `consumer/`：各业务事件消费者

职责：典型事件驱动消费者，不被业务服务同步调用。

### 6.10 AI 与知识库服务 `fyerp-ai`

包：`com.fyerp.ai`

- `chat/`：对话接口、会话记忆
- `rag/`：文档摄取、切分、向量化、检索
- `tool/`：Function Calling 工具（如「查询订单状态」）
- `vector/`：PgVector 相关配置与仓储

职责：基于 Spring AI 提供对话与 RAG 检索；向量数据存 PgVector。业务写操作一律通过受控工具调用下游服务，并做权限校验。

### 6.11 可选服务

- `fyerp-production`（`com.fyerp.production`）：生产工单、BOM 展开、领料、完工汇报。
- `fyerp-wms`（`com.fyerp.wms`）：仓库、库位、拣货、发货、盘点。与库存服务的区别——库存管「数量状态」，WMS 管「物理位置与作业」。初期可合并进库存服务，逻辑稳定后再拆。

---

## 7. 关键代码示例

### 7.1 启动类

```java
package com.fyerp.sales;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.fyerp.common.api")
@MapperScan("com.fyerp.sales.mapper")
public class SalesApplication {
    public static void main(String[] args) {
        SpringApplication.run(SalesApplication.class, args);
    }
}
```

### 7.2 服务配置 `application.yml`

```yaml
server:
  port: 8083

spring:
  application:
    name: fyerp-sales
  config:
    import:
      - nacos:fyerp-common.yaml
      - nacos:fyerp-sales.yaml
  cloud:
    nacos:
      discovery:
        server-addr: 127.0.0.1:8848
        namespace: fyerp-dev
      config:
        server-addr: 127.0.0.1:8848
        namespace: fyerp-dev
        file-extension: yaml
  datasource:
    driver-class-name: org.postgresql.Driver
    url: jdbc:postgresql://127.0.0.1:5432/fyerp_sales
    username: fyerp
    password: fyerp

mybatis-plus:
  mapper-locations: classpath*:mapper/**/*.xml
  type-aliases-package: com.fyerp.sales.entity
  global-config:
    db-config:
      id-type: auto
      logic-delete-field: deleted
      logic-delete-value: 1
      logic-not-delete-value: 0

rocketmq:
  name-server: 127.0.0.1:9876
  producer:
    group: PID_FYERP_SALES
    send-message-timeout: 3000

sa-token:
  token-name: fyerp-token
  timeout: 7200
  active-timeout: -1
  is-concurrent: true
  is-share: false
  token-style: uuid
  is-log: false
```

### 7.3 统一返回体（`fyerp-common-core`）

```java
package com.fyerp.common.core.result;

import java.io.Serializable;

public class Result<T> implements Serializable {
    private int code;
    private String message;
    private T data;
    private long timestamp;

    public static <T> Result<T> ok(T data) {
        Result<T> r = new Result<>();
        r.code = 200;
        r.message = "success";
        r.data = data;
        r.timestamp = System.currentTimeMillis();
        return r;
    }

    public static <T> Result<T> fail(int code, String message) {
        Result<T> r = new Result<>();
        r.code = code;
        r.message = message;
        r.timestamp = System.currentTimeMillis();
        return r;
    }
    // getter / setter 省略
}
```

### 7.4 全局异常处理（`fyerp-common-web`）

```java
package com.fyerp.common.web.handler;

import com.fyerp.common.core.exception.BizException;
import com.fyerp.common.core.result.Result;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BizException.class)
    public Result<Void> handleBiz(BizException e) {
        return Result.fail(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public Result<Void> handleOther(Exception e) {
        return Result.fail(500, "系统繁忙，请稍后重试");
    }
}
```

### 7.5 Sa-Token 网关前置校验（WebFlux）

```java
package com.fyerp.gateway.filter;

import cn.dev33.satoken.reactor.filter.SaReactorFilter;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SaTokenGatewayConfig {

    @Bean
    public SaReactorFilter saReactorFilter() {
        return new SaReactorFilter()
                .addInclude("/**")
                .addExclude("/auth/login", "/auth/captcha", "/actuator/**")
                .setAuth(obj -> SaRouter.match("/**")
                        .check(r -> StpUtil.checkLogin()))
                .setError(e -> "{\"code\":401,\"message\":\"未登录或登录已过期\"}");
    }
}
```

> 网关只做「是否登录 + 粗粒度路由权限」；数据权限、按钮权限等业务级判断在业务服务用 `@SaCheckPermission` 完成。

### 7.6 MyBatis-Plus 实体与 Mapper

```java
package com.fyerp.sales.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("t_sales_order")
public class SalesOrder {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String orderNo;
    private Long customerId;
    private BigDecimal totalAmount;
    private String status;          // DRAFT / CONFIRMED / SHIPPED / CLOSED
    private LocalDateTime confirmTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
    // getter / setter 省略
}
```

```java
package com.fyerp.sales.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fyerp.sales.entity.SalesOrder;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SalesOrderMapper extends BaseMapper<SalesOrder> {
}
```

### 7.7 RocketMQ 事件生产与消费

```java
package com.fyerp.sales.mq.producer;

import com.fyerp.common.mq.event.SalesOrderConfirmedEvent;
import org.springframework.rocketmq.core.RocketMQTemplate;
import org.springframework.stereotype.Component;

@Component
public class SalesOrderEventProducer {

    private final RocketMQTemplate rocketMQTemplate;

    public SalesOrderEventProducer(RocketMQTemplate rocketMQTemplate) {
        this.rocketMQTemplate = rocketMQTemplate;
    }

    /** 订单确认后发布事件，库存/财务各自消费 */
    public void publishConfirmed(SalesOrderConfirmedEvent event) {
        rocketMQTemplate.syncSend("fyerp-sales-order-confirmed", event);
    }
}
```

```java
package com.fyerp.inventory.mq.consumer;

import com.fyerp.common.mq.event.SalesOrderConfirmedEvent;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

@Component
@RocketMQMessageListener(
        topic = "fyerp-sales-order-confirmed",
        consumerGroup = "GID_INVENTORY_ORDER_CONFIRMED"
)
public class InventoryReservedConsumer implements RocketMQListener<SalesOrderConfirmedEvent> {

    @Override
    public void onMessage(SalesOrderConfirmedEvent event) {
        // 幂等校验（事件 ID 去重）→ 预留库存
    }
}
```

> 可靠性策略：生产端用**事务消息**或**本地消息表**保证「业务落库 + 消息发出」原子性；消费端用事件 ID 做幂等表去重，失败进入重试与死信队列并告警。

### 7.8 库存扣减（分布式锁 + 本地事务）

```java
package com.fyerp.inventory.service.impl;

import com.fyerp.common.redis.lock.DistributedLock;
import com.fyerp.inventory.mapper.InventoryStockMapper;
import com.fyerp.inventory.service.InventoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryServiceImpl implements InventoryService {

    private final InventoryStockMapper stockMapper;
    private final DistributedLock lock;

    public InventoryServiceImpl(InventoryStockMapper stockMapper, DistributedLock lock) {
        this.stockMapper = stockMapper;
        this.lock = lock;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deduct(Long materialId, int quantity) {
        String key = "inventory:deduct:" + materialId;
        return lock.tryLock(key, 3, 10, () -> {
            int updated = stockMapper.deductAtomically(materialId, quantity);
            return updated > 0;   // 0 表示库存不足，业务层抛 BizException
        });
    }
}
```

对应 SQL 用条件更新保证原子性：

```sql
UPDATE t_inventory_stock
   SET available_qty = available_qty - #{quantity},
       update_time = NOW()
 WHERE material_id = #{materialId}
   AND available_qty >= #{quantity}
   AND deleted = 0;
```

### 7.9 Flowable 流程发起与结果回调

```java
package com.fyerp.workflow.service.impl;

import org.flowable.engine.RuntimeService;
import org.springframework.stereotype.Service;
import java.util.Map;

@Service
public class WorkflowServiceImpl implements WorkflowService {

    private final RuntimeService runtimeService;

    public WorkflowServiceImpl(RuntimeService runtimeService) {
        this.runtimeService = runtimeService;
    }

    @Override
    public String startApproval(String processKey, String bizType, Long bizId, Map<String, Object> variables) {
        Map<String, Object> vars = Map.of(
                "bizType", bizType,
                "bizId", bizId,
                "applicant", variables.get("applicant")
        );
        return runtimeService.startProcessInstanceByKey(processKey, bizId.toString(), vars)
                .getProcessInstanceId();
    }
}
```

流程结束监听器发布事件，业务服务消费后回写：

```java
package com.fyerp.workflow.listener;

import com.fyerp.common.mq.event.ApprovalFinishedEvent;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.ExecutionListener;
import org.springframework.rocketmq.core.RocketMQTemplate;
import org.springframework.stereotype.Component;

@Component("approvalFinishedListener")
public class ApprovalFinishedListener implements ExecutionListener {

    private final RocketMQTemplate rocketMQTemplate;

    public ApprovalFinishedListener(RocketMQTemplate rocketMQTemplate) {
        this.rocketMQTemplate = rocketMQTemplate;
    }

    @Override
    public void notify(DelegateExecution execution) {
        ApprovalFinishedEvent event = new ApprovalFinishedEvent(
                execution.getProcessInstanceId(),
                (String) execution.getVariable("bizType"),
                (Long) execution.getVariable("bizId"),
                (String) execution.getVariable("approveResult")
        );
        rocketMQTemplate.syncSend("fyerp-workflow-approval-finished", event);
    }
}
```

### 7.10 Spring AI + PgVector

```yaml
spring:
  ai:
    openai:
      api-key: ${OPENAI_API_KEY}
      base-url: https://api.openai.com
      chat.options.model: gpt-4o-mini
      embedding.options.model: text-embedding-3-small
    vectorstore:
      pgvector:
        index-type: HNSW
        distance-type: COSINE_DISTANCE
        dimensions: 1536
        initialize-schema: true
```

```java
package com.fyerp.ai.rag;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class KnowledgeBaseService {

    private final VectorStore vectorStore;

    public KnowledgeBaseService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public void ingest(List<Document> docs) {
        vectorStore.add(docs);
    }

    public List<Document> retrieve(String query, int topK) {
        return vectorStore.similaritySearch(
                org.springframework.ai.vectorstore.SearchRequest.builder()
                        .query(query).topK(topK).build());
    }
}
```

---

## 8. 横切能力设计

| 能力 | 落地方式 | 所在模块 |
|---|---|---|
| 统一返回体 | `Result<T>` | `fyerp-common-core` |
| 全局异常 | `@RestControllerAdvice` + `BizException` | `fyerp-common-web` |
| 参数校验 | Jakarta Validation + 分组校验 | `fyerp-common-web` |
| 审计字段 | MyBatis-Plus `MetaObjectHandler` 自动填充 | `fyerp-common-mybatis` |
| 多环境配置 | Nacos 配置 + `spring.config.import` | 各服务 |
| 服务间调用 | OpenFeign + Fallback + 超时/重试 | `fyerp-common-api` |
| 缓存 | Redis + Spring Cache 注解，主数据本地缓存 | `fyerp-common-redis` |
| 分布式锁 | Redis Lua 脚本 / Redisson | `fyerp-common-redis` |
| 幂等消费 | 事件 ID 去重表 | `fyerp-common-mq` |
| 操作日志 | AOP + MDC + 异步落库 | `fyerp-common-log` |
| 限流熔断 | Sentinel（网关 + 服务侧） | 网关 / 各服务 |
| 接口文档 | SpringDoc，网关聚合 | `fyerp-common-web` |

---

## 9. 数据库与中间件

### 9.1 数据库划分

| 服务 | 数据库 / Schema | 说明 |
|---|---|---|
| auth、master-data、sales、procurement、inventory、finance | 各自独立 schema（`fyerp_auth`、`fyerp_sales` …） | 服务间不跨库 join |
| workflow | 独立 schema `fyerp_flowable` | Flowable 表与业务表隔离 |
| ai | schema `fyerp_ai` + PgVector 扩展 | 向量表与业务表同实例不同 schema |

命名规范：表名 `t_{域}_{实体}`（如 `t_sales_order`），主键 `id`，外键列 `xxx_id`，逻辑删除 `deleted`，时间列 `create_time` / `update_time`。

### 9.2 中间件清单

| 组件 | 端口（默认） | 用途 |
|---|---|---|
| Nacos | 8848 | 注册中心 + 配置中心 |
| RocketMQ | 9876 / 10911 | 事件驱动、事务消息 |
| Redis | 6379 | 缓存、会话、分布式锁 |
| PostgreSQL | 5432 | 业务数据 + PgVector |
| Prometheus / Grafana | 9090 / 3000 | 指标与监控 |

本地一键启动：

```bash
docker compose up -d nacos redis postgres rocketmq-namesrv rocketmq-broker
```

---

## 10. 开发与部署约定

**接口规范**

- 风格：RESTful，资源名用复数，如 `GET /sales/orders/{id}`
- 版本：URL 前缀 `/api/v1`
- 统一响应：`Result<T>`；分页统一 `PageResult<T>`
- 鉴权：请求头 `fyerp-token`（Sa-Token）

**分支与提交**

- `main`（稳定）/ `dev`（集成）/ `feature/xxx`（功能）
- 提交信息遵循 Conventional Commits：`feat(sales): 支持订单折扣审批`

**构建与运行**

```bash
# 全量构建
mvn clean install -DskipTests

# 单独启动某个服务
mvn -pl fyerp-sales -am spring-boot:run
```

**容器化**：每个服务提供 `Dockerfile`（多阶段构建，基于 `eclipse-temurin:21-jre`），配合 `docker-compose.yml` 编排；生产建议 K8s + HPA，网关 与 无状态服务多副本。

**学习路线建议**

1. 先跑通 `nacos + gateway + auth + master-data`，把「注册发现 + 统一鉴权 + 主数据引用」打通。
2. 再做 `sales → inventory` 的消息闭环，理解事件驱动与幂等。
3. 接入 `finance` 的应收事件，体会业财解耦。
4. 引入 `workflow`，把折扣审批从销售服务里剥离。
5. 最后接 `ai`，用 PgVector 做 ERP 知识库问答。

---

## 许可证

本项目仅用于学习研究，请参考各依赖组件的开源协议。
