# WebViewTest — Android WebView 显示效果测试 App

用于测试 App 内以 WebView 方式打开网页时的显示效果。支持自定义各种 WebView 参数，便于排查不同配置下页面的渲染差异。

## 功能

### 首页（MainActivity）

- **URL 输入框 + Submit 按钮**：输入 URL 后点击 Submit，以 WebView 方式打开该页面
  - 未带 scheme 时自动补全 `https://`（如输入 `example.com` 会打开 `https://example.com`）
  - URL 格式不合法时有 Toast 提示
- **WebView 参数表单**（提交时通过 Intent extras 传递给 WebActivity）：

| 参数 | 说明 |
|---|---|
| 启用 JavaScript | `javaScriptEnabled`，默认开 |
| 启用 DOM Storage | `domStorageEnabled`（localStorage），默认开 |
| 启用缩放 | 手势缩放，隐藏缩放控件按钮，默认开 |
| useWideViewPort | 移动端 viewport 适配（`useWideViewPort` + `loadWithOverviewMode`），默认开 |
| 允许 Mixed Content | HTTPS 页面加载 HTTP 资源（`MIXED_CONTENT_ALWAYS_ALLOW`），默认关 |
| 禁用缓存 | `LOAD_NO_CACHE`，方便反复测试同一页面，默认关 |
| 自定义 User-Agent | 留空使用系统默认 UA，可模拟 iPhone 等设备 |
| textZoom 文字缩放 | 50 ~ 200（%），100 为默认 |

### 快捷链接

首页底部的 link 点击后直接以 WebView 方式打开测试页面：
`https://gamen-test-mock.netlify.app/`

### WebView 页面（WebActivity）

- 加载时显示进度条，加载完成自动隐藏
- 页面内 http/https 链接继续留在 WebView 内打开；`tel:`、`mailto:` 等 scheme 交给系统处理
- 主页面加载失败时 Toast 提示错误信息
- 返回键优先回退 WebView 历史（`canGoBack` 时 `goBack()`）
- `onDestroy` 时销毁 WebView，避免内存泄漏

## 工程结构

```
webview-app/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/webviewtest/
│   │   │   ├── MainActivity.kt     # 首页：URL 表单 + 参数配置 + 快捷链接
│   │   │   └── WebActivity.kt      # WebView 页面：接收参数、配置 WebSettings 并加载
│   │   ├── res/
│   │   │   ├── layout/activity_main.xml   # 首页布局
│   │   │   ├── layout/activity_web.xml    # WebView 页布局（WebView + ProgressBar）
│   │   │   ├── values/                    # strings / colors / themes
│   │   │   └── drawable/ic_launcher.xml   # 应用图标（矢量图）
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── gradle/wrapper/gradle-wrapper.properties
└── build.gradle.kts / settings.gradle.kts / gradle.properties
```

## 环境要求

- Android Studio（较新版本，含 JDK 17 运行环境即可）
- Android Gradle Plugin 8.5.2 / Kotlin 1.9.24 / Gradle 8.7
- minSdk 24（Android 7.0）及以上设备或模拟器

## 构建运行

1. 用 Android Studio 打开本工程根目录，等待 Gradle Sync 完成
2. 连接设备或启动模拟器，点击 Run 运行

## 常见问题


## 权限说明

- `INTERNET`：加载网页所必需
- `android:usesCleartextTraffic="true"`：允许明文 http 流量，用于测试 http 站点（正式发布建议关闭）
