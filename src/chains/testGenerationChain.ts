// 模块：RAG 链（检索 + 生成）
// - 职责：从向量库检索上下文，格式化并注入 Prompt，调用 LLM 生成测试代码
// - 细节：转义上下文中的大括号以避免与 Prompt 模板占位符冲突
import { Chroma } from "@langchain/community/vectorstores/chroma";
import { embeddingsModel } from "../utils/embeddings";
import { generationLLM } from "../services/aiCore";
import { RunnablePassthrough, RunnableSequence } from "@langchain/core/runnables";
import type { Document } from "@langchain/core/documents";
import { TEST_GENERATION_PROMPT } from "../prompts/testPrompt";

const COLLECTION_NAME = "ai_test_generator_knowledge_base";


/**
 * 将检索到的 Document[] 格式化为字符串上下文
 * - 保留分隔符，方便 Prompt 中区分不同块
 * - 只使用 `pageContent`，避免过长的元数据噪声
 */
const customFormatDocumentsAsString = (documents: Document[]): string => {
  const texts = documents.map(doc => doc.pageContent.trim());
  const combined = texts.join('\n\n---\n\n');

  return combined.replace(/{/g, '{{').replace(/}/g, '}}');
};


/**
 * 初始化 Chroma 检索器
 * - 连接集合并创建检索接口
 * - 默认相似度搜索，返回前 k 个块
 */
export const initializeRetriever = (): ReturnType<Chroma["asRetriever"]> => {
  const vectorStore = new Chroma(embeddingsModel, {
    collectionName: process.env.COLLECTION_NAME || COLLECTION_NAME,
    url: process.env.CHROMA_DB_URL || "http://localhost:8000",
  });
  const retriever = vectorStore.asRetriever({
    k: 5,
    searchType: "similarity",
  });
  return retriever;
};

/**
 * 构建用于生成单元测试的 RAG 链
 * - 步骤：
 *   1) 使用类名进行检索，得到上下文字符串
 *   2) 将上下文与类名注入 Prompt
 *   3) 调用 LLM 生成测试代码
 */
export const createTestGenerationChain = () => {
    
    // 1. 定义 RAG 核心链
    const ragChain = RunnableSequence.from([
        {
            // A. 检索步骤：
            // 将 'className' (用户输入) 传递给检索器
            context: RunnableSequence.from([
                (input) => input.className, // 提取 className 作为检索查询
                retriever, // 执行相似度搜索，返回 Document[]
                customFormatDocumentsAsString, // 将 Document[] 格式化成一个字符串 {context}
            ]),
            // B. 用户输入：
            // 确保 'className' 变量也传递到下一步的 Prompt 中
            className: new RunnablePassthrough(),
            // 额外提供 SimpleClassName，满足 Prompt 模板中的变量占位
            SimpleClassName: (input: { className: string }) => {
                const cls = input?.className ?? "";
                const name = cls.split(".").pop() || cls;
                return name;
            },
        },
        // C. 生成步骤：
        // 传入构造好的 Prompt 和 LLM 进行生成
        TEST_GENERATION_PROMPT,
        generationLLM, // 运行 LLM
    ]);

    return ragChain;
};
export const retriever = initializeRetriever();
