#!/usr/bin/env bash
# 云主机编译脚本：/home/user/hcsrc/src/build-cloud.sh
# 默认出「正式签名包」app-release.apk（与手机已装版本同一证书，可覆盖升级）
# 用法：
#   ./build-cloud.sh               # 正式签名包
#   ./build-cloud.sh --unsigned    # 不签名，仅验证能否编译
set -euo pipefail
export JAVA_HOME=/home/user/toolchain/jdk17
export ANDROID_HOME=/home/user/toolchain/android-sdk
export ANDROID_SDK_ROOT=$ANDROID_HOME
export PATH=$JAVA_HOME/bin:$ANDROID_HOME/platform-tools:$PATH
unset HTTP_PROXY HTTPS_PROXY http_proxy https_proxy ALL_PROXY all_proxy
cd "$(dirname "$0")"

UNSIGNED=0
ARGS=()
for a in "$@"; do
  if [ "$a" = "--unsigned" ]; then UNSIGNED=1; else ARGS+=("$a"); fi
done

if [ "$UNSIGNED" = "1" ]; then
  OFFICIAL=false
  echo ">>> 模式：未签名（仅验证编译）"
else
  OFFICIAL=true
  if [ ! -f keystore.properties ] || [ ! -f hellocar.jks ]; then
    echo "!!! 缺少 keystore.properties 或 hellocar.jks，无法正式签名。先 ./build-cloud.sh --unsigned" >&2
    exit 1
  fi
  echo ">>> 模式：正式签名（证书 CN=HelloCar, OU=Cadillac.Club）"
fi

# 4GB 内存机器：限制并行与堆，跳过 lintVital，否则会 OOM 把整机拖死
./gradlew assembleRelease "-Phypercar.officialBuild=$OFFICIAL" "${ARGS[@]:---console=plain}" \
  -x lintVitalRelease -x lintVitalAnalyzeRelease -x lintVitalReportRelease \
  -Dorg.gradle.jvmargs="-Xmx1400m -Dfile.encoding=UTF-8" \
  -Dkotlin.daemon.jvm.options="-Xmx900m" -Pkotlin.daemon.jvmargs="-Xmx900m" \
  --max-workers=2

APK=app/build/outputs/apk/release/app-release.apk
[ -f "$APK" ] || APK=app/build/outputs/apk/release/app-release-unsigned.apk
echo ">>> 产物：$(pwd)/$APK"
JAVA_HOME=$JAVA_HOME "$JAVA_HOME/bin/java" -jar "$ANDROID_HOME/build-tools/35.0.0/lib/apksigner.jar" \
  verify --print-certs "$APK" 2>/dev/null | grep -E "Verifies|certificate DN|certificate SHA-256" || echo "(未签名)"
