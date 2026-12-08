---
paths:
  - "**/src/test/**/*.kt"
  - "**/src/test/**/*.java"
  - "**/src/*Test/**/*.kt"
  - "**/src/*Test/**/*.java"
---

# 测试规范（Test Conventions）

> 仅作用于测试源集（`src/test/`、`src/*Test/`）。基于 JUnit 5。

## 1. 命名规范（强制）

### 1.1 方法名必须使用英文

- 测试方法名使用 **英文 lowerCamelCase**，语义清晰、可 grep。
- 禁止使用中文、拼音、数字编号（`test1` / `test_场景_1`）作为方法名。
- 禁止使用 Kotlin 反引号包裹的中文方法名（`` fun `中文方法名`() ``）。

### 1.2 必须使用 `@DisplayName` 描述中文语义

- 每个 `@Test` / `@ParameterizedTest` 方法必须配一个 `@DisplayName`，内容为 **简体中文**，描述"被测行为 + 期望结果"。
- 禁止用英文 `@DisplayName`，禁止省略 `@DisplayName` 只留方法名。

### 1.3 示例

✅ 正确：

```kotlin
@Test
@DisplayName("List<String> 字段类型的 displayName 应为 List<String>")
fun fieldTypeListOfStringDisplayName() {
    val t = FieldType.LIST(FieldType.STRING)
    assertEquals("List<String>", t.displayName)
}
```

❌ 错误：方法名用中文

```kotlin
@Test
fun `List String 字段类型的 displayName 应为 List String`() { ... }
```

❌ 错误：缺少 `@DisplayName`

```kotlin
@Test
fun fieldTypeListOfStringDisplayName() { ... }
```

❌ 错误：`@DisplayName` 使用英文

```kotlin
@Test
@DisplayName("FieldType.LIST displayName should be List<String>")
fun fieldTypeListOfStringDisplayName() { ... }
```

## 2. 组织规范

### 2.1 `@Nested` 分组的 `@DisplayName` 同样使用中文

```kotlin
@Nested
@DisplayName("枚举字段解码的边界情况")
inner class EnumDecodeEdge { ... }
```

### 2.2 参数化测试

- `@ParameterizedTest` 使用 `name = "[{index}] ..."` 参数模板时，模板文案使用中文。
- 方法名保持英文 lowerCamelCase。

```kotlin
@ParameterizedTest(name = "[{index}] 输入 {0} 应编码为 {1}")
@MethodSource("varintCases")
@DisplayName("VarInt 编码覆盖典型边界值")
fun varintEncodesBoundaryValues(input: Int, expected: ByteArray) { ... }
```

## 3. 断言与注释

- 断言失败消息（`assertEquals(expected, actual, "...")` 第三参数）使用中文。
- 测试内部注释沿用仓库注释规范：仅中文注释，禁止英文注释（参见 `.claude/rules/comments.md`）。

## 4. 文件与类命名

- 测试类命名沿用被测类 + `Test` 后缀，保持英文 UpperCamelCase（例 `PacketBuilderTest`）。
- 测试类本身**不强制** `@DisplayName`，但如需补充上下文，使用中文 `@DisplayName`。

## 5. 测试与守卫禁止扫描真实源码（强制）

**测试不得 `readText` / `readLines` 读取源码文件后对文本做字符串匹配或包含判断**（含 `assertTrue(text.contains("..."))` 这类形态）。

**为什么**：这类测试断言的是"源码里存在某段文字"，而不是"程序行为正确"。它有三个致命问题：

1. 改注释、改格式、换行重排都会让它假红；
2. 真正行为被改坏时它照样绿（文字还在，行为没了）；
3. 它把测试与**实现写法**焊死，重构立刻受阻。

**应当改为**断言行为、产物或结构化信息：

- **行为**：调用被测对象，断言其返回值 / 副作用 / 抛出的异常。
- **产物**：断言构建产出（jar 内容、生成的文件、落盘的配置）——用结构化方式读（解析后的对象），而非对源文本做子串匹配。
- **编译产物**：需要确认"注解/签名是否存在"时，读**字节码**（如 ASM / 反射加载编译后的类），而不是读源码字符串。

此规则同样适用于构建守卫。测试与守卫禁止把仓库里的真实源码或构建脚本作为检查输入，包括遍历源码目录、读单个文件、解析语法树或匹配文本。测试可以使用显式夹具和被测程序生成的结果。

## 6. 检查清单

提交测试代码前自查：

- [ ] 每个 `@Test` / `@ParameterizedTest` 方法名是英文 lowerCamelCase
- [ ] 每个 `@Test` / `@ParameterizedTest` 带中文 `@DisplayName`
- [ ] `@Nested` 分组有中文 `@DisplayName`
- [ ] 断言失败消息、测试内注释均为中文
- [ ] 方法名可直接 grep 定位（不依赖 `@DisplayName` 搜索）
- [ ] 测试未读取真实源码文本做断言，断言的是行为 / 产物 / 结构化信息（§5）
