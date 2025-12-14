// 模块：日志
// - 职责：提供统一的 pino 日志实例，支持开发环境 pretty 输出与等级配置
import pino from "pino"


const logger = pino({
    level: process.env.LOG_LEVEL || "info",
    transport: process.env.NODE_ENV === "development"
        ? {target: "pino-pretty"} : undefined,
    formatters: {
        level: (label) => ({level: label})
    }
})

export default logger;
