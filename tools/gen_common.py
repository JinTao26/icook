"""线上菜谱生成用的小工具：把 python 结构写成 App 能读的 JSON 分片。"""
import json
import os

OUT = "content/dishes"


def dish(id, name, cuisine, time, active, diff, wash, ing, sea, gear,
         kcal, p, c, f, na, fi, sc, story, prin, steps, photo=None):
    return {
        "id": id, "name": name, "cuisine": cuisine, "time": time, "active": active,
        "diff": diff, "wash": wash, "photo": photo,
        "ing": ing, "sea": sea, "gear": gear,
        "kcal": kcal, "p": p, "c": c, "f": f, "na": na, "fi": fi,
        "scenes": {"daily": [sc[0][0], sc[0][1]], "cut": [sc[1][0], sc[1][1]], "gain": [sc[2][0], sc[2][1]]},
        "story": story, "principles": prin, "steps": steps,
    }


def dump(dishes, filename):
    os.makedirs(OUT, exist_ok=True)
    with open(os.path.join(OUT, filename), "w", encoding="utf-8") as f:
        json.dump(dishes, f, ensure_ascii=False, separators=(",", ":"))
    print(filename, len(dishes))
