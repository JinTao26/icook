"""把菜谱分片改动后的新版本号写进 content/index.json。

用法：
    python3 tools/bump_content.py            # 用时间戳生成版本号
    python3 tools/bump_content.py 2026.12.25-160
"""
import json
import subprocess
import sys
import time
from datetime import datetime

IDX = "content/index.json"


def main():
    idx = json.load(open(IDX, encoding="utf-8"))
    if len(sys.argv) > 1:
        version = sys.argv[1]
    else:
        n = subprocess.run(
            "cat content/dishes/*.json | grep -o '\"id\":' | wc -l",
            shell=True, capture_output=True, text=True).stdout.strip()
        version = datetime.now().strftime("%Y.%m.%d-%H%M") + "-" + n
    idx["version"] = version
    json.dump(idx, open(IDX, "w", encoding="utf-8"), ensure_ascii=False, indent=2)
    print("version ->", version)


if __name__ == "__main__":
    main()
