// 模块：分块与向量模型
// - 职责：提供 Java AST 分块、文本分块的实现，以及 Embeddings 模型初始化与实例导出
// - 使用：上游服务（aiCore/pipeline/chains）调用分块与向量以构建知识库或检索上下文
import { OpenAIEmbeddings } from "@langchain/openai";
import { Document } from "@langchain/core/documents";
import { RecursiveCharacterTextSplitter } from "@langchain/textsplitters";
import { parse } from "java-parser"
import logger from "./logger";

/**
 * 从cst 节点中提取修饰符列表
 */
function extractModifiers(node: any): string[] {
  const modifiers: string[] = [];
  const collect = (n: any) => {
    if (!n || typeof n !== 'object') return;
    if (n.name === 'Modifier' && n.image) {
      modifiers.push(n.image);
    }
    if (Array.isArray(n.children)) {
      n.children.forEach(collect);
    }
  };
  collect(node);
  return modifiers;
}

/**
 * 从 CST 节点中提取方法名
 */
function extractMethodName(methodNode: any): string {
  const simpleName = methodNode.children?.find((c: any) => c.name === 'SimpleName');
  return simpleName?.image || 'unknownMethod';
}

/**
 * 从原始代码中提取方法签名行（第一行，直到 '{' 前）
 */
function extractSignature(code: string, start: number, end: number): string {
  const snippet = code.substring(start, end)
  const firstBrace = snippet.indexOf('{')
  if (firstBrace === -1) return snippet.trim();
  const lines = snippet.substring(0, firstBrace).split("\n").filter(l => l.trim() !== "")
  return lines.length > 0 ? lines[lines.length - 1].trim() : snippet.substring(0, firstBrace).trim();
}

export const splitJavaClassByAst = (className: string, code: string, taskId: string): Document[] => {
  const cst = parse(code)
  const chunks: Document[] = []

  // 递归遍历 cst 只处理顶层类型声明中的方法
  const visitTopLevelType = (node: any) => {
    if (!node || node.name !== "TypeDeclaration") return

    const isTopLevel = node.parent?.name === "CompilationUnit"
    if (!isTopLevel) return
    
    const visitChildren = (children: any[]) => {
      for (const child of children) {
        if (child.name === "MethodDeclaration") {
          const start = child.location.startOffset;
          const end = child.location.endOffset;
          const methodCode = code.substring(start, end)

          const methodName = extractMethodName(child)
          const signature = extractSignature(code, start, end)
          const modifiers = extractModifiers(child)
          const isStatic = modifiers.includes("static")

          chunks.push(
            new Document({
              pageContent: methodCode,
              metadata: {
                source: className,
                type:"method",
                methodName,
                signature,
                isStatic,
                modifiers
              }
            })
          )
        } else if (child.name !== "TypeDeclaration") {
          visitTopLevelType(child.children)
        }
      }
    }
    if (Array.isArray(node.children)) {
      visitChildren(node.children)
    }
  }

  if (Array.isArray(cst.children)) {
    cst.children.forEach(visitTopLevelType)
  }

  if (chunks.length === 0) {
    chunks.push(
      new Document({
        pageContent: code,
        metadata: {
          source: className,
          type: "code"
        }
      })
    )
  }
  logger.info({
    taskId,
    phase: 'code_split',
    action: 'split_java_class_by_ast',
    fileCount: chunks.length,
  })
  return chunks;
}

// 回退方案
export const fallbackTextSplit = async (className: string, code: string, taskId: string): Promise<Document[]> => {
  const splitter = RecursiveCharacterTextSplitter.fromLanguage("java", {
    chunkSize: 2000,
    chunkOverlap: 200,
  })
  const doc = new Document({
    pageContent: code,
    metadata: {
      source: className,
      type: "code"
    }
  })
  logger.info({
    taskId,
    phase: 'code_split',
    action: 'fallback_text_split',
    fileCount: 1,
  })
  return await splitter.splitDocuments([doc])
}

/**
 * 使用递归字符分块器对 Java 代码进行分块
 * - 选择较大的 `chunkSize` 保持代码块上下文完整
 * - 适度的 `chunkOverlap` 可保留跨块依赖
 * @param codeContent 完整的 Java 代码字符串
 * @param fileName 文件名（存入 metadata.source）
 * @returns 分块后的 Document 数组
 */
export const splitJavaCode = async(codeContent: string, fileName: string): Promise<Document[]> => {
  const splitter = new RecursiveCharacterTextSplitter({
    chunkSize: 2000,
    chunkOverlap: 200,
  })

  const doc = new Document({
    pageContent: codeContent,
    metadata: {
      source: fileName,
      type: "code"
    }
  })
  const codeDocs = await splitter.splitDocuments([doc])
  console.log(`代码文件 ${fileName} 分割成 ${codeDocs.length} 个块.`);
  return codeDocs;

}

/**
 * 对普通文本（如需求文档）进行分块
 * - 较小的 `chunkSize` 适合自然语言段落
 * - `chunkOverlap` 提升跨段引用的可用性
 * @param documentContent 需求文档的文本内容
 * @param fileName 文件名（存入 metadata.source）
 * @returns 分块后的 Document 数组
 */
export const splitDocument = async (
    documentContent: string, 
    fileName: string
): Promise<Document[]> => {
    
    // 递归字符分块器，按句号、换行符等尝试分割，比简单分割更智能。
    const splitter = new RecursiveCharacterTextSplitter({
        chunkSize: 1000,
        chunkOverlap: 150,
    });

    const doc = new Document({ pageContent: documentContent, metadata: { source: fileName, type: "document" } });
    
    const docChunks = await splitter.splitDocuments([doc]);

    console.log(`需求文档 ${fileName} 分割成 ${docChunks.length} 个块.`);
    return docChunks;
};

/**
 * 初始化并返回 Embeddings 模型
 * - 支持 DashScope OpenAI 兼容接口
 * - 环境变量：
 *   - DASHSCOPE_API_KEY / OPENAI_API_KEY：鉴权
 *   - DASHSCOPE_BASE_URL / OPENAI_BASE_URL：服务地址
 *   - EMBEDDING_MODEL / EMBEDDING_DIM / EMBEDDING_ENCODING_FORMAT：模型与输出控制
 */
export const initializeEmbeddingsModel = (): OpenAIEmbeddings => {
  const apiKey = process.env.DASHSCOPE_API_KEY || process.env.OPENAI_API_KEY;
  if (!apiKey) {
    throw new Error("缺少 DASHSCOPE_API_KEY 或 OPENAI_API_KEY");
  }

  const baseURL =
    process.env.DASHSCOPE_BASE_URL ||
    process.env.OPENAI_BASE_URL ||
    "https://dashscope.aliyuncs.com/compatible-mode/v1";

  const model = process.env.EMBEDDING_MODEL || "text-embedding-v4";
  const dimensions =
    process.env.EMBEDDING_DIM && !Number.isNaN(Number(process.env.EMBEDDING_DIM))
      ? Number(process.env.EMBEDDING_DIM)
      : undefined;
  const encodingFormat =
    (process.env.EMBEDDING_ENCODING_FORMAT as "float" | "base64" | undefined) ||
    undefined;

  const embeddings = new OpenAIEmbeddings({
    apiKey,
    configuration: { baseURL },
    model,
    ...(dimensions ? { dimensions } : {}),
    ...(encodingFormat ? { encodingFormat } : {}),
  });

  return embeddings
}

// 导出的模型实例
export const embeddingsModel = initializeEmbeddingsModel();
