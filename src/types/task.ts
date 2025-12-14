// 模块：类型定义（任务）
// - 职责：定义向执行器发送的任务数据结构，涵盖任务 ID、目标类与工作目录
export interface TestExecutionTask {
    taskId: string;            // 唯一的任务ID
    className: string;         // 目标类名 (e.g., com.example.UserService)
    taskDirectory: string;     // 本地沙盒路径 (Executor Service 将从这里读取文件)
}
