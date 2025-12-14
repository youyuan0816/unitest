// 入口编排：读取环境变量，获取仓库与需求文档，构建向量索引；
// 随后对每个目标类执行“生成测试→保存→入队执行”，最后输出批次报告并断开队列连接。
import "dotenv/config";
import { fetchAndCloneRepo } from "./services/codeFetcher"
import { fetchRequirementDocument } from "./services/docHandler"
import { runIndexingPipeline } from './services/aiCore';
import { findJavaFiles } from "./services/coderFetcher"
import { disconnectProducer} from "./services/messageQueue"
import { randomUUID } from "crypto"
import logger from "./utils/logger"
import { processAllJavaClassesForIndexing } from "./services/pipeline"
import { generateSubmissionReport } from "./services/reportingService";
import { processClassTask } from "./services/orchestrator";

const taskId = randomUUID()

logger.info({ taskId, phase: 'start', message: 'Test generation task started' });


/**
 * 启动端到端流程：
 * 1) 读取入口参数与校验
 * 2) 拉取/定位本地仓库、扫描 Java 类
 * 3) 读取需求文档并与代码一起构建向量索引
 * 4) 逐类执行生成与入队，统计成功/失败
 * 5) 输出提交总结并断开生产者连接
 */
async function main() {
    const finalRepoUrl = process.env.DEFAULT_GIT_REPO_URL;
    const finalBranch = process.env.DEFAULT_GIT_BRANCH;
    const finalTargetClass = process.env.DEFAULT_TARGET_CLASS;
    const finalDocPath = process.env.DEFAULT_DOC_PATH;
    const finalDocSource =  process.env.DEFAULT_DOC_SOURCE;
  try {

    // 基本参数校验，缺失直接中止
    if (!finalRepoUrl || !finalTargetClass || !finalDocPath || !finalDocSource || !finalBranch) {
        throw new Error("Git 仓库 URL 或目标类名缺失，无法启动任务。");
    }

    // 拉取仓库（或复用本地）并扫描所有 Java 类
    const localRepoPath = await fetchAndCloneRepo(finalRepoUrl, finalBranch, taskId);
    // 遍历本地代码，获取所有类的内容
    const allJavaClasses = await findJavaFiles(localRepoPath, taskId)
    // 需求文档
    const docContent = await fetchRequirementDocument(finalDocSource as 'local' | 'url', finalDocPath, taskId);
   
    console.log(allJavaClasses)
    if (allJavaClasses.length === 0) {
        throw new Error("未找到任何 Java 类文件，请检查仓库路径是否正确。");
    }

    console.log(`成功找到 ${allJavaClasses.length} 个 Java 类。`);

    // 代码分块（AST/回退）与需求文档分块，统一写入向量数据库
    const allCodeDocuments = await processAllJavaClassesForIndexing(allJavaClasses, taskId);

    await runIndexingPipeline(allCodeDocuments, docContent, taskId);

    // 初始化批次统计
    let totalClasses = allJavaClasses.length;
    let successfulSubmissions = 0;
    let failedGenerations = 0;

    // 逐类处理：生成测试、保存、创建任务并提交到执行队列
    for (const { className, codeContent } of allJavaClasses) {
      const ok = await processClassTask(className, codeContent, localRepoPath);
      if (ok) {
        successfulSubmissions++;
      } else {
        failedGenerations++;
      }
    }
    console.log("\n*** 所有批处理任务已提交完成。 ***");

    // 输出本次批次的提交总结
    generateSubmissionReport({ totalClasses, successfulSubmissions, failedGenerations })

  } catch (e) {
    console.log(e)
  } finally {
    // 确保在程序退出时断开 Kafka 连接
    await disconnectProducer()
  }
}

main().catch((err) => {
  console.error(err);
  process.exit(1);
});
