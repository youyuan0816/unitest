// 模块：代码获取
// - 职责：根据仓库地址与分支在临时目录克隆或复用本地仓库
// - 特性：检测本地已有仓库则跳过 checkout/pull，直接使用本地代码
import simpleGit, { SimpleGit } from 'simple-git';
import * as path from 'path';
import * as fs from 'fs/promises';
import logger from "../utils/logger"

// 定义临时存储目录
const TEMP_CLONE_DIR = path.join(process.cwd(), 'temp_repos');

/**
 * 从 Git 仓库克隆或更新代码到本地目录。
 * @param repoUrl Git 仓库 URL
 * @param branch 分支名
 * @returns 仓库在本地文件系统中的完整路径 (string)
 */
export const fetchAndCloneRepo = async (
    repoUrl: string,
    branch: string,
    taskId: string
): Promise<string> => {
    logger.info({ taskId, phase: 'start', message: `Cloning repository ${repoUrl} branch ${branch}` });
    const start = new Date().getTime();
    // 1. 根据 URL 确定本地目录路径
    // e.g., https://github.com/alibaba/fastjson.git -> fastjson
    const repoName = repoUrl.split('/').pop()?.replace('.git', '') || 'temp_repo';
    const localPath = path.join(TEMP_CLONE_DIR, repoName);

    // 确保临时目录存在
    await fs.mkdir(localPath, { recursive: true });
    
    // 初始化 Git 实例
    const git: SimpleGit = simpleGit();

    try {
        // 检查目录是否为空，决定是克隆还是拉取
        const files = await fs.readdir(localPath);
        
        if (files.length === 0 || !(await fs.stat(path.join(localPath, '.git'))).isDirectory()) {
            // 目录为空或不是 Git 仓库 -> 执行克隆
            console.log(`正在克隆仓库: ${repoUrl} 到 ${localPath}，分支: ${branch}`);
            // 注意：使用 --single-branch 减少克隆量
            await git.clone(repoUrl, localPath, ['--branch', branch, '--single-branch']);
        } else {
            console.log(`检测到本地仓库，跳过更新操作，直接使用本地代码: ${localPath}`);
             // 已经是克隆目录 -> 执行拉取
            // const repo = simpleGit(localPath);
            // console.log(`正在更新仓库: ${repoUrl}，分支: ${branch}`);
            
            // // 切换到目标分支 (防止之前在其它分支)
            // await repo.checkout(branch); 
            
            // // 拉取最新代码
            // await repo.pull();
        }

        console.log(`仓库操作完成。本地路径: ${localPath}`);
        logger.info({
            taskId,
            phase: 'code_fetch',
            action: 'scan_java_files',
            localPath: localPath,
            durationMs: Date.now() - start
            });
        return localPath;

    } catch (error) {
        console.error("Git 操作失败:", error);
        // 抛出错误，让主函数捕获
        throw new Error(`无法克隆或更新仓库 ${repoUrl}，请检查分支名和权限。`);
    }
};
