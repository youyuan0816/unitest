import { PrismaClient, TaskStatus, Task } from '@prisma/client';
import { TestExecutionTask } from '../types/task';
import { TestExecutionResult } from '../types/testExecution'; // 引入执行结果类型


// 初始化 Prisma 客户端
const prisma = new PrismaClient();

// ----------------------------------------------------
// I. 生产者端操作 (创建任务)
// ----------------------------------------------------

/**
 * 在任务生成成功后，将任务的初始状态记录到数据库。
 */
export async function createTask(
    task: TestExecutionTask, 
    generationTimeMs: number
): Promise<Task> {
    
    // 任务在生成和保存文件后，立即进入 QUEUED 状态，等待执行器消费
    return prisma.task.create({
        data: {
            taskId: task.taskId,
            className: task.className,
            status: TaskStatus.QUEUED,
            taskDirectory: task.taskDirectory,
            generationTimeMs: generationTimeMs,
        }
    });
}

/**
 * 记录 AI 生成失败的任务。
 */
export async function logGenerationFailure(taskId: string, className: string): Promise<Task> {
    return prisma.task.create({
        data: {
            taskId: taskId,
            className: className,
            status: TaskStatus.FAILED_GENERATION,
        }
    });
}


// ----------------------------------------------------
// II. 执行器端操作 (更新状态)
// ----------------------------------------------------

/**
 * 更新任务的状态和执行结果。
 */
export async function updateTaskStatus(
    taskId: string, 
    newStatus: TaskStatus, 
    executionResult?: TestExecutionResult
): Promise<Task> {
    
    // 构建更新数据对象
    const updateData: any = { 
        status: newStatus 
    };

    if (executionResult) {
        // 如果提供了执行结果，则解析并存储报告数据
        updateData.totalTests = executionResult.report.totalTests;
        updateData.passed = executionResult.report.passed;
        updateData.failed = executionResult.report.failed;
        // 将完整的报告对象存入 JSONB 字段
        updateData.executionReport = executionResult.report; 
    }

    return prisma.task.update({
        where: { taskId: taskId },
        data: updateData,
    });
}
// 根据任务id 获取详细报告
export async function getTaskReport(taskId:string) {
    return prisma.task.findUnique({
        where: { taskId: taskId },
    })
}