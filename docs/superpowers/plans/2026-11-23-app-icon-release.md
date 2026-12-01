# 新应用图标 + Release 打包 实施计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 以「鹿头+币」方案 B 制作 Android 自适应应用图标，并配置签名、产出 release APK。

**Architecture:** 全矢量自适应图标（Adaptive Icon）：背景层纯色深绿，前景层鹿头+币矢量，构图缩放进 66dp 安全圆。签名走本地 keystore + 属性文件（不入库），Gradle 读取后签 release 包。

**Tech Stack:** Android VectorDrawable / adaptive-icon XML、keytool、Gradle（Groovy DSL）。

**Spec:** `docs/superpowers/plans/2026-11-23-app-icon-release.md` 配套设计见对话记录（方案 B，鹿头放大版）。

## Global Constraints

- 品牌色：深绿 `#233E32`、亮黄绿 `#DAF38D`，禁止引入其他主色。
- `minSdk 26`：仅需 `mipmap-anydpi-v26` 自适应图标，不产 PNG。
- 前景构图全部落在安全圆内（108 视口中心 (54,54) 半径 33）。
- keystore 与密码文件不得入库（`.gitignore` 拦截 `keystore/`）。
- 不改应用名、版本号（versionName 0.1.0 / versionCode 1 不动）。
- 本项目当前非 git 仓库：计划中无 commit 步骤，任务以验证步骤收尾。

### Task 1: 图标资源

**Files:**
- Create: `app/src/main/res/values/colors.xml`（`ic_launcher_background` = #233E32）
- Create: `app/src/main/res/drawable/ic_launcher_foreground.xml`（viewport 108，鹿头+币，组变换 translate(10.84,16.33) scale(0.07805)，素材坐标为 1024 设计稿）
- Create: `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml`、`ic_launcher_round.xml`（background=@color/ic_launcher_background，foreground=@drawable/ic_launcher_foreground）
- Delete: `app/src/main/res/drawable/app_icon.xml`（旧图标，切换后无引用）
- Modify: `app/src/main/AndroidManifest.xml`（`android:icon="@mipmap/ic_launcher" android:roundIcon="@mipmap/ic_launcher_round"`）
- Update: `design/icon/preview.html`（B 版鹿头放大后的最终构图存档）

**Interfaces:**
- Produces: `@mipmap/ic_launcher` / `@mipmap/ic_launcher_round`，manifest 引用。

- [ ] **Step 1:** 写入上述资源文件与 manifest 修改
- [ ] **Step 2:** `gradlew.bat assembleDebug` → BUILD SUCCESSFUL
- [ ] **Step 3:** 检查 `app/build/outputs/apk/debug/app-debug.apk` 内含 `res/*/ic_launcher*`

### Task 2: Release 签名配置

**Files:**
- Create: `keystore/release.keystore`（keytool，RSA 2048，validity 10000，alias `healthyforjerkoff`，随机密码）
- Create: `keystore/signing.properties`（storeFile/storePassword/keyAlias/keyPassword）
- Modify: `.gitignore`（追加 `keystore/`）
- Modify: `app/build.gradle`（读 `keystore/signing.properties` → `signingConfigs.release`；`buildTypes.release` 挂签名，`minifyEnabled false`；属性文件缺失时可构建未签名包）

**Interfaces:**
- Produces: `signingConfigs.release` 供 buildTypes.release 引用。

- [ ] **Step 1:** 生成随机密码并执行 keytool 生成 keystore
- [ ] **Step 2:** 写入 signing.properties、.gitignore、build.gradle
- [ ] **Step 3:** `keytool -list -keystore keystore/release.keystore` 能列出 alias（密码正确）

### Task 3: 构建 Release APK

**Files:**
- Output: `app/build/outputs/apk/release/app-release.apk`

- [ ] **Step 1:** `gradlew.bat assembleRelease` → BUILD SUCCESSFUL
- [ ] **Step 2:** 用 build-tools 下 `apksigner.bat verify --print-certs` 验签通过

### Task 4: 文档同步与回归

**Files:**
- Modify: `docs/decisions.md`（追加 D26：图标方案 B + 本地 keystore 签名决定及依据）
- Modify: `README.md` 构建小节（补 release 构建一行：gradlew.bat assembleRelease，产物路径）

- [ ] **Step 1:** 更新两份文档
- [ ] **Step 2:** `powershell -ExecutionPolicy Bypass -File scripts/test.ps1` 全部通过（确认未影响业务核心）

## Review Focus

- 圆形蒙版下硬币是否被裁切（安全圆验证）→ Task 1 构图计算 + preview.html 圆角预览。
- keystore 密码强度与入库风险 → Task 2 随机密码 + `.gitignore` 验证。
- 未带 keystore 的机器上 `assembleRelease` 行为（应产出未签名包而非报错）→ Task 2 的 Gradle 守卫逻辑。
- 旧 `app_icon` 引用残留导致构建失败 → Task 1 删除文件后 assembleDebug 验证。
