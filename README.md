# 忆刻 WordCurve

《Android 移动终端应用开发技术》+《移动互联网应用开发实战》课程设计（独立完成）。

| 模块 | 说明 |
|---|---|
| `app` | 主 App：**B4 单词记忆**，基于艾宾浩斯遗忘曲线安排复习，每日提醒，测验，CSV 导入 |
| `companion` | 伴生模块：**P2 数据看板**，独立 App，通过 ContentProvider 读取/写回主 App 数据，导出 CSV |
| `docs` | 开发文档（md / pdf）、简要 PPT |

> 学号：______　姓名：______

## 运行
1. Android Studio Koala 及以上，JDK 17，打开本目录并同步 Gradle；
2. 先运行 `app`（主 App），**再**运行 `companion`（两者必须同一签名，同机 debug 构建默认满足）；
3. 单元测试：`./gradlew test`。

## 技术栈
Kotlin 2.0 · Jetpack Compose · Navigation · ViewModel + StateFlow · Room · DataStore · WorkManager · ContentProvider / FileProvider

## 文档
- [开发文档](docs/开发文档.md)（[PDF](docs/开发文档.pdf)）
- [简要 PPT](docs/简要PPT.pptx)
- [更新日志](CHANGELOG.md)
