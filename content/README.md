# 线上菜谱库

App 里的「线上菜谱」全部从这个目录拉，**加菜不用发版**。

```
content/
├── index.json          # 版本号 + 分片清单，App 先读它
├── dishes/<菜系>_N.json # 每个分片是一个数组，一道菜一个对象
├── photos.json         # 菜谱 id → 图片路径；内置菜没自带图的也靠它补图
├── img/<菜名>.jpg       # 图片（640×640），CDN 直出
└── README.md
```

App 拉取的源（依次尝试，任一成功即用）：

1. `https://cdn.jsdelivr.net/gh/JinTao26/icook@main/content/`
2. `https://ghproxy.net/https://raw.githubusercontent.com/JinTao26/icook/main/content/`
3. `https://raw.githubusercontent.com/JinTao26/icook/main/content/`

## 一道菜长什么样

```json
{
  "id": "yuxiang_rousi",
  "name": "鱼香肉丝",
  "cuisine": "chuan",
  "time": 25,
  "active": 20,
  "diff": "中等",
  "wash": "洗 1 个锅",
  "photo": "img/yuxiang_rousi.jpg",
  "ing": [["liji_rou", "200 克"], ["muer", "一小把"]],
  "sea": [["doubanjiang", "1 大勺"], ["tang", "1 大勺"]],
  "gear": ["wok", "dao", "zhanban", "changuo"],
  "kcal": 420, "p": 24, "c": 20, "f": 56,
  "na": 3, "fi": 2,
  "scenes": {
    "daily": ["B", "为什么这个场景推荐 / 不推荐，一句人话"],
    "cut":   ["B", "减脂期怎么改"],
    "gain":  ["A", "练后吃合适吗"]
  },
  "story": ["菜名", "出处·年代", "两三句来历"],
  "principles": ["meilade", "dianfen_huhua"],
  "steps": [
    ["步骤标题", "具体怎么做", "为什么这么做 / 怎么判断做到了", 120, "meilade"]
  ]
}
```

字段说明：

| 字段 | 说明 |
| --- | --- |
| `id` | 全局唯一，一旦发布就别改（用户收藏和历史记录认这个） |
| `cuisine` | 必须是 18 个菜系之一：`chuan yue lu su zhe min xiang hui benbang dongbei xibei yungui kejia jiachang ri han dny xishi` |
| `time` / `active` | 总时长 / 手上要动手的时间，分钟 |
| `ing` / `sea` | 食材、调料的 `[id, 用量]`，id 必须能在 `Library.kt` 的 `Pantry` / `Seasonings` 里找到 |
| `gear` | 厨具 id，必须在 `Gears` 里 |
| `p` `c` `f` | 三大营养素占比，**加起来必须 100** |
| `na` / `fi` | 钠、纤维等级 1~3，用于健康推荐度 |
| `scenes` | 三个场景的推荐度（`A`/`B`/`C`/`D`）+ 一句理由 |
| `principles` | 挂哪些厨房原理，id 必须在 `Principles.kt` 里 |
| `steps` | 每步 `[标题, 做法, 为什么, 计时秒或 null, 原理 id 或 ""]`，至少 3 步 |

## 加菜的三种方式

**1. 手写 / AI 生成后校验（推荐）**

```bash
python3 tools/validate_content.py     # 先校验：id、引用、比例、步数
python3 tools/bump_content.py         # 改 index.json 的 version，App 才会重新拉
git add content && git commit -m "content: 新增 XX 道" && git push
```

**2. 抓网上的教程，转成这个格式**

```bash
python3 tools/fetch_recipe.py <网址>
```

脚本会把网页正文抽成纯文本，喂给模型按上面的 schema 产出 JSON 草稿，落到
`content/drafts/`。**草稿必须人工/AI 再核一遍**（用量、时长、营养比例），
校验通过再挪进 `dishes/`。

**3. 图片**

丢一张 640×640 的 jpg 到 `content/img/<id>.jpg`，再在 `photos.json` 里加一行
`"id": "img/<id>.jpg"`（或者在菜的 `photo` 字段里写同一条路径）。
`photos.json` 是全局图库索引，内置菜和线上菜都查它；没图的菜会退回菜系配色封面。

## 规矩

- 只加不改：线上菜覆盖内置菜时按 `id` 覆盖，别去动内置那 54 道的 id。
- 每次推 `main` 后 jsDelivr 有几分钟缓存，App 里点「同步线上菜谱」重试即可。
- 营养数据按**每份**估，别按一锅；`p+c+f` 允许估得粗，但必须等于 100。
