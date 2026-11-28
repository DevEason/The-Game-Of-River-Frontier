<p align="center">
  <img src="src/main/resources/image/AppIcon.png" alt="River Frontier app icon" width="96">
</p>

<h1 align="center">River Frontier</h1>

<p align="center">
  <strong>Chinese chess for Windows</strong><br>
  Share a board, challenge the built-in AI, or replay a saved game.
</p>

<p align="center">
  <a href="https://github.com/DevEason/The-Game-Of-River-Frontier/releases/latest/download/RiverFrontier-Windows-x64-Setup.exe"><img src="https://img.shields.io/badge/Download-Windows_Installer-992F22?style=for-the-badge" alt="Download the Windows x64 installer"></a>
  <a href="https://github.com/DevEason/The-Game-Of-River-Frontier/releases/latest/download/RiverFrontier-Windows-x64-Portable.zip"><img src="https://img.shields.io/badge/Download-Portable_ZIP-835318?style=for-the-badge" alt="Download the Windows x64 portable ZIP"></a>
</p>

<p align="center">
  <a href="#quick-start">Quick start</a> ·
  <a href="#saved-games-and-migration">Saved games</a> ·
  <a href="#build-from-source">Build from source</a> ·
  <a href="https://github.com/DevEason/The-Game-Of-River-Frontier/releases/latest">Latest release</a>
</p>

<p align="center">
  <img src="docs/screenshots/windows-game.png" alt="River Frontier in a local match, with the Xiangqi board, turn indicator, AI hint, and undo controls" width="900">
</p>

## Download and install

Both packages include Java. Use **Windows 10 or 11, x64**. A 1920 × 1080 display is recommended. Smaller screens or high display scaling may crop the board. The repository is private, so sign in to GitHub with an account that has access before downloading.

| Package | How to open it |
| :--- | :--- |
| **[Windows installer (.exe)](https://github.com/DevEason/The-Game-Of-River-Frontier/releases/latest/download/RiverFrontier-Windows-x64-Setup.exe)** | Run the installer, then open **RiverFrontier** from the Start menu. |
| **[Portable ZIP](https://github.com/DevEason/The-Game-Of-River-Frontier/releases/latest/download/RiverFrontier-Windows-x64-Portable.zip)** | Extract the entire ZIP, then double-click `RiverFrontier.exe` in the extracted folder. |

For version notes and file checksums, see the [latest release](https://github.com/DevEason/The-Game-Of-River-Frontier/releases/latest).

## Quick start

The game interface is in Chinese. The original button labels are included below so you can find them.

1. Open **RiverFrontier** and select **Guest Mode** (游客模式) to start without an account.
2. Choose **Local Play** (自娱自乐) to share the board with a second player, or **Play vs. AI** (AI陪练) to choose a side and set the AI search depth.
3. Left-click a piece, move the pointer to a highlighted destination, and click again to place it. Select **Undo** (悔棋) to take back a move.

Local and AI matches work offline. A local account lets you view past games, replay them move by move, and resume unfinished local matches. Experimental LAN multiplayer is also available.

## Saved games and migration

The installer and portable edition share the same account and game data in `%LOCALAPPDATA%\RiverFrontier\user`. Updating the game or moving its installation folder keeps your saves in that location.

To import an older account, enter the username and old password in the login window. Select **Import Legacy Save** (导入旧存档) and choose the `user/<username>/data` file from the old installation. River Frontier copies the game history and stores a salted password hash in the new save. The original file remains available as a backup.

## Build from source

Install **JDK 25** and **Maven 3**, then run:

```powershell
mvn -Pdistribution clean package
java -jar target/RiverFrontier.jar
```

<details>
<summary>Build the Windows installer and portable ZIP</summary>

On Windows x64, use **PowerShell 7** and put **WiX 3.14 or newer** on PATH.

```powershell
./scripts/package-windows.ps1 -Version 1.0.0
```

The installer, portable ZIP, and SHA-256 checksums are written to `target/release/`. Add `-PortableOnly` to build just the ZIP without WiX. Pushing a `vMAJOR.MINOR.PATCH` tag runs the [Windows release workflow](.github/workflows/release-windows.yml).

</details>

## About the project

River Frontier began as a Fall 2025 CS109 team project at the Southern University of Science and Technology (SUSTech), by **Lin Yushen (林宇燊)** and **Qiu Ruidong (丘瑞东)**. It uses Java Swing for the desktop interface and parallel alpha–beta search for the AI. The game history supports undo, playback, and resuming unfinished games.

| Resource | What it covers |
| :--- | :--- |
| [Original course design notes](docs/course-project-notes.md) | The original README's naming conventions, repository layout, Xiangqi rules, assignment requirements, features, AI search, and architecture (in Chinese). |
| [Development retrospective](https://mp.weixin.qq.com/s/w0ycqS9Q3CBO-hziSpB2JQ) | The team's design decisions and lessons from building the game. |
| [Issue tracker](https://github.com/DevEason/The-Game-Of-River-Frontier/issues) | Report a problem or suggest an improvement. |
