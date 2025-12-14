// 模块：文档获取
// - 职责：从本地或 URL 拉取需求文档文本，进行基础清理并返回
// - 扩展：可集成 Markdown 解析库进行结构化提取
import axios from 'axios';
import * as fs from 'fs/promises';
import logger from '../utils/logger';
// 如果您需要解析 Markdown，可以考虑使用 marked 或类似库进行标准化清理
// import { marked } from 'marked'; 

/**
 * 从指定来源获取需求文档内容。
 * 这里的实现主要支持从本地文件或远程 URL 获取纯文本/Markdown 文件。
 * @param docSource 文档来源类型 ('local' 或 'url')
 * @param docPath 文档路径或 URL
 * @returns 文档的纯文本内容 (字符串)
 */
export const fetchRequirementDocument = async (
    docSource: 'local' | 'url',
    docPath: string,
    taskId: string
): Promise<string> => {
    
    let content: string;

    try {
        if (docSource === 'url') {
            console.log(`正在从 URL 获取文档: ${docPath}`);
            const response = await axios.get(docPath);
            content = response.data;

        } else if (docSource === 'local') {
            console.log(`正在从本地文件系统读取文档: ${docPath}`);
            content = await fs.readFile(docPath, 'utf-8');

        } else {
            throw new Error(`不支持的文档来源类型: ${docSource}`);
        }

        // 简单清理和标准化 (如果是 Markdown，这一步很重要)
        // const cleanContent = marked.parse(content); // 如果是 MD，可以使用 marked 转换为纯文本/HTML 再提取
        
        // 返回原始内容，让 LangChain 的 Text Splitter 处理分块
        logger.info({
          taskId,
          phase: 'doc_fetch',
          action: 'fetch_requirement_document',
          fileCount: 1,
        })
        return content.trim(); 

    } catch (error) {
        console.error(`获取或处理文档失败: ${docPath}`, error);
        throw new Error(`无法处理需求文档。`);
    }
};
