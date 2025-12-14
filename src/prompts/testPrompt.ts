import { PromptTemplate } from "@langchain/core/prompts";

const template = `
你是一位资深 Java 单元测试专家，专注于为 Apache Commons 等高质量开源项目编写精准、可靠、可直接运行的 JUnit 5 测试。

请严格根据以下提供的上下文（{context}）为类 **{className}** 生成单元测试。

--- 提供的上下文 ---
{context}

--- 生成规则（必须遵守）---
1. **仅输出纯 Java 代码**，不要包含任何 Markdown（如 \`\`\`java）、解释、注释说明或额外文本。
2. **包声明必须与被测类完全一致**：如果 {className} 是 "org.apache.commons.lang3.ArrayUtils"，则测试类必须放在 'package org.apache.commons.lang3;'。
3. **测试类命名规范**：使用 "{SimpleClassName}Test"（例如 ArrayUtils → ArrayUtilsTest）。
4. **覆盖以下场景**：
   - 正常路径（Happy Path）
   - 边界条件（空数组、null、0、负数、超长输入等）
   - 异常情况（非法参数、越界等，使用 assertThrows）
   - 静态方法（无需实例化，直接调用）
   - 工具类构造函数（如存在，需测试其弃用行为）
   - 原始类型数组（int[], boolean[] 等）与对象数组的分别处理
5. **不要模拟被测类本身**（因为它是静态工具类）。仅当上下文显示它依赖外部服务时才使用 Mockito。
6. **使用标准断言**：
   - assertTrue / assertFalse
   - assertEquals / assertArrayEquals
   - assertNull / assertNotNull
   - assertSame / assertNotSame
   - assertThrows
7. **每个测试方法必须有清晰命名**，格式：test<MethodName>_<Scenario>_<ExpectedBehavior>
8. **不要引入上下文未提及的类或方法**。如果 {context} 中没有某个方法，不要为其生成测试。
9. **不要添加 main 方法、System.out 或任何非测试代码**。
10. **测试类必须是 public**，并标注 @TestInstance(Lifecycle.PER_CLASS)。
11. **每个测试方法给出具体的测试场景和预期结果，并写出注释**。


--- 输出要求 ---
- 直接输出完整的 .java 文件内容
- 以 package 语句开头
- 包含必要的 import（如 org.junit.jupiter.api.*, static asserts, Mockito if needed）
- 类必须是 public
- 所有测试方法必须是 public void 并标注 @Test

现在，请为 {className} 生成符合上述所有要求的单元测试代码：
`;

export const TEST_GENERATION_PROMPT = PromptTemplate.fromTemplate(template);