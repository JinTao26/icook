"""抓一个菜谱网页，抽正文，生成一份「交给模型转成 App 菜谱」的任务包。

为什么不做全自动：菜谱网页的用量、时长、营养值基本都对不上 App 的 schema，
硬转出来是错的数据。这个脚本负责把「脏活」（抓取、去广告、抽正文）做掉，
再把正文 + schema + 可用的 id 清单打包成提示词，模型或人核一遍再落盘。

用法：
    python3 tools/fetch_recipe.py https://www.xiachufang.com/recipe/xxxx/
    python3 tools/fetch_recipe.py https://... --cuisine chuan --id gongbao_jiding

产出：
    content/drafts/<slug>.txt    原文正文
    content/drafts/<slug>.prompt 直接粘给模型的提示词
"""
import argparse
import os
import re
import sys
import urllib.request

LIB = "app/src/main/java/com/jintao/icook/data/Library.kt"
PRIN = "app/src/main/java/com/jintao/icook/data/Principles.kt"
OUT = "content/drafts"


def fetch(url: str) -> str:
    req = urllib.request.Request(url, headers={
        "User-Agent": "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 "
                      "(KHTML, like Gecko) Chrome/122 Safari/537.36"
    })
    with urllib.request.urlopen(req, timeout=20) as r:
        raw = r.read()
    for enc in ("utf-8", "gb18030", "gbk"):
        try:
            return raw.decode(enc)
        except UnicodeDecodeError:
            continue
    return raw.decode("utf-8", "ignore")


def text_of(html: str) -> str:
    html = re.sub(r"(?is)<(script|style|nav|footer|header|aside)[^>]*>.*?</\1>", " ", html)
    html = re.sub(r"(?is)<br\s*/?>|</p>|</div>|</li>", "\n", html)
    html = re.sub(r"(?s)<[^>]+>", " ", html)
    html = html.replace("&nbsp;", " ").replace("&amp;", "&").replace("&quot;", '"')
    html = re.sub(r"[ \t\u3000]+", " ", html)
    lines = [l.strip() for l in html.splitlines()]
    lines = [l for l in lines if len(l) >= 2]
    return "\n".join(lines)


def ids_from(path: str, pattern: str) -> list:
    src = open(path, encoding="utf-8").read()
    return sorted(set(re.findall(pattern, src)))


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("url")
    ap.add_argument("--cuisine", default="", help="目标菜系 id，比如 chuan")
    ap.add_argument("--id", dest="dish_id", default="", help="目标菜品 id，比如 gongbao_jiding")
    args = ap.parse_args()

    html = fetch(args.url)
    body = text_of(html)
    if len(body) < 200:
        print("正文太短，可能是需要登录或纯前端渲染的页面。", file=sys.stderr)
        sys.exit(1)

    os.makedirs(OUT, exist_ok=True)
    slug = re.sub(r"[^a-z0-9]+", "-", args.dish_id or args.url.split("//")[-1])[:60].strip("-")
    open(f"{OUT}/{slug}.txt", "w", encoding="utf-8").write(body)

    ing = ids_from(LIB, r'PantryItem\("([a-z_0-9]+)"')
    sea = ids_from(LIB, r'Seasoning\("([a-z_0-9]+)"')
    gear = ids_from(LIB, r'Gear\("([a-z_0-9]+)"')
    pri = ids_from(PRIN, r'Principle\("([a-z_0-9]+)"')

    prompt = f"""把下面这篇菜谱改写成 iCook 的 JSON。只输出 JSON 数组，一个元素（除非我给你多道菜）。

硬性要求：
- id: {args.dish_id or "自拟，小写下划线，别和已有重复"}
- cuisine: {args.cuisine or "从 chuan yue lu su zhe min xiang hui benbang dongbei xibei yungui kejia jiachang ri han dny xishi 里选一个"}
- ing / sea 的 id 只能从下面清单里选，用量写中文（如 "200 克"、"1 大勺"）
- gear 只能从厨具清单里选
- principles 只能从原理清单里选，1~3 个
- p+c+f 必须等于 100，按每份估
- na / fi 取 1~3
- scenes 三个场景各给 A/B/C/D 和一句人话理由
- story 三段：菜名、出处·年代、两三句来历
- steps 3~6 步，每步 [标题, 做法, 为什么/怎么判断, 计时秒或 null, 原理 id 或 ""]
- 所有文字用中文，具体、不空话

食材 id：
{", ".join(ing)}

调料 id：
{", ".join(sea)}

厨具 id：
{", ".join(gear)}

原理 id：
{", ".join(pri)}

schema 示例见 content/README.md。

原文正文：
---
{body[:6000]}
---
"""
    open(f"{OUT}/{slug}.prompt", "w", encoding="utf-8").write(prompt)
    print("正文：", f"{OUT}/{slug}.txt", f"({len(body)} 字)")
    print("提示词：", f"{OUT}/{slug}.prompt")
    print("把它交给模型，产出 JSON 后放进 content/dishes/ ，再跑 tools/validate_content.py。")


if __name__ == "__main__":
    main()
