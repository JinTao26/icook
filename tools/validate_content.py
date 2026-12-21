"""校验 content/ 里的菜谱：id 唯一、引用的食材/调料/厨具/原理/菜系都存在、营养比例自洽。"""
import json
import glob
import re
import sys

LIB = "app/src/main/java/com/jintao/icook/data/Library.kt"
PRIN = "app/src/main/java/com/jintao/icook/data/Principles.kt"

src = open(LIB, encoding="utf-8").read()
ING = set(re.findall(r'PantryItem\("([a-z_0-9]+)"', src))
SEA = set(re.findall(r'Seasoning\("([a-z_0-9]+)"', src))
GEAR = set(re.findall(r'Gear\("([a-z_0-9]+)"', src))
CUI = set(re.findall(r'Cuisine\(\s*"([a-z]+)"', src))
PRI = set(re.findall(r'Principle\(\s*"([a-z_0-9]+)"', open(PRIN, encoding="utf-8").read()))

errs = []
ids = set()
total = 0
files = sorted(glob.glob("content/dishes/*.json"))
for f in files:
    try:
        dishes = json.load(open(f, encoding="utf-8"))
    except Exception as e:
        errs.append("%s: JSON 解析失败 %s" % (f, e))
        continue
    for d in dishes:
        total += 1
        i = d.get("id", "?")
        if i in ids:
            errs.append("%s: id 重复" % i)
        ids.add(i)
        if d.get("cuisine") not in CUI:
            errs.append("%s: 菜系 %s 不存在" % (i, d.get("cuisine")))
        for x in d.get("ing", []):
            if x[0] not in ING:
                errs.append("%s: 食材 %s 不在库" % (i, x[0]))
        for x in d.get("sea", []):
            if x[0] not in SEA:
                errs.append("%s: 调料 %s 不在库" % (i, x[0]))
        for x in d.get("gear", []):
            if x not in GEAR:
                errs.append("%s: 厨具 %s 不在库" % (i, x))
        for x in d.get("principles", []):
            if x not in PRI:
                errs.append("%s: 原理 %s 不在库" % (i, x))
        p, c, ff = d.get("p", 0), d.get("c", 0), d.get("f", 0)
        if p + c + ff != 100:
            errs.append("%s: p+c+f=%d，应为 100" % (i, p + c + ff))
        if not 1 <= d.get("na", 0) <= 3:
            errs.append("%s: 钠等级应在 1..3" % i)
        if not 1 <= d.get("fi", 0) <= 3:
            errs.append("%s: 纤维等级应在 1..3" % i)
        if len(d.get("steps", [])) < 3:
            errs.append("%s: 步骤少于 3" % i)
        if len(d.get("story", [])) != 3:
            errs.append("%s: 来历应为 3 段" % i)
        if not d.get("principles"):
            errs.append("%s: 没挂原理" % i)

print("菜谱 %d 道，文件 %d 个" % (total, len(files)))
if errs:
    print("发现 %d 个问题：" % len(errs))
    for e in errs[:60]:
        print(" -", e)
    sys.exit(1)
print("全部通过")
