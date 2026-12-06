# HealthyForJerkoff

**stay healthy for 🦌**

[![Android CI](https://github.com/NeitherTourRest/HealthyForJerkoff/actions/workflows/android.yml/badge.svg)](https://github.com/NeitherTourRest/HealthyForJerkoff/actions/workflows/android.yml)

一个开源的 Android 应用。每天记录健康习惯，赚取🦌币，用于记录有节制的 🦌。项目主旨是「保持健康生活的目的就是为了🦌」。

- 打卡赚🦌币：自定义事件池，用启用开关决定今日事件
- 模式管理：内置贤者 / 正常 / 强🦌灰飞烟灭模式，也可保存自己的模式
- 贷款、手动还款、定期存款与借贷称号
- 个人统计、距上次 🦌、健康日历热力图与九项成就
- 本地离线存档，覆盖安装保留全部数据

已实现离线 Android 首版，后续可能开发网站。

## 界面预览

| 今日 | 钱包 | 我的 |
| :---: | :---: | :---: |
| <img src="docs/screenshots/today.jpg" width="240" alt="今日：打卡与购买"> | <img src="docs/screenshots/wallet.jpg" width="240" alt="钱包：账单与借贷"> | <img src="docs/screenshots/profile.jpg" width="240" alt="我的：累计统计"> |
| 打卡赚币，查看今日进度 | 账单、借贷与定期存款 | 累计统计与设置入口 |
| <img src="docs/screenshots/settings.jpg" width="240" alt="设置：健康事件管理"> | <img src="docs/screenshots/bank-loan.jpg" width="240" alt="银行贷款"> | <img src="docs/screenshots/guide.jpg" width="240" alt="玩法说明"> |
| 逐项添加、编辑健康事件 | 主动借款与手动还款 | 一屏了解核心玩法 |

截图来自 v0.4.1。

## 构建与测试

需要 JDK 17 或 21、Android SDK 35。将 SDK 路径写入本地的 local.properties，然后运行 gradlew.bat assembleDebug。安装包位于 app/build/outputs/apk/debug/app-debug.apk。

运行 gradlew.bat assembleRelease 构建签名安装包，产物位于 app/build/outputs/apk/release/app-release.apk。签名密钥与密码存放在本地 keystore/ 目录（已忽略），仓库内不包含；缺少该目录时仍可构建未签名包。应用图标为自适应矢量图标（深绿底、鹿头与硬币前景），源文件见 app/src/main/res/drawable/ic_launcher_foreground.xml 与 mipmap-anydpi-v26/。

Windows 可运行 powershell -ExecutionPolicy Bypass -File scripts/test.ps1 执行业务核心测试。Android 静态检查入口为 gradlew.bat lintDebug。

最新安装包见 [Releases](https://github.com/NeitherTourRest/HealthyForJerkoff/releases)。

## 升级与数据

覆盖安装同签名的 Release 包会保留本地账户，包括自定义健康事件、打卡记录、余额、贷款和定期。升级时请勿卸载应用；卸载会清除全部数据。Debug 包与 Release 包签名不同，不能相互覆盖；日常使用请始终安装 Releases 中的签名包。

核心测试会加载 `tests/fixtures/` 中 0.1.0 与 0.2.0 格式的存档样本，确保后续版本升级后事件和历史数据仍然保留。

## 项目文档

| 文档 | 内容 |
| --- | --- |
| [产品需求](docs/product.md) | 产品目标、核心流程、功能范围和验收场景 |
| [🦌币与借贷规则](docs/economy.md) | 收支、信用额度、定期、还款与称号 |
| [设置与自定义](docs/cycles.md) | 健康事件、消费价格和银行参数的设置方式 |
| [决策与待定问题](docs/decisions.md) | 已确认的决定、待定方案和后续讨论议题 |
| [Android 界面设计](docs/frontend.md) | Figma 设计稿、应用导航和主要交互 |
| [开发计划](docs/development.md) | 实施阶段、技术方案和首版实现决定 |
| [验收说明](docs/acceptance.md) | 安装、测试结果、操作清单和当前限制 |

讨论形成新决定时，同步更新对应的设计文档和决策记录。设计文档维护当前规则，决策记录保留决定的缘由与变更。正文中的「草案」供讨论，确认后再作为实现依据。

## 许可证

本项目使用 [MIT 许可证](LICENSE)。
