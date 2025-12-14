// 模块：AI 核心服务
// - 职责：知识库索引（分块->嵌入->写入 Chroma）、RAG 链驱动生成、LLM 初始化与复用
// - 交互：依赖 utils/embeddings、chains/testGenerationChain；对外暴露索引与生成入口
import "dotenv/config";
import { ChatOpenAI } from "@langchain/openai";
import { Chroma } from "@langchain/community/vectorstores/chroma";
import { Document } from "@langchain/core/documents"
import { embeddingsModel, splitJavaCode, splitDocument } from "../utils/embeddings"
import { createTestGenerationChain } from "../chains/testGenerationChain"
import { chunk } from "lodash-es"
import logger from "../utils/logger";


// 集合名称，用于区分不同的知识库或项目
const COLLECTION_NAME = "ai_test_generator_knowledge_base";

/**
 * 将 Document 数组存储到 ChromaDB 向量数据库。
 * @param allDocuments Java 代码和需求文档的所有 Document 块
 */
export const indexCodeAndDocs = async (allDocuments: Document[], taskId: string) => {
  if (allDocuments.length === 0) return;

  const BATCH_SIZE = 10;
  const batches = chunk(allDocuments, BATCH_SIZE);

  console.log(`共 ${allDocuments.length} 个文档，将分 ${batches.length} 批进行 embedding...`);
  // HTTP 模式
  const vectorStore = new Chroma(embeddingsModel, {
    collectionName: process.env.COLLECTION_NAME || COLLECTION_NAME,
    url: process.env.CHROMADB_URL || "http://localhost:8000",
  })
  
  console.log(`开始将 ${allDocuments.length} 个块存储到 ChromaDB...`);
  for (let i = 0; i < batches.length; i++) {
    const batch = batches[i];
    console.log(`正在处理第 ${i + 1} 批，共 ${batch.length} 个文档...`);
    const MAX_LEN = 8000;
    const cleanedBatch = batch
      .map((doc) => {
        const content = (doc.pageContent ?? "").slice(0, MAX_LEN);
        return new Document({
          pageContent: content,
          metadata: doc.metadata ?? {},
        })
      })
      .filter((doc) => doc.pageContent.trim().length >= 1);
    if (cleanedBatch.length > 0) {
      await vectorStore.addDocuments(cleanedBatch);
    } else {
      console.log(`第 ${i + 1} 批为空内容，已跳过。`);
    }
  }
  logger.info({
    taskId,
    phase: 'indexing',
    action: 'index_code_and_docs',
    fileCount: allDocuments.length,
  })
  console.log("知识库构建完成，所有块已成功存储。")
}

/**
 * 调用整个知识库构建流程：
 * 1. 分块：将源码与需求文本拆分为更小的语义单元
 * 2. 嵌入：将每个块转换为向量表示
 * 3. 存储：统一写入向量数据库，供后续检索
 */
export const runIndexingPipeline = async (
  allCodeDocuments: Document<Record<string, any>>[],
  docContent: string,
  taskId: string
) => {
  const docChunks = await splitDocument(docContent || "", "UserRequirements.md");
  const allDocuments = [...allCodeDocuments, ...docChunks].filter(
    (d) => (d.pageContent ?? "").trim().length >= 1
  );
  logger.info({
    taskId,
    phase: 'indexing',
    action: 'index_code_and_docs',
    fileCount: allDocuments.length,
  })
  await indexCodeAndDocs(allDocuments, taskId);
}

/**
 * 调用整个单元测试生成流程：
 * 1. 检索：根据类名从向量数据库中获取相关上下文
 * 2. 生成：使用上下文和类名，调用 LLM 生成单元测试代码
 */
export const generateUnitTest = async (className: string, taskId: string): Promise<string> => {
  const ragChain = createTestGenerationChain();
  logger.info({
    taskId,
    phase: 'generation',
    action: 'generate_unit_test',
    className,
  })
  console.log(`正在为类 ${className} 生成单元测试...`);

  const result = await ragChain.invoke({
    className: className,
    // 这里可以传递更多的输入，例如具体的 methodInput: "loginMethod"
  });

  console.log("✅ 单元测试生成完成。");
  // result.content 将包含生成的 Java 代码
  return result.content as string;

}

export const initializeLLM = (): ChatOpenAI => {
  const apiKey = process.env.DASHSCOPE_API_KEY || process.env.OPENAI_API_KEY;
  if (!apiKey) {
    throw new Error("缺少 DASHSCOPE_API_KEY 或 OPENAI_API_KEY");
  }
  // 优先使用 DashScope（北京），海外可配置 intl 地址
  const baseURL =
    process.env.DASHSCOPE_BASE_URL ||
    process.env.OPENAI_BASE_URL ||
    "https://dashscope.aliyuncs.com/compatible-mode/v1";
  const model =
    process.env.MODEL_NAME ||
    process.env.OPENAI_MODEL ||
    process.env.QWEN_MODEL ||
    "qwen-plus";

  const llm = new ChatOpenAI({
    apiKey,
    configuration: { baseURL },
    model,
    temperature: 0.1,
  });
  console.log(`✅ LLM (${model}) 初始化成功.`);
  return llm;
};

export const generationLLM = initializeLLM();
