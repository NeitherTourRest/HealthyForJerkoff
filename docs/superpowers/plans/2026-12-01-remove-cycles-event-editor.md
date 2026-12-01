# 取消周期与事件编辑器 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 删除周期机制，提供立即生效、分字段输入的健康事件管理界面，并生成 0.2.0 release APK。

**Architecture:** `Engine` 改为单一长期配置，新增事件 CRUD 和最近 28 日表现统计；`MainActivity` 用“设置”页替换“周期”页。序列化保持 `serialVersionUID`，打卡查询同时识别旧、新键格式以兼容已有存档。

**Tech Stack:** Java 17、Android 原生 View、Java Serialization、Gradle/Android SDK 35。

**Spec:** `docs/superpowers/specs/2026-12-01-remove-cycles-event-editor-design.md`

## Global Constraints

- 不再显示或执行周期、换期、下期草稿、周期天数。
- 事件新增弹窗必须分别输入名称和奖励币数。
- 配置修改立即生效，至少保留一个健康事件。
- 旧打卡键 `周期|日期|事件` 继续被识别。
- 保留钱包、贷款、定期、称号与现有签名配置。

## Review Focus

- 旧存档当天已打卡事件不能因键格式变化重复领奖。
- 重命名当天已打卡事件后仍显示已完成。
- 删除最后一个事件必须拒绝。
- 跨日结算不得重复加入每日完成率。
- 设置页及玩法说明不得残留用户可见的周期文案。

---

### Task 1: 长期配置与事件 CRUD

**Files:**
- Modify: `tests/EngineTest.java`
- Modify: `app/src/main/java/org/healthyforjerkoff/Engine.java`

**Interfaces:**
- Produces: `updateConfig(int, boolean, int, int)`, `addHabit(String,int)`, `updateHabit(String,String,int,LocalDate)`, `removeHabit(String)`.

- [x] 扩充核心测试：直接配置生效、事件增改删、重复名/最后一项拒绝、旧键兼容、重命名完成状态、跨日表现只结算一次。
- [x] 运行 `scripts/test.ps1`，确认新增测试先失败。
- [x] 移除周期推进与草稿 API，加入长期配置、事件 CRUD、新旧打卡键兼容和最近 28 日完成率。
- [x] 运行 `scripts/test.ps1`，全部通过。

### Task 2: 设置页与分字段事件弹窗

**Files:**
- Modify: `app/src/main/java/org/healthyforjerkoff/MainActivity.java`
- Modify: `app/build.gradle`

**Interfaces:**
- Consumes: Task 1 的配置与事件 CRUD。
- Produces: “设置”底栏、事件列表、“＋ 添加事件”弹窗、编辑/删除、通用设置弹窗。

- [x] 将“周期”导航和页面替换为“设置”。
- [x] 实现事件列表及独立名称/币数输入的新增、编辑弹窗和删除确认。
- [x] 实现立即生效的消费与银行参数设置，更新玩法说明。
- [x] 将版本更新为 versionCode 2 / versionName 0.2.0。
- [x] 运行 `gradlew.bat lintDebug assembleDebug`，确认构建和静态检查通过。

### Task 3: 文档、回归与 release

**Files:**
- Modify: `README.md`
- Modify: `docs/product.md`
- Modify: `docs/frontend.md`
- Modify: `docs/cycles.md`
- Modify: `docs/development.md`
- Modify: `docs/acceptance.md`
- Modify: `docs/decisions.md`

- [x] 同步产品规则、导航、验收说明与 D27，移除当前规则中的周期描述。
- [x] 运行核心测试与 debug 构建回归。
- [x] 运行 `gradlew.bat assembleRelease`。
- [x] 用 `apksigner verify` 验证 `app/build/outputs/apk/release/app-release.apk`。
