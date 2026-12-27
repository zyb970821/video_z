# Java 企业级编码规范（Spring Boot + MyBatis-Plus）

> 本规范适用于本项目所有后端 Java 代码。AI 助手在生成、修改 Java 代码时，必须遵守本规范。  
> 优先级：本规范 > 通用建议 > AI 默认习惯。

## 一、分层架构（强制）

严格遵守三层架构，职责清晰、禁止越层：

```
controller  控制器：解析请求参数、调用 service、格式化响应。绝不写业务逻辑
service     服务层：承载业务规则与编排。不依赖 HttpServletRequest / HttpServletResponse
mapper      持久层：只负责数据访问。BaseMapper 方法不加业务逻辑
entity      实体：与数据库表一一对应，只放字段，不放业务方法
dto         请求体对象：接口入参校验
vo          响应体对象：接口出参组装
config      配置类
common      通用工具、常量、异常、返回结构
```

**硬性规则：**

- Controller 中不得出现 `if (xxx == null)` 之类的业务判断，一律下沉到 Service。
- Service 方法签名不得出现 `HttpServletRequest`、`HttpServletResponse`、`@RequestParam` 等 HTTP 类型。
- Mapper 只做数据访问，多表联查用 XML 或注解 SQL，不写业务规则。
- 禁止在 Controller 里直接调用 Mapper（除非极简单的只读查询，且需说明理由）。

## 二、命名规范（强制）

| 类型  | 规则             | 示例                |
| --- | -------------- | ----------------- |
| 类名  | 大驼峰 PascalCase | `UserController`  |
| 方法名 | 小驼峰 camelCase  | `getUserById`     |
| 变量  | 小驼峰            | `userList`        |
| 常量  | 全大写 + 下划线      | `MAX_RETRY_COUNT` |
| 包名  | 全小写，公司域名倒序     | `com.zyb.video`   |

- 布尔变量/方法避免用 `flag`、`is` 开头的别扭命名，用有业务含义的词：`enabled`、`hasPermission`。
- 避免拼音命名、避免 `a`/`b`/`tmp` 等无意义缩写。
- Controller 方法名按语义：`list` / `getById` / `create` / `update` / `delete`。

## 三、统一返回结构（强制）

所有 Controller 接口返回统一结构，不直接返回裸对象：

```java
public class Result<T> {
    private Integer code;    // 0 成功，非 0 失败
    private String message;  // 提示信息
    private T data;          // 业务数据
}
```

- 成功：`Result.success(data)`；失败：`Result.fail(code, message)`。
- 分页返回统一用 `PageResult<T>`（含 `list`、`total`、`pageNum`、`pageSize`）。
- 禁止接口直接返回 `Map`、`String`、`Boolean` 作为顶层响应。

## 四、异常处理（强制）

- 定义业务异常类，如 `BusinessException`（含 `code`、`message`）。
- 全局异常处理器 `@RestControllerAdvice` 统一捕获，返回 `Result`，**绝不返回堆栈**。
- 区分处理：
  - 业务异常 → 返回业务 code + 友好提示
  - 参数校验异常（`MethodArgumentNotValidException`）→ 返回 400 语义的提示
  - 未捕获异常 → 记录日志（含 requestId），返回「系统繁忙」等兜底文案

## 五、参数校验（强制）

- 入参 DTO 使用 JSR-303 注解：`@NotNull` / `@NotBlank` / `@Size` / `@Email` 等。
- Controller 用 `@Validated` 触发校验，不在 Service 里重复手写一堆 if 判空。
- 绝不信任客户端数据：能校验的字段一律在边界校验。

## 六、MyBatis-Plus 规范（强制，本项目专属）

- 实体继承 `BaseEntity`，公共字段（`id`、`createTime`、`updateTime`、`deleted`）放在 `BaseEntity` 复用。
- `@TableLogic` 标注逻辑删除字段（本项目为 `deleted`），删除走逻辑删除，不用物理删除。
- 自动填充字段用 `@TableField(fill = ...)` + `MetaObjectHandler`，`createBy`/`updateBy`/`createTime`/`updateTime` 由填充器统一处理，禁止手动 set。
- 实体字段名与数据库列名不一致时用 `@TableField("列名")` 显式映射。
- 复杂查询写 XML，简单查询用 LambdaQueryWrapper，禁止拼接字符串 SQL（防 SQL 注入）。

## 七、日志（强制）

- 统一使用 SLF4J + Lombok `@Slf4j`，禁止 `System.out.println`。
- 日志级别：`log.info` 记录关键节点，`log.error` 记录异常（带 requestId）。
- **禁止记录**：密码、token、身份证号、手机号等敏感信息（脱敏后再记录）。

## 八、配置与安全（强制）

- 所有配置从 `application.yml` 的环境变量占位符读取（如 `${JWT_SECRET}`），密钥不硬编码、不提交 `.env`。
- 敏感信息不进日志、不进返回体。
- 数据库连接、Redis 等配置走配置中心或环境变量。

## 九、注释规范

- 类、公共方法写 JavaDoc 注释，说明「做什么」而非「怎么做」。
- 复杂业务逻辑写行内注释解释「为什么这么写」。
- 禁止无意义的注释（如 `// 定义一个变量`）。
- 方法超过 50 行应拆分，命名自解释优先于注释。

## 十、代码风格

- 4 空格缩进，不用 Tab。
- 每行不超过 120 字符。
- 导入不使用通配符 `import java.util.*`。
- 优先使用 `Optional`、`Stream` 处理集合与可空，减少 null 判断。
- 常量用 `static final`，魔法值（`0`/`1`/`"admin"`）提取为枚举或常量。
