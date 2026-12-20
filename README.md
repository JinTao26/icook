# 爱厨 iCook

把「今晚吃什么」变成「这道菜为什么这么做」。

一个纯离线的 Android 菜谱 App：按你家冰箱里有的食材和锅具找菜，每道菜给出营养构成与健康推荐度，做的时候每个关键步骤都会解释背后的厨房原理。

## 现在有什么（v0.2.0）

- **18 个菜系 / 54 道菜**：川、粤、鲁、苏、浙、闽、湘、徽、京、沪、东北、西北、云贵、客家、清真、东南亚、日韩、西式。每道菜都标了地区、一句话风格和「这道菜是怎么来的」小故事，做菜的同时顺带认识菜系。
- **有啥就能做啥**：食材（60+ 种，按冰箱分区）、调料、厨具三栏勾选，立刻算出「现在就能做」「差一样」的菜；厨具缺失会明确告诉你缺哪个。
- **营养看得见**：一人份的蛋白质 / 碳水 / 脂肪供能比圆环、热量、钠与膳食纤维等级。
- **健康推荐度**：按「日常均衡 / 减脂期 / 增肌补能」三种吃法分别给 A–D 和理由，而不是一个笼统的评分。
- **跟着做**：逐步推进，带计时器和「怎么判断这一步做到了」的提示，一屏一步。
- **厨房原理**：24 条「知其所以然」（美拉德、糊化、蛋白质变性、油温、盐的作用……），挂在相关步骤上，做的时候点开就能看，不再单开一个学习 Tab。
- **分享与更新**：可以把一道菜的完整做法当文字卡片分享出去（对方没装 App 也能照着做）；「我的」里能检查 GitHub 上的新版本，只在你点的时候联网。
- 不联网、不注册、不收集数据，所有记录存在本机。

## 安装

到 [Releases](https://github.com/JinTao26/icook/releases) 下载最新的 `app-debug.apk` 直接安装（Android 8.0 及以上）。

## 自己编译

```bash
export JAVA_HOME=/path/to/jdk17
export ANDROID_HOME=/path/to/android-sdk
./gradlew assembleDebug        # 产物：app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest    # 数据体检：菜系/食材/调料/厨具/原理引用、营养和=100、版本号比较…
```

Kotlin + Jetpack Compose (Material 3)，单模块、零后端。工具链：AGP 8.5.2 · Kotlin 1.9.24 · Compose BOM 2024.06.00 · Gradle 8.7 · JDK 17。

## 目录

```
app/src/main/java/com/jintao/icook/
├── MainActivity.kt
├── data/          内容与逻辑，全是纯 Kotlin 数据
│   ├── Models.kt      Cuisine / Dish / Step / Principle / Amount…
│   ├── Library.kt     食材库、调料库、厨具库、菜系
│   ├── Principles.kt  厨房原理词条
│   ├── Dishes1-3.kt   54 道菜（按地域分组）
│   ├── SeedData.kt    唯一内容入口
│   ├── Logic.kt       食材匹配与筛选
│   └── Store.kt       SharedPreferences 持久化
└── ui/            三个主页面 + 做菜流程 + 弹层
```

## 加一道菜

在 `Dishes1/2/3.kt` 里加一条 `Dish(...)`；有实拍图就丢进 `app/src/main/res/drawable-nodpi/` 并把 `res` 指过去，没有图会自动用菜系主色的排版封面。跑一次 `testDebugUnitTest`，引用了不存在的食材、或三大营养素之和不等于 100，会直接报错。

## 路线

- 菜谱继续扩：每个菜系至少 8 道，先把家常菜补齐
- 图片：目前 31 张实拍，其余是排版封面，慢慢补
- 购物清单：从「差的几样」一键生成
- 计时器后台常驻、步骤语音播报
