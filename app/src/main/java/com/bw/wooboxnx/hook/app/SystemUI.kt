package com.bw.wooboxnx.hook.app

import com.bw.wooboxnx.hook.app.systemui.features.AOSPSingleHandModeAdjust
import com.bw.wooboxnx.hook.app.systemui.features.CameraBattery
import com.bw.wooboxnx.hook.app.systemui.features.FingerprintRing
import com.bw.wooboxnx.hook.app.systemui.features.GestureStartDefaultDigitalAssist
import com.bw.wooboxnx.hook.app.systemui.features.MoonNotch
import com.bw.wooboxnx.hook.app.systemui.features.NotificationGroupClickExpand
import com.bw.wooboxnx.hook.app.systemui.features.NoVibrateVolKeyLongPress
import com.bw.wooboxnx.hook.app.systemui.features.ShadeSwitchFix
import com.bw.wooboxnx.hook.app.systemui.features.ShadeBlurOff
import com.bw.wooboxnx.hook.app.systemui.features.UnHideClipBoardOverlay
import com.bw.wooboxnx.hook.app.systemui.lockscreen.AllowAdjustVolume
import com.bw.wooboxnx.hook.app.systemui.lockscreen.KSBFontRestore
import com.bw.wooboxnx.hook.app.systemui.qs.*
import com.bw.wooboxnx.hook.app.systemui.statusbar.*
import com.bw.wooboxnx.util.xposed.base.AppRegister
import de.robv.android.xposed.callbacks.XC_LoadPackage

object SystemUI : AppRegister() {
    override val packageName: List<String> = listOf("com.android.systemui")
    override val processName: List<String> = emptyList()
    override val logTag: String = "WooBox-SystemUI"
    override val loadDexkit: Boolean = true

    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam) {
        autoInitHooks(
            lpparam,
            //快速设置
            QSCustom, //快速设置自定义
                    ShadeSwitchFix, //切换闪烁修复
            ShadeBlurOff, //排查用：关闭面板模糊
            QSClockShowSecond, //下拉状态栏时钟显秒
            QSHeaderShortcut,//重定向日期打开日历
            QSHeaderShowControl,//显示搜索和运营商
            QSHeaderFontRestore,//时间日期图标字体恢复默认

            //状态栏
            StatusBarDoubleTapToSleep, //双击状态栏锁屏
            BatteryIconAdjuster,//隐藏电量百分比号,连接电源时显示充电图标
            NetworkSpeedAdjuster, //双排网速,网速秒刷
            HideWifiActivityIcon, //隐藏WIFI箭头
            HideMobileActivityIcon, //隐藏移动箭头
            HideVpnIcon,//老版本隐藏VPN图标
            BTiconUseGlobalacts,//未连接设备时隐藏蓝牙图标
            AOSPNotify,//原生通知图标和通知样式
            NotificationGroupClickExpand,//点通知组先展开/收起
            FanRRIconAlign,//原生通知图标和通知样式后风扇刷新图标对齐
            SBFontRestore,//时钟字体恢复

            //通知类，废弃
//            RemoveUSBDebugging, //移除USB调试已开启通知
//            RemoveFinishedCharging, //移除已充满通知
//            RemoveDevModeIsOn, //移除开发者模式已开启通知

            //特性
            GestureStartDefaultDigitalAssist,//手势打开默认数字助理
            NoVibrateVolKeyLongPress,//禁用长按调音量振动
            AOSPSingleHandModeAdjust,//单手模式允许下拉通知栏
            UnHideClipBoardOverlay,//显示原生剪切版浮窗
            MoonNotch,//摄像头位置显示弯月
            CameraBattery,//摄像头位置显示电量

            //锁屏界面
            AllowAdjustVolume,//锁屏允许调整音量
            KSBFontRestore,//锁屏字体恢复，不要汉仪正圆了
            FingerprintRing,//锁屏指纹图标改成圆环
        )
    }
}
