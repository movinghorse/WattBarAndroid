# 参与贡献 · Contributing

请从 main 创建分支，每个 PR 聚焦一个问题，附设备型号、Android 版本、复现步骤和预期结果。请勿提交设备序列号、个人日志、签名或密钥。

Keep each PR focused. Include a device model, Android version, reproduction steps and expected result. Remove personal logs, device IDs and signing material.

- 使用 JDK 21 和 Android SDK 35。Run `./gradlew :app:testDebugUnitTest :app:assembleRelease`.
- 适配电流单位时补充回归测试。Include raw current, voltage and charge counter units plus a regression test for device-specific conversions.
- 在真机验证插拔、暂停与恢复、前后台切换。Verify unplug/replug, pause/resume and background transitions. Add a privacy-checked screenshot for UI changes.

Contributions are licensed under [MIT](LICENSE).
