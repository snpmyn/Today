package com.zsp.today.module.allowance

import java.util.UUID

/**
 * @decs: 度支模型
 * @author: 郑少鹏
 * @date: 2026/12/11 10:57
 * @version: v 1.0
 */
enum class AllowanceLevel {
    /**
     * 充裕
     * > 50%
     */
    ABUNDANT,

    /**
     * 适中
     * 20% ~ 50%
     */
    MODERATE,

    /**
     * 吃紧
     * < 20%
     */
    LOW
}

data class ExpenseItem(
    // 主构造函数中只有带 `=` 默认值的参数在初始化时才能省略
    // 无默认值的参数必须传值

    // 传参时可按声明顺序对应位置
    // 也可用具名参数 (如 id = ...) 显式指定
    val id: String = UUID.randomUUID().toString(), val title: String, val amount: Double
)

data class AllowanceUiState(
    // 所有主构造函数参数均提供默认值
    // 因此初始化时可全部省略 (如直接调用 AllowanceUiState())
    val title: String = "本月咖啡与零食",
    val totalAllowance: Double = 1000.0,
    val expenses: List<ExpenseItem> = listOf(
        // 未显式传 id
        // 编译期自动填入默认参数表达式 UUID.randomUUID().toString()
        ExpenseItem(title = "手冲咖啡", amount = 32.0),
        ExpenseItem(title = "可颂面包", amount = 18.0)
    )
) {
    // val 表示只读属性 (无 setter -> 外部不可直接赋值)
    // 不代表值不可变

    // 自定义 get() 后每次读取属性都会执行表达式
    // 而非仅在初始化时求值一次

    // 单参数 Lambda 省略参数名时
    // 默认隐式参数名为 it
    // 代表当前遍历到的集合元素 (ExpenseItem)
    val spentAmount: Double
        get() = expenses.sumOf { it.amount }

    // 每次读取时现算
    // Double.coerceAtLeast(min) 是标准库扩展函数
    // 小于 min 时返回 min
    val remainingAmount: Double
        get() = (totalAllowance - spentAmount).coerceAtLeast(0.0)

    // if / else 在 Kotlin 中是表达式
    // 可直接作为 get() 的返回值
    // coerceIn(min, max) 将结果夹在指定区间内
    val remainingRatio: Float
        get() = if (totalAllowance <= 0.0) 0f
        else (remainingAmount / totalAllowance).toFloat().coerceIn(0f, 1f)

    // 无参 when 表达式按分支自上而下匹配第一个为 true 的布尔条件
    val level: AllowanceLevel
        get() = when {
            remainingRatio > 0.5f -> AllowanceLevel.ABUNDANT
            remainingRatio > 0.2f -> AllowanceLevel.MODERATE
            else -> AllowanceLevel.LOW
        }
}