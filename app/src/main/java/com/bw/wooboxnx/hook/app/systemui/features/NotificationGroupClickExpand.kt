package com.bw.wooboxnx.hook.app.systemui.features

import android.view.View
import com.bw.wooboxnx.util.hasEnable
import com.bw.wooboxnx.util.xposed.Log
import com.bw.wooboxnx.util.xposed.base.HookRegister
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge

/**
 * 点通知组先展开/收起，而不是直接打开 App。
 *
 * 原生 NotificationClicker.onClick() 对"收起状态的分组摘要"不做展开，
 * 直接走 onNotificationClicked() 把 App 拉起来。这里在点击前把分组切换一下：
 * - 收起 → 展开；
 * - 展开 → 收起；
 * 并拦掉后面的启动逻辑。
 *
 * 展开用的是 GroupExpansionManager（和右侧小箭头同一条路径），
 * 带动画、箭头状态、分组高度刷新。
 */
object NotificationGroupClickExpand : HookRegister() {

    override fun init() = hasEnable("notif_group_click_expand") {
        runCatching {
            val cl = getDefaultCL()
            val rowCls = cl.loadClass(
                "com.android.systemui.statusbar.notification.row.ExpandableNotificationRow"
            )
            val entryCls = cl.loadClass(
                "com.android.systemui.statusbar.notification.collection.NotificationEntry"
            )
            val clickerCls = cl.loadClass(
                "com.android.systemui.statusbar.notification.NotificationClicker"
            )

            val onClick = clickerCls.getDeclaredMethod("onClick", View::class.java)
            val isSummary = rowCls.getMethod("isSummaryWithChildren")
            val areExpanded = rowCls.getMethod("areChildrenExpanded")
            val getEntry = rowCls.getMethod("getEntry")
            val onExpansionChanged = rowCls.getMethod(
                "onExpansionChanged",
                Boolean::class.javaPrimitiveType,
                Boolean::class.javaPrimitiveType
            )
            val managerField = rowCls.getDeclaredField("mGroupExpansionManager")
                .apply { isAccessible = true }
            val changingField = rowCls.getDeclaredField("mGroupExpansionChanging")
                .apply { isAccessible = true }
            val managerCls = managerField.type
            val setExpanded = managerCls.getMethod(
                "setGroupExpanded", entryCls, Boolean::class.javaPrimitiveType
            )

            XposedBridge.hookMethod(onClick, object : XC_MethodHook() {
                override fun beforeHookedMethod(param: MethodHookParam) {
                    runCatching {
                        val row = param.args[0] ?: return
                        if (!rowCls.isInstance(row)) return
                        if (isSummary.invoke(row) != true) return

                        val entry = getEntry.invoke(row) ?: return
                        val manager = managerField.get(row) ?: return
                        val wasExpanded = areExpanded.invoke(row) as? Boolean ?: return

                        changingField.setBoolean(row, true)
                        setExpanded.invoke(manager, entry, !wasExpanded)
                        onExpansionChanged.invoke(row, true, wasExpanded)

                        // 拦掉原生"打开 App"的逻辑
                        param.result = null
                        Log.i("notification group click -> expanded=${!wasExpanded}")
                    }.onFailure {
                        Log.px("E", "group click hook failed: $it", it, logInRelease = true)
                    }
                }
            })
            Log.i("NotificationGroupClickExpand hooked")
        }.onFailure {
            Log.px("E", "NotificationGroupClickExpand init failed: $it", it, logInRelease = true)
        }
    }
}
