// 模块：源码扫描
// - 职责：遍历 Maven 标准路径下的 .java 文件，构建 FQCN 与源码内容列表
// - 约束：忽略 package-info.java 与 module-info.java
import * as fs from "fs/promises"
import * as path from "path"
import logger from "../utils/logger"

const JAVS_SOURCE_ROOT = path.join("src", "main", "java")

/**
 * 递归查找给定目录下所有的 .java 文件，并返回它们的完整内容和全限定类名。
 * @param dirPath 仓库的本地根路径
 * @returns 包含 { className, codeContent } 的数组
 */
export const findJavaFiles = async(
    localRepoPath: string,
    taskId: string
): Promise<{ className: string, codeContent: string }[]> => {
    logger.info({ taskId, phase: 'code_fetch', action: 'scan_java_files', localPath: localRepoPath })
    const startTime = new Date().getTime()
    const fullSourcePath = path.join(localRepoPath, JAVS_SOURCE_ROOT)
    const files: { className: string, codeContent: string }[] = []

    // 内部递归函数
    async function recurseDir(currentDir: string, packagePath: string) {
        const entries = await fs.readdir(currentDir, { withFileTypes: true })

        for (const entry of entries) {
            const fullPath = path.join(currentDir, entry.name)

            if (entry.isDirectory()) {
                // 递归进入子目录
                await recurseDir(fullPath, path.join(packagePath, entry.name))
            } else if (entry.isFile() && entry.name.endsWith('.java')) {

                 if (entry.name === 'package-info.java' || entry.name === 'module-info.java') {
                    continue;
                }
                
               const codeContent = await fs.readFile(fullPath, 'utf-8');
                
                //  正确构建 Java FQCN
                const simpleClassName = entry.name.replace(/\.java$/, '');
                if (packagePath === '') {
                    // 无包类（不推荐，但合法）
                    files.push({ className: simpleClassName, codeContent });
                } else {
                    // 将 packagePath（如 "org/apache/utils"）转为 "org.apache.utils"
                    const packageDotPath = packagePath
                        .split(path.sep)
                        .filter(part => part.length > 0)
                        .join('.');
                    const className = `${packageDotPath}.${simpleClassName}`;
                    files.push({ className, codeContent });
                }
            }
        }
    }
    // 启动递归查找
    await recurseDir(fullSourcePath, "")
    logger.info({
        taskId,
        phase: 'code_fetch',
        action: 'scan_java_files',
        fileCount: files.length,
        durationMs: Date.now() - startTime
        });
    return files;
}
