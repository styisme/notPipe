# 手表界面（Watch UI）

这个分支把 notPipe 的界面从「手机 + 系统 ActionBar + TabHost」改成哔哩终端（[huanli233/BiliClient](https://github.com/huanli233/BiliClient)）那套手表逻辑，
底层控件来自 [styisme/wear-uikit](https://github.com/styisme/wear-uikit)（内嵌在 `uikit/` 模块里）。

## 从哔哩终端搬过来的四件事

| 哔哩终端 | notPipe 对应实现 |
| --- | --- |
| `BaseActivity`：`attachBaseContext` 里改 `densityDpi` 做 DPI 缩放 | `ui/watch/BaseWatchActivity.attachBaseContext` → `UikitUi.wrapScale()` |
| `activity_base.xml`：顶栏 `pageName` + `TextClock`，下面是滚动内容 | `ui/watch/WatchTopBar`（返回键 / 标题 / `HH:mm` 表盘时钟） |
| `Theme.BiliClient`：`NoActionBar` + 全屏 + 纯黑 + 14sp 白字 | `values/styles.xml` 的 `AppTheme` + `Watch.*` 文字样式，`colors.xml` 的 `bg/card/text_*` |
| `RotaryScrollView`：表冠滚动 | `ui/watch/WatchList`（`SOURCE_ROTARY_ENCODER` → `smoothScrollBy` + 轻震） |
| `setRound()`：圆屏时按屏宽 18% 留边 | `BaseWatchActivity.applyRoundPagePadding()` → `UikitUi.applyRoundPadding()` |

哔哩终端用 `TabWidget` 的场景（首页三个页签、视频页「相关/评论」、频道页「为你推荐/视频」）在这里统一换成
`ui/watch/WatchTabStrip`：一颗药丸里若干等分页签，选中项填主色，对应 `drawable/watch_pill.xml`。

## 页面结构

```
WatchTopBar（36dp，标题 + 时钟）
WatchTabStrip（26dp 药丸分页，可选）
FrameLayout 内容区（各页签用 visibility 切换）
  └── WatchList / ScrollView：卡片列表，圆角 14dp + 1dp 描边（drawable/watch_card.xml）
```

- 全部页面无 ActionBar：`AppTheme` 是 `Theme.NoTitleBar.Fullscreen`，窗口背景纯黑。
- 列表项统一 `MaterialCard`（非 AndroidX，用 `@drawable/watch_card` selector），水平留白由 `WatchUi.applyListInsets()` 负责，圆屏 18dp、方屏 10dp。
- 硬件键：`KEYCODE_MENU` 与 `KEYCODE_STEM_PRIMARY(285)` 退出当前页，与哔哩终端 `onKeyDown` 一致；左右滑动返回由 `UikitUi.handleSwipeBack()` 处理（首页关闭，避免和频道横条冲突）。
- 「我的」页新增「设置」入口（原来靠 ActionBar 菜单）；设置页新增「外观」分区：界面缩放 / 主题 / 屏幕形状 / 低性能 / 圆屏下巴留白，写入 `UikitConfig` 后重启生效。

## 工具链

wear-uikit 锁定了老版本工具链，为保证手表兼容，本工程跟随它：

- JDK 8、Gradle 5.6.4、AGP 3.6.3
- `compileSdk 30`、`buildTools 30.0.3`、`minSdk 10`、`targetSdk 25`
- 不使用 AndroidX（`android.useAndroidX=false`），AndResGuard 已移除

## 目录速查

| 路径 | 作用 |
| --- | --- |
| `uikit/` | wear-uikit 的 `uikit` 模块副本（`include ':uikit'`） |
| `app/src/main/java/io/github/gohoski/notpipe/ui/watch/` | 手表 UI 基础层：`BaseWatchActivity`、`WatchTopBar`、`WatchTabStrip`、`WatchList`、`WatchUi`、`WatchMenuRow` |
| `app/src/main/res/drawable/watch_*.xml` | 卡片、药丸、按钮、输入框、搜索框等形状 |
| `app/src/main/res/values/{colors,dimens,styles,ids}.xml` | 设计令牌与主题 |
