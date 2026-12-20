# iCook · 跟着做，不翻车

一个「看家里有什么 → 选一道菜 → 一步一步教到出锅」的 Android 做菜 App。
原生 **Kotlin + Jetpack Compose (Material 3)**，单模块、零后端、离线可用。

## 现在有什么

- **54 道菜 · 18 个菜系**：川 粤 鲁 苏 浙 闽 湘 徽 本帮 东北 西北 云贵 客家 家常 日式 韩式 东南亚 西式。26 道带实拍图，没有图的用排版封面。
- **图鉴**：按菜系 / 时间筛选，看图选菜——不用先知道菜名。
- **有啥**：勾冰箱里的食材、柜子里的调料、厨房里的锅具，实时算「能做 N 道 / 差一样 M 道」，缺什么直接列出来。
- **每步都写「为什么」**：做菜页里，每一步下面直接给「为什么这么做 + 怎么判断做对了」，不用跳走。
- **厨房原理**：24 条原理词条，分「反应 / 火候 / 质地 / 调味」四类（美拉德、焦糖化、蛋白质变性、淀粉糊化、收汁、煸油…）。步骤里能一键展开，也能在「我的 → 厨房原理」里通读。
- **营养与健康推荐度**：每份热量、三大营养素供能比、钠与膳食纤维等级；健康度按 **日常均衡 / 减脂期 / 增肌补能** 三个场景分别给 A–D 和一句理由——同一道红烧肉，减脂期是 D，增重期是 A。
- **分享**：菜谱详情、做完一页都能把整份菜谱分享出去（纯文本，对方不装 App 也能照着做）。
- **检查更新**：App 内直接查 GitHub 最新 Release，有新版给下载入口。

## 安装

到 [Releases](https://github.com/JinTao26/icook/releases/latest) 下载 `app-debug.apk`，允许「安装未知来源应用」后安装（Android 8.0+）。

> 国内直连 GitHub 慢的话用镜像：
> `https://ghproxy.net/https://github.com/JinTao26/icook/releases/latest/download/app-debug.apk`

## 自己加一道菜

1. 图片丢进 `app/src/main/res/drawable-nodpi/`，文件名只用小写字母、数字、下划线。
2. 在 `data/Dishes1.kt`（或 2/3）里照着已有的一道菜加一条 `Dish(...)`。
3. `Dish.cuisine` 用 `data/Library.kt` 里 `Cuisines` 的 id；原理 id 用 `data/Principles.kt` 里的。
4. `./gradlew testDebugUnitTest` —— 单元测试会校验引用、营养比例（p+c+f=100）、步骤数量、场景是否齐全。

## 开发

```bash
export JAVA_HOME=/path/to/jdk17
export ANDROID_HOME=/path/to/android-sdk
./gradlew assembleDebug        # app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest    # 11 个纯 JVM 单测
```

工具链：AGP 8.5.2 · Kotlin 1.9.24 · Compose BOM 2024.06.00 · Gradle 8.7 · JDK 17 · minSdk 26 / targetSdk 34。

## 目录

```
data/Library.kt      食材 / 调料 / 厨具 / 菜系词库
data/Models.kt       数据结构
data/Dishes1|2|3.kt  54 道菜的全部内容
data/Principles.kt   厨房原理词条
data/Logic.kt        匹配、倒计时、筛选
data/Store.kt        SharedPreferences 持久化
ui/                  Compose 页面：图鉴 / 有啥 / 详情 / 跟着做 / 完成 / 原理 / 我的
```

数据全在本地，不收集任何信息；只有点「检查更新」时才联网。

MIT License.
