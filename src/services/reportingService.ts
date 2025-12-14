// 模块：运行总结输出
// - 职责：根据批次统计信息将提交结果打印到控制台，提示后续异步执行与查询方式
// - 位置：入口在所有类处理完成后调用

interface SubmissionSummary {
    totalClasses: number;
    successfulSubmissions: number;
    failedGenerations: number;
}

/**
 * 打印本次运行批次的任务提交总结。
 */
export function generateSubmissionReport(summary: SubmissionSummary): void {
    const { totalClasses, successfulSubmissions, failedGenerations } = summary;
    const pendingExecution = successfulSubmissions;
    
    console.log("\n====================================================");
    console.log("             📋 AI 测试任务提交总结                 ");
    console.log("====================================================");
    console.log(`总目标类数量:            ${totalClasses}`);
    console.log(`AI 生成失败类数量:       ${failedGenerations}`);
    console.log(`----------------------------------------------------`);
    console.log(`成功提交到 Kafka 队列:   ${successfulSubmissions} 个任务`);
    console.log(`----------------------------------------------------`);
    
    if (successfulSubmissions > 0) {
        console.log(`🎉 任务已提交。请关注 Executor Service 的异步执行结果。`);
        // 提示用户如何查询结果 (假设您有 API 或管理界面)
        // console.log(`👉 报告查询链接 (PostgreSQL): [您的报告系统 URL]`); 
    } else {
        console.warn(`⚠️ 本批次没有成功提交的任务，请检查日志。`);
    }
    console.log("====================================================");
}
