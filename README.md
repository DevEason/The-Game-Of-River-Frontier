# 楚河汉界 · River Frontier

一款 Windows 中国象棋桌面游戏。可以在同一台电脑双人对战，也可以挑战内置 AI。游客可以直接开局，注册本地账号后可以保存棋谱和复盘。

| 下载 Windows x64 版 | 怎么打开 |
| --- | --- |
| [下载安装版（EXE）](https://github.com/DevEason/The-Game-Of-River-Frontier/releases/latest/download/RiverFrontier-Windows-x64-Setup.exe) | 双击安装，从开始菜单打开 **RiverFrontier** |
| [下载便携版（ZIP）](https://github.com/DevEason/The-Game-Of-River-Frontier/releases/latest/download/RiverFrontier-Windows-x64-Portable.zip) | 完整解压后，双击文件夹里的 `RiverFrontier.exe` |

两种版本都自带 Java。推荐 Windows 10 或 11（64 位）和 1920×1080 显示分辨率。小屏或高 DPI 缩放下棋盘可能被裁切。[查看版本记录和 SHA-256 校验值](https://github.com/DevEason/The-Game-Of-River-Frontier/releases/latest)。这是私有仓库，下载时请登录有访问权限的 GitHub 账号。

![楚河汉界实机画面](docs/screenshots/windows-game.png)

## 开始一局

1. 打开 **RiverFrontier**，选择「游客模式」。
2. 选择「自娱自乐」进入同屏双人，或选择「AI 陪练」设定执棋方和搜索深度。
3. 左键选子，移动光标到高亮的落点，再按一次左键确认。对局中可以使用「悔棋」。

注册本地账号后，回到大厅可查看历史棋局、逐步回放或继续未完成的本地对局。本地双人和 AI 模式可离线游玩。游戏也包含实验性的局域网对战。

## 存档和旧账号

Windows 的安装版和便携版共用 `%LOCALAPPDATA%\RiverFrontier\user`。更换安装目录或更新程序时，账号和棋谱仍保存在这里。

从旧版迁移时，在登录窗口填写用户名和旧账号密码，点「导入旧存档」，选中旧版目录下的 `user/用户名/data`。新版会复制棋谱并以加盐哈希保存密码，原文件仍可留作备份。

## 关于项目

由南方科技大学 CS109（2025 年秋季）课程项目发展而来，团队成员：林宇燊、丘瑞东。界面使用 Java Swing，内置 AI 使用并行 Alpha–Beta 搜索。棋谱记录可用于悔棋、复盘和继续对局。

[开发后记](https://mp.weixin.qq.com/s/w0ycqS9Q3CBO-hziSpB2JQ) · [课程设计稿](docs/course-project-notes.md) · [反馈问题](https://github.com/DevEason/The-Game-Of-River-Frontier/issues)

<details>
<summary>从源码运行和构建 Windows 发布包</summary>

使用 JDK 25 和 Maven 3：

```powershell
mvn -Pdistribution clean package
java -jar target/RiverFrontier.jar
```

打包需要 Windows x64、PowerShell 7，以及 PATH 上的 WiX 3.14 或更新版本：

```powershell
./scripts/package-windows.ps1 -Version 1.0.0
```

产物位于 `target/release/`。追加 `-PortableOnly` 可以在没有 WiX 时只生成 ZIP。推送 `v主版本.次版本.修订号` 格式的标签会触发 Windows 发布工作流。

</details>
