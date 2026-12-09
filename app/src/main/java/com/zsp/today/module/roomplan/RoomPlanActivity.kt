package com.zsp.today.module.roomplan // 声明当前文件所属的包名

import android.os.Bundle // 导入页面状态包类
import androidx.activity.enableEdgeToEdge // 导入开启边到边沉浸式显示方法
import androidx.appcompat.app.AppCompatActivity // 导入 AppCompatActivity 基类
import androidx.compose.ui.platform.ViewCompositionStrategy // 导入 Compose 视图组合销毁策略
import com.zsp.today.databinding.ActivityRoomPlanBinding // 导入对应 XML 生成的 ViewBinding 类

/**
 * Created on 2026/12/9.
 * @author 郑少鹏
 * @desc 房间空间图页
 */
class RoomPlanActivity : AppCompatActivity() { // 继承 AppCompatActivity 作为空间图页面宿主

    private lateinit var binding: ActivityRoomPlanBinding // 声明视图绑定对象

    override fun onCreate(savedInstanceState: Bundle?) { // 页面创建生命周期回调
        enableEdgeToEdge() // 开启边到边沉浸式体验，配合 Compose 内的 systemBarsPadding() 避让系统栏
        super.onCreate(savedInstanceState) // 调用父类创建逻辑
        binding = ActivityRoomPlanBinding.inflate(layoutInflater) // 加载 activity_room_plan.xml 布局
        setContentView(binding.root) // 设置根视图为页面内容

        initView() // 初始化 ComposeView 与空间图界面
    }

    private fun initView() { // 初始化界面组件
        binding.roomPlanActivityCv.apply { // 配置布局中的 ComposeView
            setViewCompositionStrategy(
                ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed // 随视图树生命周期销毁自动释放组合状态
            )
            setContent { // 设置 Compose 根内容
                RoomPlanScreen() // 挂载纯本地精细尺寸空间图主界面
            }
        }
    }
}