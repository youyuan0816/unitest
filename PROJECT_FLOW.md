# 项目流程总览（TypeScript + LangChain + Qwen + Chroma）

## 目标与分层
- 目标：基于仓库代码与需求文档构建知识库，并通过 RAG 自动生成 Java 单元测试。
- 分层架构：
  - 数据获取：Git 仓库 + 本地/URL 文档（`src/index.ts`）
  - 索引与存储：分块 → Embeddings → 写入 Chroma（`src/utils/embeddings.ts`、`src/services/aiCore.ts`）
  - 检索与生成：Chroma 检索器 + Prompt + Qwen LLM（`src/chains/testGenerationChain.ts`、`src/services/aiCore.ts`）

## 依赖与环境
- Node.js ≥ 18
- 必需：`@langchain/core`、`@langchain/openai`、`dotenv`
- 检索/向量库：`@langchain/community`、`chromadb`（本地或云端）
- 环境变量（`.env` 或终端）：
  - 模型鉴权：`DASHSCOPE_API_KEY`（或 `OPENAI_API_KEY`）
  - 服务地址（北京）：`DASHSCOPE_BASE_URL=https://dashscope.aliyuncs.com/compatible-mode/v1`
    - 新加坡：`https://dashscope-intl.aliyuncs.com/compatible-mode/v1`
  - LLM 模型名（可选）：`MODEL_NAME` / `OPENAI_MODEL` / `QWEN_MODEL`（默认 `qwen-plus`）
  - Embeddings（可选）：`EMBEDDING_MODEL=text-embedding-v4`、`EMBEDDING_DIM`、`EMBEDDING_ENCODING_FORMAT`
  - Chroma：服务层 `CHROMADB_URL`、链层 `CHROMA_DB_URL`
  - 入口参数：`DEFAULT_GIT_REPO_URL`、`DEFAULT_GIT_BRANCH`、`DEFAULT_TARGET_CLASS`、`DEFAULT_DOC_PATH`、`DEFAULT_DOC_SOURCE`

## 模块职责与代码索引
- `src/index.ts`（入口编排）
  - 读取参数与拉取数据：`p:\code\AI\unittest\src\index.ts:11-25`
    - 使用 `fetchJavaCode` 与 `fetchRequirementDocument` 获取源码与文档
  - 索引与生成：`p:\code\AI\unittest\src\index.ts:29-39`
    - 触发索引流水线（构建知识库），随后执行 RAG 生成测试代码
  - 单类处理下沉：循环处理委托至 `services/orchestrator`  
    - 参考：`p:\code\AI\unittest\src\services\orchestrator.ts:1-46`  
    - 入口汇总与报告：`p:\code\AI\unittest\src\index.ts:50-58, 95-98`

- `src/services/aiCore.ts`（AI 核心）
  - Embeddings → Chroma 入库：`indexCodeAndDocs`（`p:\code\AI\unittest\src\services\aiCore.ts:15-24`）
  - 索引流水线：`runIndexingPipline(javaCode, docContent)`（`p:\code\AI\unittest\src\services\aiCore.ts:29-38`）
  - 生成单元测试：`generateUnitTest(className)`（`p:\code\AI\unittest\src\services\aiCore.ts:40-53`）
  - 初始化 LLM（Qwen OpenAI 兼容）：`initializeLLM()`，并导出 `generationLLM`（`p:\code\AI\unittest\src\services\aiCore.ts:55-80`）
  - 批次索引日志：`logger.info` 标注任务阶段与文件数量（`p:\code\AI\unittest\src\services\aiCore.ts:32-40, 72-80`）

- `src/utils/embeddings.ts`（分块与 Embeddings）
  - Java 分块：`splitJavaCode(...)`（`p:\code\AI\unittest\src\utils\embeddings.ts:11-28`）
  - 文档分块：`splitDocument(...)`（`p:\code\AI\unittest\src\utils\embeddings.ts:36-53`）
  - 初始化 Embeddings：`initializeEmbeddingsModel()`（`p:\code\AI\unittest\src\utils\embeddings.ts:55-84`）
  - 导出实例：`embeddingsModel`（`p:\code\AI\unittest\src\utils\embeddings.ts:87`）

- `src/chains/testGenerationChain.ts`（检索与生成）
  - 文档格式化：`customFormatDocumentsAsString(...)`（`p:\code\AI\unittest\src\chains\testGenerationChain.ts:12-15`）
  - 检索器：`initializeRetriever()`（`p:\code\AI\unittest\src\chains\testGenerationChain.ts:17-27`）
  - RAG 链：`createTestGenerationChain()`（`p:\code\AI\unittest\src\chains\testGenerationChain.ts:29-52`）
  - 变量补充与上下文转义：`SimpleClassName` 注入与 `{}` 转义（`p:\code\AI\unittest\src\chains\testGenerationChain.ts:16-21, 52-68`）

## 端到端流程
- 参数校验与数据拉取
  - 校验 `DEFAULT_*` 参数，拉取指定类源码与需求文档（`src/index.ts:11-25`）
- 索引流水线（知识库）
  - 分块源码与文档（`splitJavaCode`、`splitDocument`）
  - Embeddings → Chroma 入库（`indexCodeAndDocs`）（`src/services/aiCore.ts:15-24、29-38`）
- 构建与执行 RAG 链
  - 检索上下文 → 格式化 → Prompt → LLM（`createTestGenerationChain`）
  - 生成测试代码（`generateUnitTest`）（`src/services/aiCore.ts:40-53`）
- 输出结果
  - 打印生成的 Java 测试代码（`src/index.ts:35-39`）

## 简化流程图
```mermaid
flowchart TD
  A[入口参数与环境变量<br/>DEFAULT_* / API Keys / BaseURL] --> B[获取本地仓库与文档<br/>findJavaFiles / fetchRequirementDocument]
  B --> C[分块处理<br/>splitJavaClassByAst / fallbackTextSplit / splitDocument]
  C --> D[生成向量<br/>OpenAIEmbeddings (text-embedding-v4)]
  D --> E[写入向量库<br/>Chroma / indexCodeAndDocs]
  E --> F[检索上下文<br/>retriever.asRetriever(k=5)]
  F --> G[格式化上下文 + Prompt<br/>customFormatDocumentsAsString / TEST_PROMPT]
  G --> H[Qwen LLM 生成测试<br/>ChatOpenAI (DashScope兼容)]
  H --> I[输出结果<br/>打印生成的 Java 测试代码]
```

## 新增功能
- 本地仓库优先使用
  - 检测到本地仓库后跳过远端更新（checkout/pull），直接使用本地代码  
  - 代码位置：`p:\code\AI\unittest\src\services\codeFetcher.ts:52-66`
- 向量写入安全清洗
  - 入库前对每个块内容进行截断（≤ 8000）与空内容过滤，避免 DashScope Embeddings 400 错误  
  - 代码位置：`p:\code\AI\unittest\src\services\aiCore.ts:23-37`
- RAG 链变量完善与上下文转义
  - 自动注入 `SimpleClassName`，避免 Prompt 变量缺失导致 `INVALID_PROMPT_INPUT`  
  - 对检索上下文中的 `{}` 进行转义，避免与 Prompt 模板占位符冲突  
  - 代码位置：`p:\code\AI\unittest\src\chains\testGenerationChain.ts:16-21, 52-68`
- 索引流水线输入签名调整
  - `runIndexingPipeline` 接收已分块的 `Document[]` 与需求文档字符串，统一清洗后写入  
  - 代码位置：`p:\code\AI\unittest\src\services\aiCore.ts:45-53`
- 解决方案文档
  - 新增 `docs/SOLUTION.md`，概述整体方案、关键模块与修复策略，便于对外/团队协作
- 处理编排重构
  - 新增 `services/orchestrator` 承担“单类生成→保存→入队”整合职责  
  - 入口仅负责循环与统计，并输出批次报告（`generateSubmissionReport`）

## 启动与验证
- 开发运行：`npm run dev`
- 类型检查：`npm run typecheck`
- 构建与启动：`npm run build && npm run start`
- Embeddings 调用与输出已集成，便于验证连通性与数据维度。

## 常见问题与排查
- 401 认证错误：校验 `DASHSCOPE_API_KEY` 与区域；海外使用 `dashscope-intl`。
- 404 模型不存在：使用稳定模型名（如 `qwen-plus` 或文档列出的版本）。
- Chroma 连接失败：安装并启动 `chromadb`（默认 `http://localhost:8000`）；区分 `CHROMADB_URL` 与 `CHROMA_DB_URL` 的使用位置。

## 扩展方向
- 检索策略增强：支持过滤、MMR 等。
- 生成增强：工具调用、函数调用、结构化输出。
- 自动化：生成测试文件、创建 PR、集成 CI 流水线。
