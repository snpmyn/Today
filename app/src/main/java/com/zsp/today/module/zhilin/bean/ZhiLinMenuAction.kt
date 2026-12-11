package com.zsp.today.module.zhilin.bean

/**
 * Created on 2026/3/27.
 * @author 郑少鹏
 * @desc 知林菜单动作
 */
sealed class ZhiLinMenuAction {
    object TabLayout : ZhiLinMenuAction()
    object RxJava : ZhiLinMenuAction()
    object Compose : ZhiLinMenuAction()
    object Interview : ZhiLinMenuAction()
    object CustomView : ZhiLinMenuAction()
    object Mvp : ZhiLinMenuAction()
    object History : ZhiLinMenuAction()
    object FLOATING : ZhiLinMenuAction()
    object OVERLAY : ZhiLinMenuAction()
    object CAROUSEL : ZhiLinMenuAction()
    object POETRY : ZhiLinMenuAction()
    object NETWORK : ZhiLinMenuAction()
    object CAMERA : ZhiLinMenuAction()

    companion object {
        fun getMenuIdFromZhiLinMenuAction(zhiLinMenuAction: ZhiLinMenuAction): Int {
            return when (zhiLinMenuAction) {
                is TabLayout -> 1
                is RxJava -> 2
                is Compose -> 3
                is Interview -> 4
                is CustomView -> 5
                is Mvp -> 6
                is History -> 7
                is FLOATING -> 8
                is OVERLAY -> 9
                is CAROUSEL -> 10
                is POETRY -> 11
                is NETWORK -> 12
                is CAMERA -> 13
            }
        }
    }
}