// 模块：索引前处理流水线
// - 职责：将 Java 源码按类遍历并分块，优先使用 AST 提取方法代码，失败时回退到递归文本分块
// - 输出：用于向量化与入库的 Document[]
import { Document } from "@langchain/core/documents";
import { fallbackTextSplit, splitJavaClassByAst } from "../utils/embeddings";

export interface JavaClassContent {
  className: string;
  codeContent: string;
}

export const processAllJavaClassesForIndexing = async (
  javaClasses: JavaClassContent[],
  taskId: string
): Promise<Document[]> => {
  const allDocuments: Document[] = [];
  for (const { className, codeContent } of javaClasses) {
    try {
      const methodDocs = splitJavaClassByAst(className, codeContent, taskId);
      allDocuments.push(...methodDocs);
    } catch {
      const fallbackDocs = await fallbackTextSplit(className, codeContent, taskId);
      allDocuments.push(...fallbackDocs);
    }
  }
  return allDocuments;
};
