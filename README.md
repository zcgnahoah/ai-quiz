# AI 面试刷题问答小站（ai-quiz）

面向 Java 后端校招的刷题 + AI 讲解工具：单选刷题、判题解析、错题本、收藏、分类正确率统计，以及可以围绕某道题追问的大模型问答。

技术栈：Spring Boot 3.3.5 + Java 21 + MyBatis-Plus + MySQL 8 / H2 + Redis + RabbitMQ（可降级）+ 大模型 OpenAI 兼容接口 + Vue 3 + Element Plus

---

## 1. 功能清单

- 注册 / 登录（BCrypt + JWT）
- **刷题**：8 个分类（Java 基础 / 集合 / 并发 / JVM / MySQL / Redis / Spring / 计算机网络）、26 道高频题，按分类和难度随机抽题
- **判题**：提交后返回对错、正确答案、解析；抽题接口不返回答案（防作弊）
- **错题本**：按「最近一次作答为错误」筛选，答对后自动移出
- **收藏**：题目收藏 / 取消、收藏列表分页
- **统计**：累计答题、正确率、今日答题、覆盖题数、各分类正确率（带「需加强 / 已掌握」标签）
- **AI 问答**：围绕某道题追问、快捷提问、对话历史；未配置密钥时自动走本地题库兜底

---

## 2. 快速开始（推荐：H2 免安装模式）

H2 模式不需要 MySQL / Redis / RabbitMQ / 大模型密钥，启动即有题库和演示账号。

### 2.1 启动后端

```bash
cd ai-quiz/backend

java -jar target/ai-quiz-1.0.0.jar --spring.profiles.active=h2

# 或者
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

看到 `Started AiQuizApplication` 即成功，端口 **8081**（项目一占 8080，两个可以同时跑）。

### 2.2 启动前端

```bash
cd ai-quiz/frontend
npm install
npm run dev
```

浏览器打开 <http://localhost:5174>

### 2.3 演示账号

| 账号 | 密码 | 角色 |
| --- | --- | --- |
| student | 123456 | USER |
| admin | 123456 | ADMIN |

---

## 3. 接真实大模型（可选，30 秒）

项目用的是 **OpenAI 兼容协议**（`/v1/chat/completions`），DeepSeek、通义、智谱、Moonshot 都通用。

```powershell
# Windows PowerShell
$env:AI_API_KEY="sk-你的密钥"
$env:AI_API_URL="https://api.deepseek.com/v1/chat/completions"
$env:AI_MODEL="deepseek-chat"
java -jar target/ai-quiz-1.0.0.jar --spring.profiles.active=h2
```

```bash
# Linux / macOS
export AI_API_KEY=sk-你的密钥
java -jar target/ai-quiz-1.0.0.jar
```

不配密钥也能用：`AiClient` 返回 null 时自动走 `AiChatServiceImpl.fallback()`，从题库里用中文 2-gram 相似度找最相关的题并返回解析，接口 `mode` 字段返回 `FALLBACK`，前端会显示「本地题库兜底」标签。

**安全说明**：密钥只从环境变量 / 配置文件读取，代码和仓库里没有任何硬编码密钥。

---

## 4. 用 MySQL 跑（正式模式）

```bash
mysql -uroot -p -e "CREATE DATABASE ai_quiz DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;"
mysql -uroot -p ai_quiz < src/main/resources/db/schema-mysql.sql
mysql -uroot -p ai_quiz < src/main/resources/db/data-mysql.sql

$env:MYSQL_PASSWORD="你的密码"
java -jar target/ai-quiz-1.0.0.jar
```

---

## 5. 开启 RabbitMQ（可选，默认关闭）

本机没装 RabbitMQ 时保持默认 `app.mq.enabled=false`，答题事件走本地线程池（`@Async`）异步清理统计缓存，**功能完全不受影响**。

装了 RabbitMQ 且想演示 MQ 时：

```bash
java -jar target/ai-quiz-1.0.0.jar --spring.profiles.active=h2 --app.mq.enabled=true
```

此时 `MqPracticeEventPublisher` 发消息、`PracticeEventConsumer` 消费并清理缓存，接口返回的行为完全一致——这就是"降级开关"的设计意图。

---

## 6. 接口文档

<http://localhost:8081/swagger-ui.html>

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | /api/auth/register | 注册并登录 |
| POST | /api/auth/login | 登录 |
| GET | /api/auth/me | 当前用户 |
| GET | /api/category/list | 分类列表（免登录，Redis 缓存 10 分钟） |
| GET | /api/question/random?categoryId=&difficulty= | 随机抽题（不返回答案） |
| GET | /api/question/{id} | 题目详情 |
| POST | /api/practice/submit | 提交答案，返回对错 + 解析 |
| GET | /api/practice/stats | 我的统计（缓存 60 秒） |
| GET | /api/practice/wrong?limit= | 错题本 |
| POST/DELETE | /api/favorite/{questionId} | 收藏 / 取消收藏 |
| GET | /api/favorite/list | 收藏列表（分页） |
| POST | /api/ai/chat | AI 问答（mode=AI / FALLBACK） |
| GET | /api/ai/history | 对话历史 |
| GET | /api/ai/status | 当前 AI 状态 |

---

## 7. 目录结构

```
ai-quiz/
├── backend/
│   ├── src/main/java/com/example/quiz/
│   │   ├── common/        R / ResultCode / PageResult / 全局异常
│   │   ├── config/        拦截器、Swagger、缓存客户端、线程池、AI 配置、演示数据
│   │   ├── security/      JWT + 登录拦截器 + ThreadLocal 上下文
│   │   ├── entity/        User / Category / Question / Favorite / PracticeRecord / ChatMessage
│   │   ├── mapper/        MyBatis-Plus Mapper + 自定义聚合查询
│   │   ├── dto/ vo/       入参 / 出参
│   │   ├── service/impl/  业务逻辑
│   │   ├── mq/            答题事件：本地异步实现 + RabbitMQ 实现（条件装配）
│   │   ├── ai/            大模型客户端（OpenAI 兼容 + 失败返回 null）
│   │   └── controller/    REST 接口
│   └── src/main/resources/
│       ├── application.yml / application-h2.yml
│       ├── db/            MySQL / H2 两套建表 + 26 道题库
│       └── mapper/        QuestionMapper.xml、PracticeRecordMapper.xml
└── frontend/
    ├── vite.config.js     5174 端口，/api 代理到 8081
    └── src/
        ├── api/           request / auth / quiz / ai
        ├── router/        路由 + 登录守卫
        └── views/         登录、布局、刷题、AI 问答、错题本、收藏、统计
```

---

## 8. 核心设计（面试重点）

### 8.1 错题本 SQL 怎么写的

每道题可能被答多次，错题本要的是「最近一次作答为错误」：

```sql
SELECT q.*, r.create_time AS last_time
FROM practice_record r
INNER JOIN (
    SELECT question_id, MAX(id) AS last_id
    FROM practice_record WHERE user_id = ?
    GROUP BY question_id
) t ON t.last_id = r.id
INNER JOIN question q ON q.id = r.question_id
WHERE r.is_correct = 0
ORDER BY r.create_time DESC
```

子查询先锁定每道题的最后一条记录，再筛 `is_correct = 0`。这样「答错 → 答对」的题会自动从错题本消失，比 `WHERE is_correct = 0` 直接筛准确。

### 8.2 统计怎么算的

- 总览：一条聚合 SQL 同时算 `COUNT(*)`、`SUM(is_correct)`、`COUNT(DISTINCT question_id)`、今日答题数（`CASE WHEN CAST(create_time AS DATE) = CURRENT_DATE`）。
- 分类正确率：三表联查 + `GROUP BY`，百分比直接在 SQL 里 `ROUND(SUM(is_correct) * 100.0 / COUNT(*), 1)` 算出来。
- 结果缓存 60 秒；答题后通过事件（本地异步或 MQ）异步清缓存，避免每次答题都同步清 Redis 阻塞请求。

### 8.3 大模型怎么接的（可降级是重点）

```
Controller → AiChatService → AiClient.ask()
                                  ├─ 有 key：RestClient 调 OpenAI 兼容接口，超时 30s
                                  └─ 无 key / 超时 / 非 2xx：返回 null
                                        → fallback()：中文 2-gram + 英文词匹配题库，返回相关题解析
```

关键点：**AI 调用失败绝不让用户看到错误页**，前端用 `mode` 字段区分 `AI` 和 `FALLBACK` 并显示标签。

### 8.4 为什么抽题接口不返回答案

`QuestionVO` 刻意不含 `answer` / `analysis`，答案只在 `POST /api/practice/submit` 的返回里出现。否则打开 F12 就能看到答案，刷题没有意义。

### 8.5 缓存降级

`CacheClient` 把所有 Redis 操作包在 try-catch 里，Redis 不可用时直接回源查库；`app.cache.enabled=false` 时完全跳过缓存。

### 8.6 时间格式为什么单独写配置类

`application.yml` 里的 `spring.jackson.date-format` 只对 `java.util.Date` 生效，对 JDK8 的 `LocalDateTime` **不生效**——不处理的话错题本会显示 `2026-12-24T20:43:18.268411` 这样的原始串。

`config/JacksonConfig` 显式注册 `LocalDateTimeSerializer` / `LocalDateTimeDeserializer`，全局统一成 `yyyy-MM-dd HH:mm:ss`，一处配置覆盖所有 VO，不用给每个字段贴 `@JsonFormat`。

---

## 9. 面试可以主动讲的点

1. 为什么统计要缓存、缓存失效放在异步事件里而不是同步清。
2. MQ 不可用时的降级设计（`@ConditionalOnProperty` 条件装配 + 本地线程池兜底）。
3. 错题本为什么用子查询取最后一次作答。
4. 聚合 SQL 怎么写才能一次查询拿到多个指标。
5. 大模型调用为什么要设超时、为什么要兜底。
6. 密钥为什么只能走环境变量。
7. 中文 2-gram 相似度匹配的思路和局限（为什么生产环境要用向量检索）。
8. `@Async` 线程池参数怎么定，拒绝策略为什么选 `CallerRunsPolicy`。
9. 接口不返回答案的设计（数据最小化原则）。
10. JWT 无状态鉴权 + ThreadLocal 上下文 + 拦截器统一 401/403。
11. `spring.jackson.date-format` 管不到 `LocalDateTime`，为什么要单独写 `JacksonConfig` 全局注册序列化器。

---

## 10. 已知限制

- 题库 26 道，是为了演示链路完整；扩题只需往 `db/data-mysql.sql` 追加 INSERT。
- 未配大模型密钥时 `mode=FALLBACK`，回答来自本地题库，不是真实模型输出，演示时请说明。
- 演示环境用 H2 内存库，重启数据重置。
- 项目未使用 Lombok（当前 JDK 21.0.9 + Maven 3.9.9 下 Lombok 注解处理不生效），DTO/VO 手写 getter/setter。
