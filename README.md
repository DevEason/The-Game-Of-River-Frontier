# The-Game-Of-River-Frontier
SUSTech-2025Fall-CS109团队合作的中国象棋小游戏

---

## 仓库结构
该项目使用Maven管理依赖，Git本地版本控制，GitHub在线协作，jpackage打包为Windows或Mac安装包

The-Game-Of-River-Frontier/

└── .gitignore             ← 告诉 Git 哪些文件不纳入版本控制

└── pom.xml                ← Maven 核心配置文件

└── src/                   ← 项目主文件夹

    └── main/              ← 正式文件

        └── java/          ← 正式代码

        └── resources/     ← 资源：配置文件、图片、视频、音效等

    └── test/              ← 测试文件

        └── java/          ← 测试代码

└── .github/               ← GitHub平台集成相关文件

    └── workflows/         ← GitHub Actions自动化
    
        └── build.yml      ← 项目自动构建的指导文件
        
    └── ISSUE_TEMPLATE/    ← ISSUE文件夹
    
        └── bug_report.md  ← 问题报告
        
        └── feature_request.md  ← 功能请求

`.idea/` 是 IntelliJ IDEA 的 IDE 配置目录，不应该提交。它包含本地路径、窗口布局、个人设置等，会引起冲突

---

### 一、`.gitignore` 
`.gitignore` 是一个文本文件，用来告诉 Git 哪些文件或目录 **不应该被纳入版本控制**。比如编译生成的临时文件`target/`、日志、依赖缓存、IDE 配置`.idea/`等，这些不需要上传到仓库

###二、`pom.xml` 
`pom.xml是Maven项目的核心配置文件，是Maven进行项目构建、依赖管理、插件配置的依据，而且会随着import新的库而在本地IDE中自动更新，因此在github上传代码时要同步更新pom.xml

### 三、`src`
`src`是项目源代码文件夹，包含`main`**正式代码**和`test`**测试代码**

`main`包含`java`**源代码**和`resources`**资源文件**，比如配置文件、图片、视频、音效

###四、`.github`
`.github`是GitHub官方推荐的特殊目录，用于存放GitHub平台配置文件，能让GitHub自动识别并运行其中的配置

1.`.github/workflows/`**Github Actions**自动化，能在每次点击`git push`时，都自动在云端编译和测试Maven项目，确保代码能顺利在GitHub编译和测试

2.`.github/ISSUE_TEMPLATE/`**Issue模板**，能在点击`New Issue`时，自动显示模板选项，让填写更规范

---

##目标功能

