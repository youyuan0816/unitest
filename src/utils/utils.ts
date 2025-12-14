/**
 * 生成一个基于时间戳和随机数的唯一ID。
 * 格式通常为：[UnixTime]_[RandomSuffix]
 * @returns 唯一的字符串ID
 */

export const generateUniqueId = (): string => {
    // 获取当前的Unix时间戳
    const timestamp = Date.now().toString()
    // 生成一个随机的十六进制后缀
    const randomSuffix = Math.floor(Math.random() * 1000000).toString(16)
    // 组合时间戳和随机后缀
    return `${timestamp}_${randomSuffix}`
}
