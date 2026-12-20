# 今晚吃什么 · what-to-cook

一个「看家里有什么、按时间挑菜、一步一步教到不翻车」的 Android 做菜 App。
原生 **Kotlin + Jetpack Compose (Material 3)**，单模块、零后端、完全离线。

## 能做什么

- **图鉴**：图片流选菜，按菜系 / 时间筛选；用「口感 / 看图」代替背菜名。
- **我有什么**：勾选现有食材与厨具，实时算出「能做 N 道 / 差 1 样 M 道」，并列出还缺什么。
- **营养与健康推荐度**：每道菜标注每份热量、三大营养素供能比（三个圆环）、钠与膳食纤维等级；健康推荐度分 **日常均衡 / 减脂期 / 增肌补能** 三个视角分别评级（A–D）并给出一句理由。
- **跟着做**：每步都有「判断标准」，关键步骤带一键倒计时，步骤里的技法词（焯水、炒糖色…）可直接点开知识卡。
- **学一学**：菜系 / 技法 / 食材 / 原理四类词条 + 小测验；做题、点词条、做完一道菜都会累计进度。
- **我的**：认识了多少词条、做完多少道菜、答对多少题，以及做过的菜。

所有进度（勾选的食材、厨具、收藏、已认识词条、做过的菜、答题数）都存在本地 SharedPreferences，卸载才会清空。App 不申请任何权限、不联网。

## 安装

到仓库的 **Releases** 页面下载最新的 `app-debug.apk`，在手机上允许「安装未知来源应用」后安装即可（minSdk 26 / Android 8.0+）。

## 开发

```bash
export JAVA_HOME=/path/to/jdk17
export ANDROID_HOME=/path/to/android-sdk
./gradlew assembleDebug        # 产物：app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest    # 纯 JVM 单测：校验内置菜谱 / 词条 / 筛选逻辑自洽
```

工具链：AGP 8.5.2 · Kotlin 1.9.24 · Compose BOM 2024.06.00 · Gradle 8.7 · JDK 17。

`.github/workflows/android.yml` 会在 push 时自动跑测试并打包 APK（产物在 Actions 的 Artifacts 里）；推送 `v*` 标签会自动创建一个 GitHub Release 并附上 APK。

## 目录

```
app/src/main/java/com/jintao/what2cook/
├── MainActivity.kt
├── data/
│   ├── Models.kt      数据模型
│   ├── SeedData.kt    ★ 全部内容：食材、8 道菜、12 个词条、测验题
│   ├── Logic.kt       筛选 / 食材匹配排序 / 计时格式化（纯函数，可单测）
│   └── Store.kt       SharedPreferences 持久化
└── ui/
    ├── App.kt         页面栈、底部导航、底部弹出层（知识卡 / 来历 / 评分说明）
    ├── AppState.kt    全局状态与动作
    ├── Theme.kt       配色与字体
    ├── Components.kt  通用组件
    ├── HomeScreen.kt / PantryScreen.kt / DetailScreen.kt
    └── CookScreen.kt / DoneScreen.kt / LearnScreen.kt / MeScreen.kt
app/src/main/res/drawable-nodpi/   菜品图片（640×640 jpg）
```

## 想加一道菜 / 一个词条

只需要改 `data/SeedData.kt`，不用动 UI：

1. **加词条**：在 `KNOWLEDGE` 里加一条 `Knowledge(id, 分类, 标题, 副标题, 正文, 一句口诀)`，并把 id 加进 `K_ORDER`；分类只能是 `SeedData.CATS` 里的四项。
2. **加食材**：在 `ING` 里加一条，id 用小写英文。
3. **加菜**：
   - 把菜品图放到 `app/src/main/res/drawable-nodpi/xxx.jpg`（文件名只能是小写字母、数字、下划线）；
   - 在 `DISHES` 里加一个 `Dish(...)`：营养数据的 `p + c + f` 必须等于 100，`sodium` / `fiber` 取 1–3，`scenes` 必须包含 `daily` / `cut` / `gain`，`learn` 和 `steps[].term` 引用的词条 id 必须存在。
4. 跑 `./gradlew testDebugUnitTest`，`SeedDataTest` 会帮你把这些引用和约束全部校验一遍。

## 更新功能时可以往哪走

- [ ] 做菜时多菜并行时间轴（一荤一素一汤同时出锅）
- [ ] 采购清单：把多道菜缺的食材合并成一张超市清单
- [ ] 冰箱库存与保质期：买了什么、哪些快坏了优先推荐
- [ ] 我做砸了：常见失败（太咸 / 糊锅 / 肉柴）的补救卡
- [ ] 语音播报下一步；屏幕常亮
- [ ] 菜谱数据改为可在线更新的 json（目前内置在 SeedData）
- [ ] 更多菜系 / 设备档位（空气炸锅、微波炉、无灶台）

## 说明

- 内置 8 道菜、12 个词条是**示例内容**，热量、营养素供能比和健康评级均为估算值，不构成医疗或营养建议。
- 当前版本为 Debug 签名构建，适合自用与测试；上架前需要配置自己的 release keystore。

## License

[MIT](LICENSE)