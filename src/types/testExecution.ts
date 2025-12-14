export interface TestExecutionResult {
    isSuccess: boolean;
    report: {
        totalTests: number;
        passed: number;
        failed: number;
        errorMessage?: string; // 如果编译或运行失败，记录错误信息
        rawReport?: string; // 原始 JUnit XML 或控制台输出
    };
}