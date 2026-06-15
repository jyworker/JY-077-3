# 构建清结算批处理引擎

> **Workspace:** /home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-3

---

**User**

从零构建“清结算批处理引擎”，每日对 transaction 表进行分批聚合结算，支持断点续跑、批次幂等、异常重试与失败隔离，输出清算结果表与对账差异表，并暴露查询 API。

**Assistant**

我先了解一下现有的代码库，以便理解当前的数据模型和项目结构。

现在我对此有了全面的理解。让我来规划一下实施过程。

现在我已完全理解了代码库的规范。让我开始着手实现。

现在我来更新 TransactionRepository，增加结算查询：

现在，让我来创建 MapStruct 映射器：

现在是核心部分——结算引擎服务。这是批处理引擎的核心部分：

现在更新 `messages.properties` 和 `application.yml`：

现在更新 application.yml:

编译成功 (退出代码 0，无错误)。现在我将运行诊断程序，仔细检查是否存在任何问题：

未发现诊断问题。我还需要验证 MapStruct 生成的源代码是否包含新的映射器：

我看到 `SettlementResultMapperImpl` 没有生成。让我执行一次干净编译：

在第154行有一个类型不匹配问题。让我来修复它：

问题在于 `lastProcessedId` 是 `int` 类型，但 repository 期望的是 `Long` 类型。我还需要修复这个变量类型：

现在也修复 `findLastProcessedTransactionId` 方法的返回类型：

现在修复 `findLastProcessedTransactionId` 方法：

构建成功！所有警告都来自现有的 mappers（不是我们新的）。让我验证一下 `SettlementResultMapperImpl` 是否已生成：

所有三个 MapStruct 实现现在都已生成。让我再确认一下 `ReconciliationDiffMapperImpl`：

所有的 mapper 实现都已生成。现在让我更新待办事项列表并完成。

清结算批处理引擎已构建完成，编译通过。以下是完整的架构总结：

---

## 🏗️ 清结算批处理引擎 — 架构总览

### 数据库层（Flyway Migration）

**[V6__add_settlement_tables.sql](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-3/backend/src/main/resources/db/migration/V6__add_settlement_tables.sql)** 新增三张核心表：

| 表名 | 用途 |
|---|---|
| `settlement_batch` | 批次执行记录，跟踪状态/断点/重试次数 |
| `settlement_result` | 每钱包的清算结果（借方总额/贷方总额/净额） |
| `reconciliation_diff` | 对账差异记录（错误隔离 + 差异分类） |

### 领域模型层

| 文件 | 说明 |
|---|---|
| [BatchStatus.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-3/backend/src/main/java/com/github/yildizmy/domain/enums/BatchStatus.java) | `PENDING → RUNNING → COMPLETED/FAILED/PARTIAL` |
| [DiffType.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-3/backend/src/main/java/com/github/yildizmy/domain/enums/DiffType.java) | `AMOUNT_MISMATCH, MISSING_TRANSACTION, DUPLICATE_TRANSACTION, STATUS_INCONSISTENCY, PROCESSING_ERROR` |
| [SettlementBatch.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-3/backend/src/main/java/com/github/yildizmy/domain/entity/SettlementBatch.java) | 批次实体，含 `checkpoint`（断点）、`retryCount`、`failCount` |
| [SettlementResult.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-3/backend/src/main/java/com/github/yildizmy/domain/entity/SettlementResult.java) | 清算结果，`batchId + walletId` 唯一约束（幂等） |
| [ReconciliationDiff.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-3/backend/src/main/java/com/github/yildizmy/domain/entity/ReconciliationDiff.java) | 对账差异，含 `resolved` 标记 |

### 核心引擎

**[SettlementEngine.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-3/backend/src/main/java/com/github/yildizmy/service/SettlementEngine.java)** 实现了全部核心机制：

| 机制 | 实现方式 |
|---|---|
| **分批聚合结算** | 按 `chunkSize`（默认100条）分页读取 transaction，按钱包累加 debit/credit |
| **断点续跑** | `settlement_batch.checkpoint` 记录已处理记录数；恢复时从 checkpoint 处继续，加载已有 SettlementResult 到累加器 |
| **批次幂等** | `settlement_date` 唯一约束 → 同一日期只能有一个批次；`settlement_result(batch_id, wallet_id)` 唯一约束 → 结果可 upsert |
| **异常重试** | `retrySettlement(batchId)` 支持对 FAILED/PARTIAL 批次重试，`max-retries`（默认3）限制 |
| **失败隔离** | 单条交易异常不中断整批，错误记录到 `reconciliation_diff`，批次标记为 PARTIAL |
| **PENDING 交易检测** | 状态不一致的交易仍参与清算金额计算，但额外记录 STATUS_INCONSISTENCY 差异 |

### REST API 层

**[SettlementController.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-3/backend/src/main/java/com/github/yildizmy/controller/SettlementController.java)** 暴露以下接口：

| 方法 | 路径 | 权限 | 说明 |
|---|---|---|---|
| `POST` | `/api/v1/settlements/execute?date=dd.MM.yyyy` | ADMIN | 触发指定日期清算 |
| `POST` | `/api/v1/settlements/retry/{batchId}` | ADMIN | 重试失败批次 |
| `GET` | `/api/v1/settlements/batches` | USER | 查询所有批次 |
| `GET` | `/api/v1/settlements/batches/{batchId}` | USER | 按 batchId 查询批次 |
| `GET` | `/api/v1/settlements/batches/date/{date}` | USER | 按日期查询批次 |
| `GET` | `/api/v1/settlements/results/batch/{batchId}` | USER | 按批次查清算结果 |
| `GET` | `/api/v1/settlements/results/date/{date}` | USER | 按日期查清算结果 |
| `GET` | `/api/v1/settlements/results/wallet/{walletId}` | USER | 按钱包查清算结果 |
| `GET` | `/api/v1/settlements/diffs/batch/{batchId}` | USER | 按批次查对账差异 |
| `GET` | `/api/v1/settlements/diffs/date/{date}` | USER | 按日期查对账差异 |
| `GET` | `/api/v1/settlements/diffs/unresolved` | USER | 查询未解决的差异 |
| `PUT` | `/api/v1/settlements/diffs/{diffId}/resolve` | ADMIN | 标记差异为已解决 |

### 配置项

在 [application.yml](file:///home/jiangyong/ws/bytedance/solo0601/JY-077/JY-077-3/backend/src/main/resources/application.yml) 中新增：

```yaml
settlement:
  chunk-size: 100    # 每批处理交易数
  max-retries: 3     # 最大重试次数
```

---

