package com.zsp.today.module.allowance

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/**
 * @decs: 度支页
 * @author: 郑少鹏
 * @date: 2026/12/11 11:13
 * @version: v 1.0
 */
class AllowanceActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // 原来 XML 布局挂载方式
        // 现由下方 setContent 接管界面渲染
        //setContentView(R.layout.activity_allowance)

        // 原来 View 体系手动处理系统栏避让 insets 写法
        // 现由 AllowanceScreen 内部 Scaffold 的 innerPadding 自动处理
        /*ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }*/

        // 将 Compose UI 树挂载到当前 Activity 作为根内容
        // 替代传统 setContentView(R.layout.xxx)
        // 无需先 inflate XML 再 findViewById 绑定控件
        // 现在 UI 树直接由 Kotlin 代码构建
        setContent {
            // 应用 Material 3 主题容器
            // 为内部组件提供颜色、排版 (Typography) 与圆角规范上下文

            // MaterialTheme 为子树提供 colorScheme、typography、shapes 等设计系统上下文
            // 内部组件通过 MaterialTheme.colorScheme.xxx、MaterialTheme.typography.xxx 读取
            // 类似在 styles.xml / themes.xml 中定义主题属性，并由控件自动继承样式。

            // 后续若对接项目自身视觉风格
            // 可替换为自定义主题封装组件
            MaterialTheme {
                // 在当前组合 (Composition) 生命周期内创建并保持可变状态：
                // - remember：确保重组 (Recomposition) 时不会重新初始化为默认 AllowanceUiState()
                // - mutableStateOf(...)：包装状态对象，当引用被赋值为新实例时，读取该状态的 Composable 会自动重组刷新。

                // 学习阶段先放在 Activity 内验证闭环
                // 后续进阶时可抽离到 ViewModel + StateFlow

                // 语法规则：属性委托 by (非类委托)
                // 将 uiState 取值 (getValue) 与赋值 (setValue) 委托给 MutableState<AllowanceUiState>
                // 从而可直接通过 uiState 读写状态
                // 无需手动写 .value (需导入 getValue / setValue)

                // mutableStateOf(AllowanceUiState()) 创建一个可观察的状态容器 MutableState<AllowanceUiState>
                // 里面包着初始的 AllowanceUiState()
                // by 把 uiState 的读写转发给了这个 MutableState 对象
                var uiState by remember { mutableStateOf(AllowanceUiState()) }

                // 渲染度支主界面
                // 采用 “状态向下流动 (uiState)、事件向上传递 (onXxx)” 的单向数据流模式
                AllowanceScreen(
                    uiState = uiState,
                    // 新增支出回调：根据用户输入的用途和金额构造新条目
                    // 通过 data class 的 copy() 生成新的不可变状态对象 (新列表放在最前)
                    // 触发界面与水位 / 余量计算联动更新
                    onAddExpense = { title, amount ->
                        val newItem = ExpenseItem(title = title, amount = amount)
                        uiState = uiState.copy(
                            // 在 Kotlin 标准库中
                            // Iterable.plus(elements: Iterable<T>) 重载了 + 运算符
                            // 因此 List + List 会返回一个包含两者元素的新 List (不会修改原列表)

                            // 左侧拼接进来的元素排在索引 0 (最前面)
                            expenses = listOf(newItem) + uiState.expenses
                        )
                    },
                    // 删除 / 撤销支出回调：过滤掉指定 id 的消费记录并生成新状态
                    // 触发列表移除及剩余额度、水位比例的自动回升刷新
                    onDeleteExpense = { id ->
                        uiState = uiState.copy(
                            // 语法规则：集合 filterNot 扩展函数
                            // 剔除满足条件 it.id == id 的元素，保留其余不满足条件的元素，返回新 List。

                            // 语法规则：集合 filter 扩展函数
                            // 保留满足条件的元素，过滤掉不满足条件的元素，返回新 List。
                            expenses = uiState.expenses.filterNot { it.id == id })
                    },
                    // 顶部返回按钮回调：交由 Activity 结束当前页面
                    onBackClick = { finish() })
            }
        }
    }
}