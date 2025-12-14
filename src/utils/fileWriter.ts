// 模块：文件写入与工程骨架
// - 职责：统一生成 Maven 项目结构，写入源码与测试代码，并注入必要的测试依赖
// - 产物：在 generated_tests 目录下创建独立测试工程，供执行器使用
import * as fs from "fs/promises"
import * as path from "path"
import { fileURLToPath } from "url"
import logger from "./logger";
import { parseStringPromise, Builder } from "xml2js"

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

const PROJECT_NAME = "commons-lang2-test-suite"

const OUTPUT_BASE_DIR  = path.join(__dirname, "../../generated_tests")

const OUTPUT_PROJECT_ROOT = path.join(OUTPUT_BASE_DIR, PROJECT_NAME)

let OUTPUT_INITIALIZED = false
// 标准测试依赖
const TEST_DEPENDENCIES = [
  {
    groupId: 'org.junit.jupiter',
    artifactId: 'junit-jupiter',
    version: '5.10.0',
    scope: 'test'
  },
  {
    groupId: 'org.mockito',
    artifactId: 'mockito-core',
    version: '5.7.0',
    scope: 'test'
  }
];

function hasDependency(dependencyList: any[], dep: typeof TEST_DEPENDENCIES[0]): boolean {
  return dependencyList.some(d => 
    d.groupId?.[0] === dep.groupId &&
    d.artifactId?.[0] === dep.artifactId
  );
}

function getDependenciesFromPom(pomObj: any): any[] {
  const depsSection = pomObj?.project?.dependencies?.[0];
  if (!depsSection) return [];
  
  // 关键：dependency 是一个数组，即使只有一个元素
  return depsSection.dependency || [];
}
function setDependenciesInPom(pomObj: any, dependencyList: any[]) {
  pomObj.project.dependencies = [{
    dependency: dependencyList
  }];
}

async function generatePomXml(projectRoot: string, sourceRepoPath: string) {
    const sourcePomPath = path.join(sourceRepoPath, 'pom.xml');
    const targetPomPath = path.join(projectRoot, 'pom.xml');

    let pomObj: any;

    try {
    // 尝试读取源 pom.xml
    const sourceContent = await fs.readFile(sourcePomPath, 'utf-8');
     pomObj = await parseStringPromise(sourceContent, {
      explicitArray: true,   // 确保所有元素都是数组（默认 true，但显式声明更安全）
      ignoreAttrs: false,
    });
    console.log('📄 读取源项目 pom.xml 成功');
  } catch (err) {
    console.warn('⚠️ 未找到源 pom.xml，使用基础模板');
    // 创建最小 pom
    pomObj = {
      project: {
        $: { 'xmlns': 'http://maven.apache.org/POM/4.0.0' },
        modelVersion: ['4.0.0'],
        groupId: ['com.example'],
        artifactId: ['generated-test-suite'],
        version: ['1.0.0'],
        dependencies: [[]]
      }
    };
  }

  let dependencyList = getDependenciesFromPom(pomObj);

    for (const dep of TEST_DEPENDENCIES) {
    if (!hasDependency(dependencyList, dep)) {
      dependencyList.push({
        groupId: [dep.groupId],
        artifactId: [dep.artifactId],
        version: [dep.version],
        scope: [dep.scope]
      });
      console.log(`➕ 注入依赖: ${dep.groupId}:${dep.artifactId}`);
    }
  }
  setDependenciesInPom(pomObj, dependencyList);

  // 序列化回 XML
  const builder = new Builder({ headless: true, renderOpts: { pretty: true } });
  let xmlOutput = builder.buildObject(pomObj);

   if (!xmlOutput.includes('xmlns="http://maven.apache.org/POM/4.0.0"')) {
    xmlOutput = xmlOutput.replace(
      '<project>',
      '<project xmlns="http://maven.apache.org/POM/4.0.0">'
    );
  }

  await fs.writeFile(targetPomPath, xmlOutput, 'utf-8');
  console.log('生成增强版 pom.xml（含测试依赖）');
}

/**
 * 将 AI 生成的单元测试代码保存到统一的 Java 项目结构中。
 * @param className 目标 Java 类名 (e.g., org.apache.commons.lang3.concurrent.Memoizer)
 * @param generatedTestCode AI 生成的 Java 测试代码内容
 * @param sourceCode (可选) 对应的 Java 源码内容
 */
export const saveGeneratedTestFiles = async (
    className: string,
    generatedTestCode: string,
    sourceCode: string,
    taskId: string,
    sourceRepoPath: string
): Promise<string> => {

    if (!OUTPUT_INITIALIZED) {
        await fs.rm(OUTPUT_PROJECT_ROOT, { recursive: true, force: true }).catch(() => null)
        OUTPUT_INITIALIZED = true
    }

    if (!(await fs.stat(OUTPUT_PROJECT_ROOT).catch(() => null))) {
        await fs.mkdir(OUTPUT_PROJECT_ROOT, { recursive: true })
        await generatePomXml(OUTPUT_PROJECT_ROOT, sourceRepoPath); // 你的 pom.xml 模板函数
        
    }

   try {
 // 提取包路径和简单类
    const lastDotIndex = className.lastIndexOf(".")
    const packageName = lastDotIndex !== -1 ? className.substring(0, lastDotIndex): "";
    const simpleClassName = className.substring(lastDotIndex + 1);

    // 构建标准Maven路径
    const packagePath = packageName.replace(/\./g, path.sep)
    const sourceFilePath = path.join(
        OUTPUT_PROJECT_ROOT,
        "src", "main", "java",
        packagePath,
        `${simpleClassName}.java`
    )

    const testFilePath = path.join(
        OUTPUT_PROJECT_ROOT,
        "src", "test", "java",
        packagePath,
        `${simpleClassName}Test.java`
    )
    // 创建目录
    await fs.mkdir(path.dirname(sourceFilePath), { recursive: true})
    await fs.mkdir(path.dirname(testFilePath), { recursive: true})

    // 写入源码
    if (sourceCode !== undefined) {
        await fs.writeFile(sourceFilePath, sourceCode, 'utf-8');
        console.log(`源码已保存至: ${sourceFilePath}`);
    }
    // 写入测试代码
    await fs.writeFile(testFilePath, generatedTestCode, 'utf-8');
    console.log(`单元测试代码已保存至: ${testFilePath}`);
    logger.info({
      taskId,
      phase: 'generation',
      action: 'save_generated_test_files',
      className,
      sourceFilePath,
      testFilePath,
    })
    return OUTPUT_PROJECT_ROOT
   } catch (error) {
    console.error("保存文件时出错:", error);
    throw error;
   }
}
