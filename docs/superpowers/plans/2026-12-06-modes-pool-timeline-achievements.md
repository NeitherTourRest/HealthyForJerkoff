# 模式、事件池、健康日历与成就 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 实现模式与事件池、健康日历热力图、距上次 🦌 统计和九项成就系统，产出 0.5.0 release。

**Architecture:** `Engine` 增加 Mode 列表、habitPool、created/purchaseDays/fullDays 与成就派生方法，旧存档在 `readObject` 回填；`MainActivity` 重构设置页并新增健康日历、成就页。

**Tech Stack:** Java 17、Android 原生 View、Java Serialization、Gradle/Android SDK 35。

**Spec:** `docs/superpowers/specs/2026-12-06-modes-pool-timeline-achievements-design.md`

## Global Constraints

- 模式只影响经济设置；事件池与启用事件独立。
- 阈值按 ≥7/≥30/≥90 与连续天数；同链只保留最高阶。
- 旧存档读取不丢事件与数据；`serialVersionUID` 保持 1。
- 版本 0.5.0 / versionCode 6；测试、lint、签名 release 全部通过。

## Review Focus

- 旧存档迁移：事件池、安装日、购买日、全勤日回填；统计不重复累计。
- 模式切换不改变事件；自定义模式删除保护；内置模式不可删。
- 事件池停用/删除至少保留一个启用事件；重命名迁移当天打卡状态。
- 成就阶梯继承、暂时失效、连续段在「今天未完成/未购买」时的判定。
- 健康日历的月份偏移、健康指数计算与点击日期的事件明细；距上次 🦌 的从未分支。
- 所有交互控件触控目标 ≥48dp。

---

### Task 1: 数据模型与迁移

**Files:** `tests/EngineTest.java`, `app/src/main/java/org/healthyforjerkoff/Engine.java`

- [ ] 测试：事件池增改停用删除；模式应用/保存/删除/保护；购买日期、安装日、全勤日回填。
- [ ] `scripts/test.ps1` 确认失败。
- [ ] 实现字段、CRUD、迁移回填。
- [ ] `scripts/test.ps1` 通过。

### Task 2: 成就与统计派生

**Files:** `tests/EngineTest.java`, `Engine.java`

- [ ] 测试：距上次 🦌 从未/正常；连续全勤 7/30；戒🦌 7/30/90；购买连续 3/7/30；阶梯互斥；导哥永久。
- [ ] 运行测试确认失败。
- [ ] 实现 fullDays/purchaseDays 维护与 `currentAchievements`、进度方法。
- [ ] 测试通过。

### Task 3: 界面重构

**Files:** `MainActivity.java`

- [ ] 设置页：模式、事件池、经济设置。
- [ ] 我的页：8 项统计、成就区、健康日历入口。
- [ ] 成就页与健康日历页。
- [ ] 构建/lint 通过。

### Task 4: 文档、版本与发布

**Files:** `app/build.gradle`, docs, README

- [ ] 文档与 D31/D32，版本 0.5.0。
- [ ] 回归测试、lint、debug/release 构建、apksigner。
- [ ] 提交、推送、CI。
