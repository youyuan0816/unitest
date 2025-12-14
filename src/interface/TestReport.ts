interface TestReport {
    // --- 任务元数据 ---
    taskId: string;                      // 任务的唯一标识 (来自 requestPayload)
    targetClass: string;                 // 目标 Java 类名
    gitRepoUrl: string;                  // 代码仓库 URL
    
    // --- 状态和时间信息 ---
    status: 'PENDING' | 'GENERATING' | 'EXECUTING' | 'SUCCESS' | 'FAILED' | 'ERROR';
    startTime: Date;                     // 任务开始时间
    endTime: Date | null;                // 任务结束时间
    durationSeconds: number | null;      // 总耗时（秒）

    // --- AI 生成内容（用于回顾） ---
    generatedTestCode: string;           // AI 最终生成的单元测试代码内容
    
    // --- 执行结果统计 ---
    totalTests: number;                  // 总共运行的测试方法数量
    passedCount: number;                 // 通过的数量
    failedCount: number;                 // 失败的数量
    skippedCount: number;                // 跳过的数量

    // --- 详细测试用例结果 ---
    testCases: TestCaseResult[];
    
    // --- 错误/日志 ---
    errorMessage: string | null;         // 顶级错误信息（例如执行环境启动失败）
    executionLog: string | null;         // 执行服务产生的原始日志（编译/运行信息）
}

interface TestCaseResult {
    testName: string;                    // 测试方法名称 (e.g., testLoginSuccess)
    status: 'PASSED' | 'FAILED' | 'ERROR' | 'SKIPPED';
    failureMessage: string | null;       // 失败的断言信息或错误堆栈
    durationMs: number;                  // 单个测试用例执行耗时（毫秒）
}