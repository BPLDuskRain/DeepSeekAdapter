# DeepSeekAdapter

用于更方便地调用AI功能，如同调用一个函数

## ChatCompletionsApi

对接ChatCompletions API接口

### 初始化字段

构造函数要求传入`apiKeyName`，最终会在`ApiKeyHolder`中找到真实`apiKey`

如果手动使用多轮对话，请确保响应后手动回填`lastMessage`

其他可选传入值

- `systemMessage` 系统消息
  - 使用`setSystemMessage`方法修改
  - 在多轮对话中修改会覆盖历史消息，破坏缓存命中
- `lastReminderMessage` 用户元信息
  - 使用`setLastReminderMessage`方法修改
  - 为了避免破坏缓存命中，如果选择使用这个信息，在同一轮对话中不要置空

### 方法

- `chat` 非流式、完整请求
  - `singleChat` 单次会话 
    - 提供完整请求方法
    - 提供用户消息快速生成重载
    - 提供使用监听器处理结果的重载
  - `multiChat` 多轮会话
    - 提供完整请求方法
    - 提供用户消息快速生成重载
    - 提供工具调用结果快速生成重载
    - 提供使用监听器处理结果的重载
- `streamChat`
  - `streamSingleChat` 单次会话
    - 提供完整请求方法
    - 提供用户消息快速生成重载
    - 提供使用监听器处理结果的重载
  - `streamMultiChat` 多轮会话
    - 提供完整请求方法
    - 提供用户消息快速生成重载
    - 提供工具调用结果快速生成重载
    - 提供使用监听器处理结果的重载
- `addTools` 通过bean或Class添加带`@ToolMethod`注解的工具方法
- `clearTools` 清除已保存的工具方法
- `executeTools` 执行工具调用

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
