# The-Game-Of-River-Frontier
SUSTech-2025Fall-CS109团队合作的中国象棋小游戏

作者：林宇燊，丘瑞东

### 开发后记：https://mp.weixin.qq.com/s/w0ycqS9Q3CBO-hziSpB2JQ

新版将本地账号和棋谱存放在系统用户目录。Windows 使用 `%LOCALAPPDATA%\RiverFrontier\user`，macOS 使用 `~/Library/Application Support/RiverFrontier/user`，Linux 使用 `$XDG_DATA_HOME/river-frontier/user`（默认 `~/.local/share/river-frontier/user`）。

从旧版迁移时，在登录窗口填写要使用的用户名和旧账号密码，然后点「导入旧存档」，选中旧版目录里的 `user/用户名/data`。导入会保留原文件和已有的新版账号，并在新版存档中以哈希保存密码。

**以下仅为构想，所有内容以实际代码为准**
# 0.命名规范 【important】
## 0.1 类
- 类名首字母大写，如`ChessPiece.java`

## 0.2 方法、对象与变量
- 方法名、对象名、普通变量名都是首字母小写，如`getPiecePosition()` `piecePosition`
- 全局静态变量全部大写，用下划线分隔单词，如`INITIAL_DIMENTION`

## 0.3 专有名词
- 帅/将 redGeneral / blackGeneral
- 仕/士 redAdvisor / blackAdvisor
- 相/象 redElephant / blackElephant
- 马 redHorse / blackHorse
- 车 redChariot / blackChariot
- 砲/炮 redCannon / blackCannon
- 兵/卒 redSoldier / blackSoldier

- 棋子 chessPiece
- 棋盘 chessBoard
- 将军 check
- 将军将死了 checkMate
- 帅/将的九宫格 palace
- 楚河汉界 river

- 中央大厅 Entry
- 对战 Game
- 历史对战 History
- 设置 Setting

# 1.仓库结构
该项目使用`Maven`管理依赖，`JavaSwing`库搭建图形界面，`Git`本地版本控制，`GitHub`在线协作，`jpackage`打包为Windows或Mac安装包【或者直接使用`Docker`】

The-Game-Of-River-Frontier/

    └── .gitignore             ← 告诉 Git 哪些文件不纳入版本控制
    
    └── pom.xml                ← Maven核心配置，定义项目内容
    
    └── .mvn/                  ← Maven增强配置，定义构建环境
    
    └── src/                   ← 项目主文件夹
    
        └── main/              ← 正式文件
    
            └── java/          ← 正式代码
    
            └── resources/     ← 资源：配置文件、图片、视频、音效等
    
        └── test/              ← 测试文件
    
            └── java/          ← 测试代码
    
    └── .github/               ← GitHub平台集成相关文件
    
        └── workflows/         ← GitHub Actions工作流功能
        
            └── build.yml      ← 工作流指令
            
        └── ISSUE_TEMPLATE/    ← ISSUE文件夹
        
            └── bug_report.md  ← 问题报告
            
            └── feature_request.md  ← 功能请求

`.idea/` 是 IntelliJ IDEA 的 IDE 配置目录，不应该提交。它包含本地路径、窗口布局、个人设置等，会引起冲突

`target/` 是编译生成的临时文件，也不应该提交

---

## 1.1 `.gitignore`
`.gitignore` 是一个文本文件，用来告诉 Git 哪些文件或目录 **应该被排除在Git之外** 、**不应该被纳入版本控制**

比如编译生成的临时文件`target/`、日志、依赖缓存、IDE 配置`.idea/`等，这些不需要上传到仓库

目前的`.gitignore`已覆盖绝大多数情况，对于这个标准Maven项目，一般不会再产生新的不该提交的无关文件，所以基本无需更新

## 1.2 `pom.xml`
`pom.xml是Maven项目的核心配置文件，是Maven进行项目构建、依赖管理、插件配置的依据，而且会随着import新的库而在本地IDE中自动更新，因此在github上传代码时要同步更新pom.xml

## 1.3 `.mvn/`
`.mvn/`是项目级Maven配置目录，通常用于团队协作，能使所有成员使用相同的构建配置，避免“在你机器上能跑，在我机器上却跑不动”的问题

对于极小规模团队，可以忽略它，无需上传和更新

## 1.4 `src/`
`src/`是项目源代码文件夹，包含`main/`**正式代码**和`test/`**测试代码**

`main/`包含`java/`**源代码**和`resources/`**资源文件**，比如配置文件、图片、视频、音效

## 1.5 `.github/`
`.github/`是GitHub官方推荐的特殊目录，用于存放GitHub平台配置文件，能让GitHub自动识别并运行其中的配置

- `.github/workflows/`**Github Actions**自动化，能在每次`git push`时，都自动在云端编译和测试Maven项目，确保代码能顺利在GitHub编译和测试

    - `build.yml`指导GitHub Actions自动化工作流新增代码应添加到什么分支，应当在服务器中部署怎样的运行环境（该项目设置的是Ubuntu最新版），以及`JDK的版本`（25）、`构建器`（Maven）

- `.github/ISSUE_TEMPLATE/`**Issue模板**，能在点击`New Issue`时，自动显示模板选项，让填写更规范，并将 Issue 提交结构化以提升定位效率。

---

# 2.游戏规则概述

中国象棋棋盘由9×10的交叉点组成，棋子摆在交叉点上。双方各有16个棋子，分别是5个兵（卒）、2个炮、2个车、2个马、2个相（象）、2个士（仕）和1个将（帅）。

游戏目标是将对方的“将”（帅）逼入绝境，使其无法逃脱被吃掉的命运。具体规则如下：

- 走子规则

`将（帅）`：只能在九宫格内移动，每次只能走一格，且不能斜着走。

`士（仕）`：只能在九宫格内斜着走，每次只能走一格。

`相（象）`：只能走“田”字，且不能过河，“田”字中心有棋子时不能走（堵象眼）。

`车`：可以直线行走，步数不受限制，只要没有棋子阻挡。

`马`：走“日”字，有其他棋子挡住“日”字的一横线时不能走（蹩马腿）。

`炮`：直线行走，步数不受限制，但吃子时需要有一个棋子作为炮架，即炮和要吃的棋子中间必须隔一个棋子。

`兵（卒）`：未过河前只能向前走，每次只能走一格；过河后可以向前、向左或向右走，每次也只能走一格。

- 吃子规则：当一方的棋子走到对方棋子所在的位置，并且符合吃子条件时，可以将对方棋子吃掉并移出棋盘，置于吃子一方的棋盘边缘

---
# 3.游戏功能
- 基础核心功能为`单机对战`、`登录(注册）/游客模式`

- 扩展功能为`局域网联机`、`AI人机对战`、`AI胜率分析`、`AI和棋判定`、`复盘分析`

    根据时间和精力有所取舍，完成比完美更重要

## 3.1 入口大厅界面
展示五个入口：**单机对战**、**联机对战**、**AI人机大战**、**历史战绩**（对战结果+棋局复盘）、**设置**

## 3.2 单机对战

### 3.2.1 核心功能
#### 3.2.1.1 棋盘与棋子

#### 3.2.1.2 移动棋子
鼠标左键单击棋子即为选中，松手移动光标棋子跟随，如果与光标距离最近的格点是合法落子点，该格点显示`圆形高亮`

接着，单击左键落子，如果落点不合法，则棋子返回至起点
#### 3.2.1.3 吃子提示
被吃掉的棋子移动到吃子方的棋盘侧边

#### 3.2.1.4 将军提示
当一方将军时，在界面顶部位置弹出显眼的将军提示

#### 3.2.1.5 结算
对局结束后，弹出胜利/失败结算页面，显示用时、步数等信息

#### 3.2.1.6 多用户功能与存读档

    Task1 游戏初始化（10分）
    正确开始游戏

    正确绘制棋盘，包括界河、九宫、初始棋子
    
    正确显示游戏状态，初始状态是棋子在起点
    
    可重新开始游戏（非重新运行代码）
    
    正确显示当前玩家
    
    游戏运行顺畅
    
    Task2 多用户登陆（15分）			
    正确的用户登陆界面，和用户密码验证

    游客模式无需登陆，无法存档
    
    用户注册功能（用户名已存在则不可注册）
    
    程序退出后，下一次运行依然可以登陆
    
    Task3 存读档（15分）			
    登陆用户实现存读档
    
    用户存档可以覆盖之前的存档
    
    存档需包含棋子位置、谁的回合等信息
    
    检查存档是否被人为破坏（内容或格式错误等），如有异常程序不报错或崩溃
    
    用户只能读取自己的存档
    
    Task4 游戏运行（30分）
    玩家按正确的顺序轮流下棋
    
    棋子只能按照合法的规则移动
    
    正确实现吃子、将军、头像等功能
    
    正确显示吃子、将军、投降等状态
    
    状态能显示对方上一步移动的棋子和移动位置
    
    游戏结束后，可重开游戏
    
    移动检测
    
    车:直线无障碍
    
    马:日字不蹩脚
    
    炮:直行无障碍，吃子需跨子
    
    士\仕:九宫格内斜线一步
    
    象\相:田字不过河不堵眼
    
    将\帅:九宫格内直线一步，不见将
    
    兵\卒:未过进一格,过左右一格,不退
    
    Task5 图形化界面（10分）		
    图形化界面显示游戏
    
    用户可以通过点击棋子进行棋子的移动
    
    游戏过程中不需要与commandline进行交互
    
    图形化界面游戏显示无异常

### 3.2.2 扩展功能
#### 3.2.2.1 悔棋 (可在设置中关闭)

#### 3.2.2.2 投降
弹出提示框“难道你甘愿被击败吗？” 确认后触发将/帅自爆动画，并跳转失败结算界面

#### 3.2.2.3 计时
为红黑双方分别添加计时器，支持暂停/重置，和棋时用时短者获胜（可选）

#### 3.2.2.2 AI胜率分析 (Optional)
使用Alpha-Beta搜索算法，详情见3.4 AI人机大战

#### 3.2.2.3 AI和棋判定 (Unnecessary)(Hard)

## 3.3 联机对战
在单机对战的基础上，增加本机ip地址查询按钮、目标机器ip地址输入框、发送连接请求按钮、同意连接按钮

## 3.4 AI人机大战
使用Alpha-Beta剪枝算法来决定AI落子行为，它是一种用于优化极小值极大算法的搜索剪枝技术，广泛用于二人零和博弈

### 3.4.1 核心思想：`Minimax` (**极小化极大**: Minimize the maximum)
- Max玩家：指的是AI，希望最大化自己的收益（或评估值）
- Min玩家：指的是人类，希望最小化对手的收益（或评估值），因为是零和博弈，对手最差就是己方最优

**Minimax通过构建博弈树来工作**

- 叶子节点：代表游戏终局状态（或达到预设搜索深度），并有一个评估函数给出的分数（通过`Analysis`类对棋局进行分析，计算每个棋子的分值，评估当前局势对红方和黑方的有利程度）
- 内部节点：代表游戏中间状态，算法从叶子节点开始，自底向上回溯。在Max节点，选择子节点的最大值；在Min节点，选择子节点的最小值

就像是攻防推演，Max在选择时，会预判Min如何反击，并选择那个**即使在最坏反击下也能获得最好结果的走法**

最终，根节点（当前局面）会得到一个值，以及对应的最优走法

### 3.4.2 Minimax面临的问题：
Minimax算法会递归遍历整个博弈树，直到预设深度或终局状态，然后回溯选择最优路径

但问题是，完整遍历的代价太高，即使只搜索几层深度，产生的情况数也是个天文数字，计算时间过长

更严重的是，Minimax会产生大量冗余计算，评估许多根本不被选择的分支。比如，Max发现了一个能赢的走法后，依然回去评估导致平局或失败的走法

### 3.4.3 Alpha-Beta剪枝算法的优势
- 仅维护两个值（α和β）来实现剪枝

  - `α`代表Max一方在当前路径能保证的最好值的下界
  - `β`代表Min一方在当前路径能保证的最差值的上界
  
  剪枝规则：在搜索过程中，一旦发现`α >= β`，就说明AI已经能赢，后续搜索无意义，可以立即停止（剪枝），显著减少搜索节点

- 更重要的是，Alpha-Beta完全保留了Minmax的最优性，它只剪掉对最终决策没有影响的分支，同样能做出优异的决策

## 3.5 历史战绩
大厅点击“历史战绩”按钮，可查看每一场对战的胜负、用时、步数，可逐步回放（复盘）

## 3.6 游戏设置

---
# 4.架构设计（总体）

## 4.1 总体架构
采用游戏设计中常用的**MVC**架构，实现逻辑与界面解耦，便于后续功能扩展

- `Model`层：【底层存储与逻辑】包含游戏的核心数据结构和逻辑，如棋盘、棋子、走法规则、棋局状态等

封装核心数据和逻辑，只暴露接口，防止篡改

- `View`层：【顶层GUI】使用`Java Swing`实现的图形用户界面，包括棋盘面板、棋子绘制、菜单、按钮等组件，负责视觉效果

JavaSwing相比于JavaFX的复杂和AWT的老旧，更适合轻量化游戏，可降低开发难度

- `Controller`层：【中层处理】负责协调`Model`层和`View`层之间的交互，处理用户输入事件，根据游戏规则更新`Model`层的数据，并通知`View`层进行相应的刷新。


## 4.2 各层结构 
【❗下面仅为最初的临时想法，实际开发以src/main/java的每个软件包内的说明文档为准】
### 4.2.1 Model模块
- 棋子相关类（Piece、Role、Part等）

  `Piece`类：定义棋子的类型（如车、马、炮等）、所属方（红方或黑方）以及相关属性

  `Role`类：为每种棋子类型定义走法规则和位置查找方法

  `Part`类：表示游戏的双方势力（红方和黑方）

- 棋盘类（Board、Place等）

  `Board`类：可以是一个二维数组，用于表示棋盘上的棋子分布情况

  `Place`类：用于表示棋盘上的一个位置坐标

- 棋局类（Situation、SituationRecord、StepRecord等）

  `Situation`类：记录当前棋局的整体状态，包括棋盘上的棋子信息、双方剩余棋子数量、下一步走棋方等

  `SituationRecord`类：用于记录棋局的历史步骤信息

  `StepRecord`类：记录每一步棋的详细信息，如移动的棋子、起始位置、目标位置、是否吃子等

### 4.2.2 View模块
棋盘面板类（`BoardPanel`）：负责绘制棋盘和棋子，处理鼠标事件，如点击棋子、选择走法等

棋子类（`ChessPiece、JPiece`）：用于绘制具体的棋子图形，设置棋子的位置和外观

菜单类（`ChessMenuBar`）：创建游戏的菜单，包括开始新游戏、保存/加载棋局、设置游戏选项等功能

其他界面组件类：如按钮、对话框等，用于实现游戏的交互功能

### 4.2.3 Controller模块
命令执行器类（`CommandExecutor`）：接收来自`View`层的用户操作命令，如走棋、撤销等，并根据游戏规则在`Model`层执行相应的操作，然后通知`View`层更新界面

AI算法类（`AlphaBeta`）：实现AI的走棋逻辑，通过搜索算法评估棋局并选择最佳的走法

分析类（`Analysis`）：用于辅助AI算法进行棋局分析，计算棋子的分值、评估局势等

# 最新架构：FRAMEWORK（3.0）！！！（以此为准）【持续更新中...】

## 1.UI（表现层及其服务）

### 1.1 component 组分

#### 1.1.1 class BetterButton extends JButton
美化原有的 JButtons
#### 1.1.2 class CheckButton extends JToggleButton
配置特殊按键——开关键
#### 1.1.3 class EntryContentPane extends JPanel
美化原有 EntryWindow 里的默认 Panel
#### 1.1.4 class GameContentPane extends JPanel
配置 GameWindow 内的游戏棋盘等基本组件
#### 1.1.5 class LoginContentPane extends JPanel
美化原有 LoginWindow 里的默认Panel
#### 1.1.6 class PieceComponent extends JComponent
配置或绘制棋子

### 1.2 dialog 对话框

#### 1.2.1 abstract class AbstractDialog extends JDialog
配置 dialog 的共同属性和方法
#### 1.2.2 class AccountDialog extends AbstractDialog
配置账户对话框
#### 1.2.3 class LoginOrRegisterDialog extends AbstractDialog
配置登录和注册对话框

### 1.3 enums 枚举

#### 1.3.1 enum CloseAction
预定义两种窗口关闭行为

### 1.4 layout 组件布局

#### 1.4.1 ListLayout
配置 List 的内部组件布局——从上往下排列

### 1.5 service 服务

#### 1.5.1 abstract class AbstractService
配置 Service 的共同属性和方法
#### 1.5.2 class EnrtryService extends AbstractService
配置游戏大厅的服务：切换到各种不同 Window 方法
#### 1.5.3 class GameService extends AbstractService
配置游戏界面的服务：实现用户操作与游戏业务逻辑的交互
#### 1.5.4 class HistoryService extends AbstractService
配置历史记录界面的服务：实现用户与历史记录数据的交互
#### 1.5.5 class LoginService extends AbstractService
配置登录界面的服务：实现用户与用户数据的交互以及进入中央大厅方法
#### 1.5.6 class SettingService extends AbstractService
配置设置界面的服务：实现用户与用户配置数据和个人游戏配置数据的交互
#### 1.5.7 class WebsiteService extends AbstractService

### 1.6 window 窗口

#### 1.6.1 abstract class AbstractWindow <R extends AbstractService> extends JFrame
配置 Window 的共同属性和方法
#### 1.6.2 class EntryWindow extends AbstractWindow <EntryService>
绘制已登录用户的游戏大厅界面并调用对应 Service 的方法
#### 1.6.3 class EntryWindowForVisitor extends AbstractWindow <EntryService>
绘制游客登录用户的游戏大厅界面并调用对应 Service 的方法
#### 1.6.4 class GameWindow extneds AbstractWindow <GameService>
绘制游戏主界面并调用对应 Service 的方法
#### 1.6.5 class HistoryWindow extends AbstractWindow <HistoryService>
绘制历史记录界面并调用对应 Service 的方法
#### 1.6.6 class LoginWindow extends AbtractWindow <LoginService>
绘制登录界面并调用对应 Service 的方法
#### 1.6.7 class SettingWindow extends AbstractWindow <SettingService>
绘制设置界面并调用对应的 Service 的方法
#### 1.6.8 class WebsiteWindow extends AbstractWindow <WebsiteService>

### 1.7 Main 函数

## 2. Game (业务逻辑及游戏模型)

### 2.1 model 模型

#### 2.1.1 class ChessBoard implements Cloneable
配置棋盘相关属性并创建32个棋子；
配置游戏执行操作方法
#### 2.1.2 class ChessPiece
配置棋子的相关属性；
配置棋子属性的 getter, setter 及其他工具方法
#### 2.1.3 enum Part
配置红黑双方以及相关方法
#### 2.1.4 class Place
配置棋盘上的相对坐标；
配置对应的转换方法
#### 2.1.5 enum Role
配置7中棋子角色及其属性（规则）；
配置对应的属性构造方法
#### 2.1.6 class Rule
配置所有 Rules 的共同属性和方法
#### 2.1.7 class Value
配置每个棋子的自身价值和位置价值；
配置对应的工具方法

### 2.2 SingleGameConfig 单局游戏配置

#### 2.2.1 class GameConfig
配置游戏配置基本属性
配置对应的工具方法
#### 2.2.2 enum GameMode
配置3种游戏模式
#### 2.2.3 enum CurrentState
配置当前游戏状态
#### 2.2.4 enumAIDepth
配置AI搜索深度

### 2.3 history 历史（包括存独挡和历史战绩）

#### 2.3.1 class Move
配置单次走子（移动）的基本属性；
配置对应的工具方法
#### 2.3.2 enum Result
配置3种结局及其对应属性；
配置对应的属性构造方法
#### 2.3.3 class GameRecord
配置游戏记录基本属性；
配置对应的工具方法

### 2.4 AI

#### 2.4.1 class AlphaBeta

## 3.Data 数据工具

### 3.1 class DataMover

配置文件搬运工具方法

## 4.Config 全局配置

### 4.1 class User
配置用户基本属性；
配置对应的各种工具方法
### 4.2 enum Skin
配置皮肤；
配置对应的各种工具方法
### 4.3 class Config
配置全局配置基本属性；
配置对应的各种工具方法
