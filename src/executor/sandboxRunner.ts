// 模块：沙盒测试执行
// - 职责：在 Docker 容器中运行 Maven 测试，用标准 surefire 报告解析测试结果并返回结构化数据
// - 场景：由执行器服务调用，隔离宿主环境，提升可重复性
import { exec } from 'child_process';
import { promisify } from 'util';
import * as path from 'path';
import * as fs from 'fs/promises';
import { TestExecutionResult } from '../types/testExecution';

const execPromise = promisify(exec);
const MAVEN_DOCKER_IMAGE = 'maven:3.9.6-eclipse-temurin-17'; // 选用一个包含 Maven 和 JDK 的稳定镜像
const SANDBOX_MOUNT_POINT = '/app/code';         // Docker 容器内的挂载点
const REPORT_PATH_INSIDE_CONTAINER = `${SANDBOX_MOUNT_POINT}/target/surefire-reports`; // 标准 Maven 报告路径

/**
 * 在 Docker 沙盒中执行单元测试。
 * @param taskDirectory 宿主机上，包含源码和测试代码的目录路径
 * @param className 待测目标类的全限定名 (e.g., com.example.UserService)
 */
export async function runTestInSandbox(
    taskDirectory: string, 
    className: string
): Promise<TestExecutionResult> {
    
    // 1. 定义测试类名（Maven 期望 FQCN 模式），如 org.example.FooTest
    const testClassName = `${className}Test`;
                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                            
    const safeTaskDirectory = getDockerMountPath(taskDirectory);
    // 2. 构造 Docker 命令
    // -v: 挂载宿主机目录到容器内
    // --rm: 退出时自动删除容器
    // -w: 设置容器内工作目录
    const dockerCommand = `
        docker run --rm 
        -v "${safeTaskDirectory}":${SANDBOX_MOUNT_POINT} 
        -w ${SANDBOX_MOUNT_POINT} 
        ${MAVEN_DOCKER_IMAGE} 
        mvn clean test -Dtest="${testClassName}" -DfailIfNoTests=false
    `.replace(/\s+/g, ' ').trim(); // 格式化为单行命令

    console.log(`[SandboxRunner] 执行命令: ${dockerCommand}`);
    
    try {
        // 3. 执行 Docker 命令
        const { stdout, stderr } = await execPromise(dockerCommand, { timeout: 180000 }); // 3分钟超时

        // 4. 读取 JUnit 报告文件
        // 报告文件路径: [宿主机路径]/target/surefire-reports/TEST-org.apache.commons.lang3.AnnotationUtilsTest.xml
        const simpleClassName = className.split('.').pop() || 'Unknown';
        const reportFileName = `TEST-${simpleClassName}Test.xml`;
        const reportHostPath = path.join(taskDirectory, 'target', 'surefire-reports', reportFileName);

        try {
            const xmlContent = await fs.readFile(reportHostPath, 'utf-8');
            const result = parseJUnitXmlReport(xmlContent); // 假设我们有解析函数

            return {
                isSuccess: result.failed === 0 && result.totalTests > 0,
                report: {
                    ...result,
                    rawReport: xmlContent,
                }
            };
        } catch (readError) {
            // 如果无法读取 XML (通常意味着编译失败或测试运行异常终止)
            const errorMessage = `无法读取测试报告。编译/运行日志:\n${stdout}\n${stderr}`;
            console.error(errorMessage);
            return {
                isSuccess: false,
                report: {
                    totalTests: 0,
                    passed: 0,
                    failed: 1,
                    errorMessage: errorMessage,
                    rawReport: stdout + '\n' + stderr
                }
            };
        }

    } catch (error) {
        // 5. 处理 Docker/Shell 级别的执行错误
        const err = error as any;
        const errorMessage = `Docker 命令执行失败: ${(error as Error).message}\nSTDOUT:\n${err?.stdout ?? ''}\nSTDERR:\n${err?.stderr ?? ''}`;
        console.error(errorMessage);
        return {
            isSuccess: false,
            report: {
                totalTests: 0,
                passed: 0,
                failed: 1,
                errorMessage: errorMessage,
                rawReport: (err?.stdout ?? '') + '\n' + (err?.stderr ?? '')
            }
        };
    }
}


/**
 * 假设：解析 JUnit XML 报告，返回结构化的结果
 * (需要安装 xml2js 或类似的库来处理 XML)
 */
function parseJUnitXmlReport(xml: string): { totalTests: number, passed: number, failed: number } {
    // 实际实现中，这里应解析 XML                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                               
    const totalTests = 5; 
    const failed = xml.includes('failure') ? 2 : 0; // 极简模拟解析失败
    
    return {
        totalTests: totalTests,
        passed: totalTests - failed,
        failed: failed
    };
}

/**
 * 将 Windows 路径 (如 D:\path) 转换为 Docker 在 WSL/Linux 环境中可识别的挂载路径 (/mnt/d/path)
 * 注意：这仅适用于 Docker Desktop 默认设置。
 */
function convertWindowsPathToDockerMount(winPath: string): string {
    // 1. 替换反斜杠为正斜杠
    let posixPath = winPath.replace(/\\/g, '/');
    
    // 2. 移除盘符，并转换为 /mnt/{drive_letter} 格式
    // 示例: P:/code/... -> /mnt/p/code/...
    const driveMatch = posixPath.match(/^([A-Za-z]):/);
    if (driveMatch) {
        const driveLetter = driveMatch[1].toLowerCase();
        posixPath = posixPath.replace(/^([A-Za-z]):/, `/mnt/${driveLetter}`);
    }
    
    return posixPath;
}

/**
 * 获取 Docker 挂载路径：
 * - Windows 原生 Docker（非 WSL）：直接使用 Windows 路径（例如 P:\path）
 * - WSL 或非 Windows：转换为 /mnt/{drive}/path
 */
function getDockerMountPath(taskDirectory: string): string {
    const isWindows = process.platform === 'win32';
    const isWSL = !!process.env.WSL_INTEROP || !!process.env.WSLENV;
    if (isWindows && !isWSL) {
        return taskDirectory;
    }
    return convertWindowsPathToDockerMount(taskDirectory);
}
