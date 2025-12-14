

export function extractJavaCode(markdownOrCode: string): string {
    const codeBlockRegex = /```(?:java)?\n([\s\S]*?)```/;
    const match = markdownOrCode.match(codeBlockRegex);
    return match ? match[1].trim() : '';
}