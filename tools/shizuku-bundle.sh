#!/usr/bin/env bash
# 把 Shizuku 官方最新正式版同步进 assets（HelloCar 内置安装包）。
#
#   ./tools/shizuku-bundle.sh          检查并更新
#   ./tools/shizuku-bundle.sh --check  只检查，不改文件
#
# 输出约定：
#   SHIZUKU_UP_TO_DATE <tag>              内置已是最新，不需要动
#   SHIZUKU_BUNDLED <old> -> <new>        已更新，需要重新编译发版
#   SHIZUKU_CHECK_FAILED <reason>         查询/下载/校验失败，未改动任何文件
#
# 只认 RikkaApps/Shizuku 的正式 release（prerelease 跳过），资产名 *-release.apk。
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
ASSET_DIR="$ROOT/app/src/main/assets/shizuku"
META="$ASSET_DIR/version.txt"
APK="$ASSET_DIR/shizuku.apk"
LICENSE="$ROOT/app/src/main/assets/licenses/shizuku.txt"
CHECK_ONLY=false
[[ "${1:-}" == "--check" ]] && CHECK_ONLY=true

log() { echo "$*" >&2; }
fail() { echo "SHIZUKU_CHECK_FAILED $*"; exit 1; }

TOKEN=""
[[ -s /home/user/.gh_token ]] && TOKEN="$(cat /home/user/.gh_token)"

api() {
    if [[ -n "$TOKEN" ]]; then
        curl -sSL --max-time 60 -H "Authorization: Bearer $TOKEN" -H "Accept: application/vnd.github+json" "$1"
    else
        curl -sSL --max-time 60 -H "Accept: application/vnd.github+json" "$1"
    fi
}

TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT

# 先取正式 latest；API 限流时退到 releases/latest 的重定向解析。
api https://api.github.com/repos/RikkaApps/Shizuku/releases/latest > "$TMP/release.json" || true
if ! grep -q '"tag_name"' "$TMP/release.json"; then
    fail "GitHub API 不可用（可能限流）：$(head -c 120 "$TMP/release.json")"
fi

read -r TAG URL SIZE < <(python3 - "$TMP/release.json" <<'PY'
import json, sys
with open(sys.argv[1], encoding="utf-8") as f:
    d = json.load(f)
assets = [a for a in d.get("assets", []) if a["name"].endswith("-release.apk")]
if not assets or d.get("prerelease"):
    print("NONE NONE 0")
else:
    a = assets[0]
    print(d["tag_name"], a["browser_download_url"], a["size"])
PY
)
[[ "$TAG" == "NONE" ]] && fail "最新 release 没有正式 APK 资产"

current_tag=""
current_code=""
if [[ -f "$META" ]]; then
    current_tag="$(sed -n 's/^tag=//p' "$META")"
    current_code="$(sed -n 's/^versionCode=//p' "$META")"
fi

if [[ "$current_tag" == "$TAG" ]]; then
    echo "SHIZUKU_UP_TO_DATE $TAG"
    exit 0
fi
log "内置 $current_tag -> 上游 $TAG（$SIZE B）"
$CHECK_ONLY && { echo "SHIZUKU_BUNDLED ${current_tag:-none} -> $TAG"; exit 0; }


# 国内直连 GitHub 有时很慢，失败就走镜像重试一次。
if ! curl -sSL --max-time 300 -o "$TMP/shizuku.apk" "$URL"; then
    log "直连失败，改走 gh-proxy"
    curl -sSL --max-time 300 -o "$TMP/shizuku.apk" "https://gh-proxy.com/$URL" \
        || fail "下载 APK 失败"
fi
[[ "$(stat -c%s "$TMP/shizuku.apk")" == "$SIZE" ]] || fail "下载体积不符：$(stat -c%s "$TMP/shizuku.apk") != $SIZE"

# 校验包身份：包名、versionName/versionCode、签名 CN=Rikka。
SDK="${ANDROID_SDK_ROOT:-/home/user/toolchain/android-sdk}"
AAPT="$(ls "$SDK"/build-tools/*/aapt2 2>/dev/null | tail -1)"
APKSIGNER="$(ls "$SDK"/build-tools/*/apksigner 2>/dev/null | tail -1)"
[[ -x "$AAPT" && -x "$APKSIGNER" ]] || fail "找不到 aapt2/apksigner（ANDROID_SDK_ROOT=$SDK）"

badging="$("$AAPT" dump badging "$TMP/shizuku.apk")"
grep -q "package: name='moe.shizuku.privileged.api'" <<<"$badging" || fail "包名不是 Shizuku 官方包"
vname="$(sed -n "s/.*versionName='\([^']*\)'.*/\1/p" <<<"$badging" | head -1)"
vcode="$(sed -n "s/.*versionCode='\([^']*\)'.*/\1/p" <<<"$badging" | head -1)"
[[ -n "$vname" && -n "$vcode" ]] || fail "读不到 versionName/versionCode"

signer="$("$APKSIGNER" verify --print-certs "$TMP/shizuku.apk" | sed -n 's/.*certificate DN: //p' | head -1)"
[[ "$signer" == "CN=Rikka" ]] || fail "签名不是 Rikka 官方：$signer"

sha="$(sha256sum "$TMP/shizuku.apk" | cut -d' ' -f1)"

mkdir -p "$ASSET_DIR"
cp "$TMP/shizuku.apk" "$APK"
cat > "$META" <<EOF
tag=$TAG
versionName=$vname
versionCode=$vcode
size=$SIZE
sha256=$sha
EOF

# 许可证随包走（Apache-2.0 原样再分发要求保留声明）。
curl -sSL --max-time 60 -o "$LICENSE" https://raw.githubusercontent.com/RikkaApps/Shizuku/master/LICENSE || log "LICENSE 更新失败（保留旧文件）"

log "已更新 $APK（$SIZE B, sha256=$sha, versionName=$vname）"
echo "SHIZUKU_BUNDLED ${current_tag:-none} -> $TAG"
