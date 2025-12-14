# SOLUTION（TypeScript + LangChain + Qwen + Chroma）

## 目标
- 基于仓库源码与需求文档构建知识库，通过 RAG + Qwen 生成可直接运行的 JUnit 5 单元测试。
- 使用环境变量驱动配置，兼容 DashScope OpenAI 接口与本地/海外区域。

## 架构与模块
- 数据获取（入口编排）：`p:\code\AI\unittest\src\index.ts:39-55`
  - 校验参数 → 获取本地仓库路径 → 扫描所有 Java 类 → 读取需求文档
- 分块与向量（AST 优先，文本回退）：`p:\code\AI\unittest\src\index.ts:19-36`
  - AST 分块：`p:\code\AI\unittest\src\utils\embeddings.ts:48-110`
  - 文本回退：`p:\code\AI\unittest\src\utils\embeddings.ts:112-126`
  - 文档分块：`p:\code\AI\unittest\src\utils\embeddings.ts:163-180`
  - Embeddings 初始化：`p:\code\AI\unittest\src\utils\embeddings.ts:190-219`
- 向量库写入与索引流水线：`p:\code\AI\unittest\src\services\aiCore.ts:23-37, 45-53`
  - 批量入库前内容清洗与长度截断（≤ 8000），避免 DashScope 限制错误
- 检索与生成（RAG 链）：`p:\code\AI\unittest\src\chains\testGenerationChain.ts:29-71`
  - 检索器：Chroma 相似度检索（`k=5`）
  - 上下文格式化并转义 `{}`，避免 Prompt 变量冲突
  - 变量传递：`className` + `SimpleClassName`
  - 规则化 Prompt：`p:\code\AI\unittest\src\prompts\testPrompt.ts:3-41`
- 产出与执行任务：`p:\code\AI\unittest\src\index.ts:66-90`
  - 提取 Java 代码 → 保存到测试目录 → 生成并发送执行任务

## 端到端流程
- 参数校验与数据拉取：`src/index.ts:39-55`
- 索引流水线：分块 → Embeddings → 写入 Chroma：`src/services/aiCore.ts:23-37, 45-53`
- 构建与执行 RAG 链：检索 → 格式化 → Prompt → LLM：`src/chains/testGenerationChain.ts:29-71`
- 输出结果：打印与保存生成的 Java 测试代码：`src/index.ts:72-90`

## 环境与依赖
- Node.js ≥ 18
- 依赖：`@langchain/core`、`@langchain/openai`、`dotenv`、`@langchain/community`（检索）、`chromadb`
- 模型鉴权：`DASHSCOPE_API_KEY`（或 `OPENAI_API_KEY`）
- 服务地址：
  - 北京：`DASHSCOPE_BASE_URL=https://dashscope.aliyuncs.com/compatible-mode/v1`
  - 海外：`https://dashscope-intl.aliyuncs.com/compatible-mode/v1`
- 模型名：`MODEL_NAME` / `OPENAI_MODEL` / `QWEN_MODEL`（默认 `qwen-plus`）
- Embeddings：`EMBEDDING_MODEL=text-embedding-v4`、`EMBEDDING_DIM`、`EMBEDDING_ENCODING_FORMAT`
- Chroma：
  - 服务层：`CHROMADB_URL`（`aiCore.ts`）
  - 链层：`CHROMA_DB_URL`（`testGenerationChain.ts`）
- 入口参数：`DEFAULT_GIT_REPO_URL`、`DEFAULT_GIT_BRANCH`、`DEFAULT_TARGET_CLASS`、`DEFAULT_DOC_PATH`、`DEFAULT_DOC_SOURCE`

## 关键修复与策略
- 跳过远端拉取（本地仓库已存在）：
  - `p:\code\AI\unittest\src\services\codeFetcher.ts:52-66` 直接使用本地代码，避免 `pull`/网络问题
- INVALID_PROMPT_INPUT：
  - 在 RAG 链中补充 `SimpleClassName` 变量：`src/chains/testGenerationChain.ts:52-68`
  - 上下文中的 `{}` 统一转义：`src/chains/testGenerationChain.ts:16-21`
- Embeddings 输入长度限制：
  - 入库前统一截断至 `<= 8000` 并过滤空内容：`src/services/aiCore.ts:23-37`

## 启动与验证
- 开发运行：`npm run dev`
- 类型检查：`npm run typecheck`
- 构建与启动：`npm run build && npm run start`
- Chroma 本地服务（如需）：安装 `chromadb` 并启动（默认 `http://localhost:8000`）

## 扩展建议
- 检索：支持 MMR、metadata 过滤、提升 `k` 值以改善召回。
- 生成：结构化输出、函数/工具调用、针对不同项目类型调整 Prompt 规则。
- 自动化：生成后自动创建 PR、集成 CI 执行测试与报告。
