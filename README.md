# HelloCar

Android 手机通过无线 CarPlay 把画面投到车机上的自用版本。
界面、品牌与图标按自有设计体系重绘，连接与投屏功能与上游保持一致。

- 作者：凯迪小拉克
- 抖音号：Cadillac.Club
- 版本：1.0.0.33（versionCode 10841）
- 平台：Android 12+（minSdk 31），arm64-v8a

## 特性

- 应用名 / 桌面标签：HelloCar
- 默认车机档案：凯迪拉克 Cadillac 通用（档案列表里排第一，升级后自动切换一次）
- 配色体系：石墨·靛蓝，深色 #0B0C0F 底 / #6D8CFF 主色，浅色 #F6F7F9 底 / #2F5BFF 主色
- 字体：标题用系统无衬线 + 负字距，等宽体只保留给指标与日志
- 顶部品牌条：强调色竖条 + 无衬线字标 + 胶囊状态标签
- 渐变与玻璃：低饱和单向斜切渐变，玻璃圆角 22–24dp，描边统一走 outline 语义色
- 应用图标：浅灰渐变底 + 石墨色车形剪影 + 底部一道品牌蓝线，含自适应与单色层
- 关于页：作者 凯迪小拉克 / 抖音号 Cadillac.Club / github.com/wudaokun888-source/HelloCar
- 更新检查、车机档案源、问题反馈：全部指向本仓库
- 签名：自有 keystore（CN=HelloCar）

包名 `io.github.hypercar` 与 Rust 核心的 JNI 回调名保持不变，仅作内部标识，不影响对外品牌。

## 界面重绘范围

- `ui/theme/Color.kt`：重写 `AppPalette`（15 个语义色）与全部兼容别名 getter，深/浅各一套。
- `ui/theme/Theme.kt`：重写 `gradientsFor()`（待机/协商/已连接/失败四态 hero 渐变与页面底色）、`glassFor()`（玻璃 tint、描边、圆角）、colorScheme 映射与背景色雾强度。
- `ui/theme/Type.kt`：重写标题字阶（displayLarge 46sp → headlineSmall 19sp，带负字距），正文行高放宽，保留 `MonoMetric` / `MonoDuration` / `MonoLogLine` 用于数据与日志。
- `ui/MainActivity.kt`：重写顶部 `StatusStrip`（品牌条 + 状态胶囊）。
- `ui/screens/AboutScreen.kt`：品牌头改为新图标 + 无衬线标题；作者、抖音号、仓库信息改为自有信息，抖音号点击复制。
- 文案资源：`strings.xml`、`phone_strings.xml`、`status_strings.xml`、`profiles_strings.xml`、`car_strings.xml`、`language_strings.xml`、`webcast_strings.xml` 全量换品牌；`colors.xml` 启动窗口底色与图标底色对齐新配色。
- 图标：`res/mipmap-anydpi-v26/ic_launcher.xml` = `@drawable/ic_launcher_bg`（白→#F2F2F7 渐变）+ `@drawable/ic_launcher_glyph` + `@drawable/ic_launcher_themed`（单色层）。

## 功能

连接、投屏、车机档案、音乐卡片、通话、自动连接与诊断日志等功能全部沿用上游实现，未改动逻辑。使用说明见 [README-upstream.md](README-upstream.md)。

## 编译

需要 JDK 17、Android SDK（platform 35、build-tools 35.0.0）、Gradle 8.10.2。

```powershell
$env:JAVA_HOME='<jdk17>'
$env:ANDROID_HOME='<android-sdk>'
gradle -p . assembleRelease -Phypercar.officialBuild=false
```

Rust 核心以预编译动态库形式提供：`app/src/main/jniLibs/arm64-v8a/libhypercar_core.so`（未入库，可自行用 `rust-core/` 交叉编译后放入）。
签名用 `keystore.properties` + 自有 jks，两者均不入库。

## 许可与来源

本仓库是**修改版本**：在 [fw867/hypercar](https://github.com/fw867/hypercar) 的基础上重绘界面、替换品牌与图标、调整更新源与档案源（2026-12 修改）。原始版权声明与 `LICENSE` 均已保留，全部代码按 GPL-3.0 授权；分发本衍生版本时请同样遵循 GPL-3.0。
