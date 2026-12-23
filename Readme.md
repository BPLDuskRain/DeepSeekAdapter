# DeepSeekAdapter

用于更方便地调用AI功能，如同调用一个函数

## ChatCompletionsApi

对接ChatCompletions API接口

一个实例代表一套上下文

### 字段

- `messages`已提交的历史信息
- `lastMessage`待提交的最后一条模型响应信息
- `systemMessage`可选的系统信息，用于快速装配请求
- `latestReminderMessage`可选的用户元信息，用于快速装配请求
- `tools/functionContainer`工具定义和对应的Java方法映射
- `toolAnalyser/toolCallAnalyser`解析工具定义/解析工具调用并执行

### 初始化

构造函数要求传入`apiKeyName`，最终会在`ApiKeyHolder`中找到真实`apiKey`

如果手动使用多轮对话，请确保响应后手动回填`lastMessage`

其他可选传入值

- `systemMessage` 系统消息
  - 使用`setSystemMessage`方法修改
  - 在多轮对话中修改会覆盖历史消息，破坏缓存命中
- `latestReminderMessage` 用户元信息
  - 使用`setLatestReminderMessage`方法修改
  - 在快速构造中，该信息不会拼入历史，而是在请求时自动装配到用户信息前
  - `request` 构造路径不会自动插入 `latestReminderMessage`


### 方法

- `chat` 非流式，强制覆盖：`stream = false, streamOptions = null`
  - 其他字段由调用方负责构造
  - 若使用此方法进行多轮会话，需自行维护历史消息
- `streamChat`流式，强制覆盖：`stream = true`
  - 其他字段由调用方负责构造
  - 若使用此方法进行多轮会话，需自行读流、拼装、维护历史消息
- `singleChat`/`streamSingleChat`：无状态，不修改对象字段
  - `request`构造：即`chat`/`streamChat`
  - `model, user`构造：
    - 自动拼装消息组：`systemMessage?`和`latestReminderMessage?`
    - 生成最简请求
    - 调用`request`构造
  - `request, listener`构造：
    - 监听器处理回复，流式额外处理拼装
    - 调用`request`构造
  - `model, user, listener`构造：
    - 自动拼装消息组：`systemMessage?`和`latestReminderMessage?`
    - 生成最简请求
    - 调用`request, listener`构造
- 单轮`multiChat`/`streamMultiChat`：状态保存在对象中，直接使用时调用者需要外部`setLastMessage`回传响应消息
  - `request`构造：带消息回滚的`chat`/`streamChat`
  - `model, user`构造：用户轮
    - 自动拼装消息组：`systemMessage?`、`lastMessage`和`latestReminderMessage?`
    - 生成最简请求
    - 带回滚调用`request`构造
  - `model, tool`构造：工具轮
    - 自动拼装消息组：`systemMessage?`、`lastMessage`和`toolMessage`
    - 生成最简请求
    - 带回滚调用`request`构造
- 多轮`multiChat`/`streamMultiChat`：监听器处理回复，流式额外处理拼装
  - `request, listener`构造：
    - 视为完整的起始历史，覆盖`meesages`，置空`lastMessage`
    - 自定义属性全程保留
    - 每轮调用`request`构造
  - `model, user, listener`构造：
    - 生成最简请求
    - 用户轮调用`model, user`构造
    - 工具轮调用`model, tool`构造
- `addTools` 通过bean或Class添加带`@ToolMethod`注解的工具方法
- `clearTools` 清除已保存的工具方法
- `executeTools` 执行工具调用

## 监听器

在自动多轮对话中使用时：
- `onStart()` 每轮请求前调用一次
- `onComplete(response)` 每轮收到完整响应后调用一次，调用前 `lastMessage` 已经更新为该轮响应
- `onChunk(chunk)` 仅流式，每个流式 chunk 调用
- `onError(e)` 只在发生异常时调用一次，单轮回滚到请求前，多轮回滚到调用前

## 字段约束

基于本项目JACKSON默认使用的空值不发策略，可进行Java行为映射

| 约束                | 发送            | 接收            |
|-------------------|---------------|---------------|
| REQUIRED          | 必发notnull     | 必回notnull     |
| （默认）              | 可发，发送则notnull | 可回，回复则notnull |
| REQUIRED NULLABLE | 必发，可null      | 必回，可null      |
| NULLABLE          | 不发/发null均可    | 不回/回null均可    |

| 约束                | 发送注解                                               | 期望发送行为        | 实际发送行为              |
|-------------------|----------------------------------------------------|---------------|---------------------|
| REQUIRED          | /                                                  | 必发notnull     | 非空必发 null不发 无运行时判断  |
| （默认）              | @Nullable                                          | 可发，发送则notnull | null阻断不发，发送则notnull |
| REQUIRED NULLABLE | @JsonInclude(JsonInclude.Include.ALWAYS) @Nullable | 必发，可null      | 需要字段层面修改JACKSON策略   |
| NULLABLE          | @Nullable                                          | 不发/发null均可    | 收窄为默认               |

| 约束                | 接收注解      | 期望接收行为        | 实际接收行为                     |
|-------------------|-----------|---------------|----------------------------|
| REQUIRED          | /         | 必回notnull     | 预料外不回/预料外null -> null      |
| （默认）              | @Nullable | 可回，回复则notnull | 不回 -> null，预料外null -> null |
| REQUIRED NULLABLE | @Nullable | 必回，可null      | null -> null，预料外不回 -> null |
| NULLABLE          | @Nullable | 不回/回null均可    | 不回/null->null              |
