# 我的统计与界面美化 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 为「我的」增加累计统计与历史回填，统一界面视觉，底栏改为 3 项并把设置收进「我的」。

**Architecture:** `Engine` 增加 5 个统计计数与账本回填迁移；`MainActivity` 重写视图辅助层（色板、卡片、按钮、底栏、进度条）并重排「我的」「设置」「今日」等页面。

**Tech Stack:** Java 17、Android 原生 View、Java Serialization、Gradle/Android SDK 35。

**Spec:** `docs/superpowers/specs/2026-12-02-profile-stats-ui-design.md`

## Global Constraints

- 不改贷款/定期/称号业务规则；不引入新依赖。
- 旧存档账本只回填一次（`statsVersion`）。
- 底栏固定 今日 / 钱包 / 我的；设置只能从「我的」进入。
- 版本 0.3.0 / versionCode 3。
- 现有核心测试保持通过。

## Review Focus

- 旧账本回填不得把放款、定期本金误算成赚取。
- 统计在部分还款、结清、多笔贷款下利息累计正确。
- 子页（账单/贷款/设置/玩法说明）底栏高亮正确。
- 今日进度在 0 个和全部完成时不出现宽度异常。
- 版本升级不破坏旧存档读取。

---

### Task 1: 统计计数与历史回填

**Files:**
- Modify: `tests/EngineTest.java`
- Modify: `app/src/main/java/org/healthyforjerkoff/Engine.java`

**Interfaces:**
- Produces: `purchases`, `earned`, `spent`, `borrowed`, `interestPaid` 公共字段；`statsVersion`。

- [ ] 新增测试：打卡/购买/借贷/还款后计数正确；手工账本 + `statsVersion=0` 序列化往返后回填正确；放款与定期到期不计入赚取。
- [ ] 运行 `scripts/test.ps1` 确认新测试失败。
- [ ] 实现计数累加与 `readObject` 回填。
- [ ] 运行 `scripts/test.ps1` 全部通过。

### Task 2: 界面重写

**Files:**
- Modify: `app/src/main/java/org/healthyforjerkoff/MainActivity.java`

**Interfaces:**
- Consumes: Task 1 的统计数据。
- Produces: 3 项底栏、我的统计页、设置子页、今日进度条、统一按钮/卡片样式。

- [ ] 重写色板、卡片、按钮、底栏、进度条等辅助组件。
- [ ] 重排「今日」「钱包」「账单」「贷款」「设置」「我的」「玩法说明」。
- [ ] 我的页加入统计网格与设置入口；设置页加返回。
- [ ] 运行 `gradlew.bat lintDebug assembleDebug`，构建通过。

### Task 3: 文档、版本与 release

**Files:**
- Modify: `app/build.gradle`、`README.md`、`docs/product.md`、`docs/frontend.md`、`docs/development.md`、`docs/acceptance.md`、`docs/decisions.md`

- [ ] 更新文档与 D28，版本升为 0.3.0。
- [ ] 回归核心测试、lint、debug/release 构建。
- [ ] `apksigner verify` 验证 `app-release.apk`，提交并推送。
