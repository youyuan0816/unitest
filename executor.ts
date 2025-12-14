// executor.ts

import { startExecutorService } from './src/executor/executorService';

async function main() {
    console.log("=====================================");
    console.log("   🚀 Test Executor Service Starting  ");
    console.log("=====================================");
    try {
        await startExecutorService();
    } catch (error) {
        console.error("Executor Service 启动失败并退出:", error);
        process.exit(1);
    }
}

main();