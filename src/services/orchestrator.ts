// 模块：编排（单类任务）
// - 职责：对单个 Java 类执行“生成测试 → 写入文件 → 创建任务 → 发送到队列”的完整流程
// - 交互：依赖 aiCore 生成、fileWriter 写入、taskService 持久化、messageQueue 入队
import { generateUnitTest } from "./aiCore";
import { saveGeneratedTestFiles } from "../utils/fileWriter";
import { createTask, logGenerationFailure } from "./taskService";
import { sendTestExecutionTask } from "./messageQueue";
import { TestExecutionTask } from "../types/task";
import { generateUniqueId } from "../utils/utils";

/**
 * 处理单个类的任务：
 * 1) 调用 RAG 链生成测试代码
 * 2) 将源码与测试代码写入统一工程结构
 * 3) 创建任务记录并提交到 Kafka 队列
 * 4) 失败回写生成失败日志
 * @returns 是否成功提交执行任务
 */
export const processClassTask = async (
  className: string,
  codeContent: string,
  localRepoPath: string
): Promise<boolean> => {
  const taskId = generateUniqueId();
  const startTime = Date.now();

  const generatedTestCode = await generateUnitTest(className, taskId);
  const generationTimeMs = Date.now() - startTime;

  if (generatedTestCode) {
    if (!/^[a-zA-Z_][a-zA-Z0-9_]*(\.[a-zA-Z_][a-zA-Z0-9_]*)*$/.test(className)) {
      throw new Error(
        `Invalid Java class name format: "${className}". Expected dot-separated FQCN.`
      );
    }
    const taskDirectory = await saveGeneratedTestFiles(
      className,
      generatedTestCode,
      codeContent,
      taskId,
      localRepoPath
    );
    const task: TestExecutionTask = {
      taskId,
      className,
      taskDirectory,
    };
    await createTask(task, generationTimeMs);
    await sendTestExecutionTask(task);
    return true;
  } else {
    await logGenerationFailure(taskId, className);
    return false;
  }
};
