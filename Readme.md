# DeepSeekAdapter

用于更方便地调用AI功能，如同调用一个函数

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
