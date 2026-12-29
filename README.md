<p align="center"><img src="app/src/main/res/drawable/brand.webp" width="88" alt="WattBar"></p>

# WattBar · Android

**简体中文** · [English](README.en.md) · [源码下载](https://github.com/movinghorse/WattBarAndroid/releases/latest) · [MIT](LICENSE)

[![Android CI](https://github.com/movinghorse/WattBarAndroid/actions/workflows/check.yml/badge.svg)](https://github.com/movinghorse/WattBarAndroid/actions/workflows/check.yml)

WattBar 每秒更新一次 Android 手机的电池充放电功率。打开就能看到电量、电压、电流、温度，以及最近 60 秒的功率曲线、均值和峰值。无需联网或额外权限，退到后台停止采样，不保存历史记录。

<p align="center"><img src="docs/images/charging.png" width="320" alt="WattBar · 98% · 3.85 W"></p>

**插着充电器，为什么只有 3.85 W？** 截图时电量已达 98%，电池电压 4.472 V，电流 860 mA，净充电功率约为 4.472 × 0.860 = 3.85 W。手机自身耗电和转换损耗不在这个数字里。要测 USB 输入功率，请使用外接功率计。

## 运行

支持 Android 8.0（API 26）及以上。v1.0.0 发布源码，不分发个人调试签名包。使用 Android Studio 打开项目，选中 app 和真机，点击 Run。也可使用 JDK 21、Android SDK 35 和随附的 Gradle Wrapper：

```sh
git clone https://github.com/movinghorse/WattBarAndroid.git
cd WattBarAndroid
./gradlew :app:testDebugUnitTest :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Windows 请使用 `gradlew.bat`。如旧测试包签名不同，需先卸载旧包。模拟器可检查布局，不适合验证充电功率。

## 如何读数

- [BatteryManager](https://developer.android.com/reference/android/os/BatteryManager) 提供瞬时电流，电池广播提供电压和系统状态。功率取绝对值，电流保留正负号。系统标记「充电中」时，电池仍可能短暂放电。
- 不提供有效值时显示「—」，曲线断开；零值参与统计。硬件更新可能慢于每秒一次。点击暂停冻结读数，切换电源、充电状态或采样间隔超过 2.5 秒会重置窗口。
- 已在荣耀 FLC-AN00 验证。该机型在电量计数为 1–6000 且电流绝对值不超过 30000 时按毫安换算，其他情况按微安处理。此兼容逻辑不适用于推断其他机型。

其他平台：[macOS](https://github.com/movinghorse/WattBar) · [HarmonyOS](https://github.com/movinghorse/WattBarHarmony)

[参与贡献](CONTRIBUTING.md) · [安全反馈](SECURITY.md) · [更新记录](CHANGELOG.md)
