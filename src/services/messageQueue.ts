// 模块：消息队列（Producer）
// - 职责：负责向 Kafka Topic 发送测试执行任务，并在进程结束时断开连接
// - 约束：单例生产者，避免重复连接与资源浪费
import { Kafka, Producer, Partitioners } from "kafkajs"
import { TestExecutionTask } from "../types/task"

// --- 配置常量 ---
const KAFKA_BROKERS = process.env.KAFKA_BROKERS?.split(',') || ['localhost:9092'];
const TOPIC_NAME = "test-execution-queue"
const  CLIENT_ID = "ai-test-generator-producer"

// 初始化kafka客户端和生产者实例
const kafka = new Kafka({
    clientId: CLIENT_ID,
    brokers: KAFKA_BROKERS,
})

// 使用单例模式确保只创建一个生成者实例
let producerInstance: Producer | null = null;

/**
 * 获取或创建Kafka 生产者，并连接到Broker
 */
const getProducer = async (): Promise<Producer> => {
    if (producerInstance) {
        return producerInstance
    }
    // 默认使用kafkajs 内置的分区策略，以确保消息分发
    producerInstance = kafka.producer({
        createPartitioner: Partitioners.LegacyPartitioner
    })
    try {
        await producerInstance.connect()
        console.log(`Kafka 生产者已连接到 Broker: ${KAFKA_BROKERS.join(', ')}`);
        return producerInstance
    } catch (error) {
        console.error("Failed to connect Kafka producer:", error)
        throw error
    }
}

/**
 * 异步发送单元测试执行任务到kafka 队列
 * @param task 待执行的测试任务
 */
export const sendTestExecutionTask = async (task: TestExecutionTask): Promise<void> => {
    const producer = await getProducer()

    const messageValue = JSON.stringify(task)

    try {
        await producer.send({
            topic: TOPIC_NAME,
            messages: [
                {
                    key: task.taskId,
                    value: messageValue
                }
            ]
        })
       console.log(`任务 [${task.className}] (ID: ${task.taskId}) 已成功发送到 Kafka Topic: ${TOPIC_NAME}`);
    } catch(error) {
        console.error(`发送任务 [${task.className}] (ID: ${task.taskId}) 到 Kafka Topic: ${TOPIC_NAME} 失败:`, error)
        throw error
    }
}

/**
 * 确保在程序退出时断开 Kafka 连接
 */
export const disconnectProducer = async (): Promise<void> => {
    if (producerInstance) {
        await producerInstance.disconnect()
        console.log("Kafka 生产者已断开连接")
        producerInstance = null
    }
}
