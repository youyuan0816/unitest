// 文件: src/executor/executorService.ts
/**
 * 执行器服务（Consumer）
 * - 职责：从 Kafka 队列消费测试执行任务，在 Docker/Maven 沙盒中运行对应的 JUnit 测试，并将结果回写到任务系统
 * - 核心流程：
 *   1) 连接并订阅 Topic（test-execution-queue）
 *   2) 消费消息，解析为 TestExecutionTask（包含 taskId、className、taskDirectory）
 *   3) 标记任务为 RUNNING
 *   4) 调用 runTestInSandbox 在容器中执行测试
 *   5) 根据执行结果更新任务状态为 COMPLETED 或 FAILED，并存储结构化报告
 *   6) 捕获并处理系统异常（Docker/网络等），将任务标记为 FAILED_EXECUTION
 */

import { Kafka, Consumer } from 'kafkajs';
import { TestExecutionTask } from '../types/task'; // 导入任务类型
// 在 Docker/Maven 沙盒中执行测试，返回结构化结果（TestExecutionResult）
import { runTestInSandbox } from './sandboxRunner'; 
// 更新任务状态与报告入库（Prisma 驱动）
import { updateTaskStatus } from '../services/taskService'; 

const KAFKA_BROKERS = process.env.KAFKA_BROKERS?.split(',') || ['localhost:9092']; // Kafka 集群地址
const TOPIC_NAME = 'test-execution-queue'; // 测试执行任务队列
const CLIENT_ID = 'ai-test-executor-consumer'; // 客户端标识
const GROUP_ID = 'test-executors'; // 消费者组ID，用于扩展与负载均衡

const kafka = new Kafka({
    clientId: CLIENT_ID,
    brokers: KAFKA_BROKERS,
});

/**
 * 启动执行器服务：连接 Kafka，订阅队列并开始消费
 */
export async function startExecutorService() {
    const consumer: Consumer = kafka.consumer({ groupId: GROUP_ID });

    await consumer.connect();
    await consumer.subscribe({ topic: TOPIC_NAME, fromBeginning: true });

    console.log(`✅ Executor Service 已连接，正在监听 Topic: ${TOPIC_NAME}`);

    await consumer.run({
        eachMessage: async ({ topic, partition, message }) => {
            if (!message.value) return;

            // 解析消息负载为任务对象
            const task: TestExecutionTask = JSON.parse(message.value.toString());
            const { taskId, className, taskDirectory } = task;

            console.log(`\n--- 🔔 [${taskId}] 收到新任务：${className} ---`);
            
            // 1) 更新状态为 RUNNING，表示执行器开始处理该任务
            await updateTaskStatus(taskId, 'RUNNING');
            
            try {
                // 2) 在沙盒中执行测试（Docker 容器内运行 Maven 测试，返回结构化结果）
                const result = await runTestInSandbox(taskDirectory, className);

                // 3) 根据沙盒结果更新状态和报告：
                // - COMPLETED：测试通过（或有用例且失败数为 0）
                // - FAILED：编译/运行成功但断言失败或没有通过的测试
                if (result.isSuccess) {
                    await updateTaskStatus(taskId, 'COMPLETED', result);
                    console.log(`🎉 [${taskId}] 测试执行成功。`);
                } else {
                    await updateTaskStatus(taskId, 'FAILED', result);
                    console.warn(`❌ [${taskId}] 测试执行失败。`);
                }
            } catch (error) {
                // 4) 处理系统错误（如 Docker 失败、网络错误）
                //   构造一个失败的执行结果对象并标记为 FAILED_EXECUTION
                const message = (error as Error)?.message || 'Unknown error';
                await updateTaskStatus(taskId, 'FAILED_EXECUTION', {
                    isSuccess: false,
                    report: {
                        totalTests: 0,
                        passed: 0,
                        failed: 1,
                        errorMessage: message,
                    }
                });
                console.error(`[${taskId}] 执行器发生异常:`, error);
            }
        },
    });
}
