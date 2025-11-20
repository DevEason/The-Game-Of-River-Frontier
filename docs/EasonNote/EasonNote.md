从Application入口开始学习

```java
package cn.cpf.app.chess.ctrl;

import cn.cpf.app.chess.conf.ChessDefined;
import cn.cpf.app.chess.modal.Part;
import cn.cpf.app.chess.modal.PlayerType;
import cn.cpf.app.chess.swing.BoardPanel;
import cn.cpf.app.chess.swing.ChessFrame;
import cn.cpf.app.chess.swing.ChessPanel;
import cn.cpf.app.chess.swing.ChessPiece;
import lombok.extern.slf4j.Slf4j;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.List;

/**
 * <b>Description : </b> 象棋引用启动类
 * <p>
 * <b>created in </b> 2021/8/28
 * </p>
 *
 * @author CPF
 * @since 1.0
 **/
@Slf4j
public class Application {

    private static AppContext appContext;
    private static AppConfig config;

    public static AppConfig config() {
        return config;
    }

    public static AppContext context() {
        return appContext;
    }

    /**
     * Launch the application.
     */
    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                config = new AppConfig();
                config.setFirstPart(Part.RED);
                config.setBlackPlayerType(PlayerType.COM);
                config.setRedPlayerType(PlayerType.PEOPLE);
                config.setComIntervalTime(500);
                config.setSearchDeepLevel(6);
                config.setSearchKillStepDeepLevel(0);
                config.setParallel(true);
                config.setCartoon(true);

                JFrame frame = new ChessFrame();
                frame.setVisible(true);
                // 获取配置棋子
                BoardPanel boardPanel = (BoardPanel) ((ChessPanel) frame.getContentPane()).getBoardPanel();
                List<ChessPiece> list = ChessDefined.geneDefaultPieceSituation();
                Situation situation = new Situation(list, new SituationRecord(), Application.config().getFirstPart(), LocalDateTime.now());
                appContext = new AppContext(boardPanel);
                appContext.init(situation);
            } catch (Exception e) {
                log.error("", e);
            }
        });
    }

}
```

纵观Application代码，它先后使用了AppConfig、ChessFrame、BoradPanel、ChessPiece、ChessDefined、Situation、SituationRecord、LocalDateTime、AppContext，这意味着我们可按此顺序清晰地学习此项目

# AppConfig

Application.java片段

```java
package cn.cpf.app.chess.ctrl;
...
public class Application {
...
    private static AppConfig config;

    public static AppConfig config() {
        return config;
    }
...
    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                config = new AppConfig();
                config.setFirstPart(Part.RED);//Part.RED 枚举类型
                config.setBlackPlayerType(PlayerType.COM);//PlayerType.COM 枚举类型
                config.setRedPlayerType(PlayerType.PEOPLE);//PlayerType.PEOPLE 枚举类型
                config.setComIntervalTime(500);
                config.setSearchDeepLevel(6);
                config.setSearchKillStepDeepLevel(0);
                config.setParallel(true);
                config.setCartoon(true);//Lombok工具可自动生成setter和getter等方法
...
                    Situation situation = new Situation(list, new SituationRecord(), Application.config().getFirstPart(), LocalDateTime.now());
...
            } catch (Exception e) {
                ...
            }
        });
    }
}
```

AppConfig.java

```java
package cn.cpf.app.chess.ctrl;

import cn.cpf.app.chess.modal.Part;
import cn.cpf.app.chess.modal.PlayerType;
import lombok.Data;
import lombok.NonNull;

/**
 * <b>Description : </b> 应用配置
 * <p>
 * <b>created in </b> 2021/8/31
 *
 * @author CPF
 * @since 1.0
 **/
@Data
public class AppConfig {
    /**
     * 先手方
     */
    private Part firstPart;//Part就是枚举类型 public enum Part(){...}
    /**
     * 红色棋子执棋手类型
     */
    private PlayerType redPlayerType;//也是enum
    /**
     * 黑棋棋子执棋手类型
     */
    private PlayerType blackPlayerType;
    /**
     * 普通搜索深度
     */
    private int searchDeepLevel;
    /**
     * 即便被将军时也可以乱动
     */
    private boolean activeWhenBeCheck;
    /**
     * 是否使用并行流
     */
    private boolean parallel;
    /**
     * 移动棋子是否显示动画
     */
    private boolean cartoon;
    /**
     * 搜索杀棋深度
     */
    private int searchKillStepDeepLevel;
    /**
     * COM 运行间隔时间
     */
    private int comIntervalTime = 600;

    /**
     * 判断 part 方的 playType
     */
    public PlayerType getPlayerType(@NonNull Part part) {
        //@NonNull展现了Lombok的优势
        if (part == Part.RED) {
            return redPlayerType;
        } else {
            return blackPlayerType;
        }
    }
}
```

## 枚举类型Part & PlayType

Application.java

```java
public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                config = new AppConfig();
                config.setFirstPart(Part.RED);
                config.setBlackPlayerType(PlayerType.COM);
                config.setRedPlayerType(PlayerType.PEOPLE);
//这里的Part和PlayType都是枚举类型（enum），包含任意自定义名称的变量
```

 Part.java

```java
package cn.cpf.app.chess.modal;

/**
 * 势力类, 红方 & 黑方
 */
public enum Part {
    /**
     * 红方势力
     */
    RED,

    /**
     * 黑方势力
     */
    BLACK;

    /**
     * 返回相反的势力
     */
    public static Part getOpposite(Part part) {
        if (part == RED) {
            return BLACK;
        } else {
            return RED;
        }
    }
}
```

PlayType.java

```java
package cn.cpf.app.chess.modal;

/**

 * <b>Description : </b> 棋手类型, 电脑 & 人类
   *
 * @author CPF
 * Date: 2020/3/30 18:21
   */
   public enum PlayerType {
   COM, PEOPLE
   }
```



## Lombok便捷工具

在AppConfig里，并没有给所有变量指定set和get方法，但main方法依旧可以调用getter和setter，这得益于Lombok

Application.java

```java
...
public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                config = new AppConfig();
                config.setFirstPart(Part.RED);
                config.setBlackPlayerType(PlayerType.COM);
                conig.setRedPlayerType(PlayerType.PEOPLE);
                config.setComIntervalTime(500);
                config.setSearchDeepLevel(6);
                config.setSearchKillStepDeepLevel(0);
                config.setParallel(true);
                config.setCartoon(true);
                JFrame frame = new ChessFrame();
                frame.setVisible(true);
...
```

AppConfig.java

```java
public class AppConfig {
    /**
     * 先手方
     */
    private Part firstPart;
    /**
     * 红色棋子执棋手类型
     */
    private PlayerType redPlayerType;
    /**
     * 黑棋棋子执棋手类型
     */
    private PlayerType blackPlayerType;
    /**
     * 普通搜索深度
     */
    private int searchDeepLevel;
    /**
     * 即便被将军时也可以乱动
     */
    private boolean activeWhenBeCheck;
    /**
     * 是否使用并行流
     */
    private boolean parallel;
    /**
     * 移动棋子是否显示动画
     */
    private boolean cartoon;
    /**
     * 搜索杀棋深度
     */
    private int searchKillStepDeepLevel;
    /**
     * COM 运行间隔时间
     */
    private int comIntervalTime = 600;
//上面的所有变量（除了PlayerType）都没有setter和getter。但是main方法就是可以调用
    /**
     * 判断 part 方的 playType
     */
    public PlayerType getPlayerType(@NonNull Part part) {
        //这里的@NonNull表示如果传入为空，就报错，少去了手动写try catch的烦恼
        if (part == Part.RED) {
            return redPlayerType;
        } else {
            return blackPlayerType;
        }
    }
}
```

Lombok 是一个流行的 Java 库，可以自动生成常见的方法，例如 <u>getter、setter、equals、hashCode、toString 和构造函数</u>等，从而显著减少代码量

- 提高代码可读性：通过消除大量的样板代码，使核心业务逻辑更加清晰易读

- 提高开发效率：开发者无需手动编写重复的代码，节省了宝贵的时间

对于 Maven 项目： 在 pom.xml 文件中添加 Lombok 依赖

此外，通常还需要确保你的 IDE 安装了相应的 Lombok 插件，以便正确识别和处理 Lombok 注解。

**因此，对于中国象棋这种较为复杂的项目，我们有必要使用它来提供便利，尤其是`setter`和`getter`**

# ChessFrame

Application.java

```java
...
public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
...
        JFrame frame = new ChessFrame();
        frame.setVisible(true);
...
```

来到了main方法的JFrame frame = new ChessFrame()，点开ChessFrame一起来查看这个类

ChessFrame.java

```java
package cn.cpf.app.chess.swing;

import cn.cpf.app.chess.conf.ChessDefined;

import javax.swing.*;

/**
 * <b>Description : </b> 象棋启动类
 * <p>
 * <b>created in </b> 2018/8/27
 *
 * @author CPF
 * @since 1.0
 **/
public class ChessFrame extends JFrame {

    private static final long serialVersionUID = 1L;//序列化版本控制

    /**
     * Create the frame.
     */
    public ChessFrame() {
        setTitle("my chess");
        setVisible(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(400, 100, ChessDefined.boardRect.width, ChessDefined.boardRect.height);//interface接口
        // 添加菜单
        ChessMenuBar menuBar = new ChessMenuBar();//ChessMenuBar就是运行游戏时看到的顶层菜单栏，它继承自JMenuBar
        menuBar.setVisible(true);
        setJMenuBar(menuBar);
        // 添加面板
        JPanel contentPane = new ChessPanel();//ChessPanel是棋盘面板，一个JFrame只能有一个根面板，下面的setContentPane(contentPane)就是把这个ChessPanel类型的对象作为根面板
        contentPane.setVisible(true);
        setContentPane(contentPane);
    }

}
```

## 序列化（所在类的版本号）

ChessFrame.java

```java
...
public class ChessFrame extends JFrame {
   	private static final long serialVersionUID = 1L;
...
```

可以把 `serialVersionUID` 理解为这个类的一个“版本号”。

想象一下，你用某个软件写了一份文档并保存了。后来软件升级了，当你用新版软件打开旧文档时，软件需要知道这个旧文档的格式它是否还能兼容。

`serialVersionUID` 就扮演着类似的角色：

1.  **保存对象 (序列化)**：当你需要把程序中的 `ChessFrame` 对象保存到文件或通过网络发送时，Java 会把这个对象的“版本号” (`serialVersionUID`) 一同存进去。

2.  **读取对象 (反序列化)**：当程序要从文件或网络中恢复这个对象时，Java 会检查保存的版本号和当前代码里 `ChessFrame` 类的版本号是否一致。

    *   **如果一致**：说明版本兼容，可以安全地恢复对象。
    *   **如果不一致**：说明类的结构可能发生了变化，直接恢复可能会导致程序出错。因此，Java 会阻止恢复并报错。

通过手动指定一个固定的版本号（例如 `1L`），你是在告诉 Java：“由我来控制版本，只要这个ID不变，就代表新旧版本是互相兼容的”。这可以避免因为一些无伤大雅的代码改动（比如增加一个方法）导致 Java 自动生成的版本号变化，从而使之前保存的对象无法读取。

总之，为可序列化类显式声明 `serialVersionUID` 是一个良好的编程习惯，可以增强程序的健壮性和向后兼容性。

## Interface--ChessDefined

ChessFrame.java

```java
public ChessFrame() {
    setTitle("my chess");
    setVisible(true); 			setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setBounds(400, 100, ChessDefined.boardRect.width, ChessDefined.boardRect.height);
    //这里的ChessDefined就是interface
```

我们以 `ChessDefined.java` 这个文件为例，来详细解释一下 Java 中的 `interface`（接口）是什么。

ChessDefined.java

```java
package cn.cpf.app.chess.conf;

import cn.cpf.app.chess.modal.Piece;
import cn.cpf.app.chess.modal.Place;
import cn.cpf.app.chess.swing.ChessPiece;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * <b>Description : </b> 对尺寸坐标做一个接口定义, 相关参数直接根据测量或者计算得到
 *
 * @author CPF
 * Date: 2020/3/18 13:28
 */
public interface ChessDefined {

    /**
     * 棋盘X轴范围
     */
    int RANGE_X = 9;
    /**
     * 棋盘Y轴范围
     */
    int RANGE_Y = 10;
    /**
     * 棋盘尺寸
     */
    Dimension boardRect = new Dimension(536, 638);
    /**
     * 棋子宽度和高度
     */
    int PIECE_WIDTH = 56;
    /**
     * 棋子宽度和高度
     */
    int PIECE_HEIGHT = 56;
    /**
     * 棋盘 x 坐标初始位置
     */
    int X_INIT = 30 - PIECE_WIDTH / 2;
    /**
     * 棋盘 y 坐标初始位置
     */
    int Y_INIT = 28 - PIECE_WIDTH / 2;
    /**
     * 网格宽度(测量宽度为57.5)
     */
    int GRID_INTERVAL = 57;

    /**
     * 根据所属Place位置得到棋子相应坐标
     */
    static Point convertPlaceToLocation(int x, int y) {
        return new Point(X_INIT + x * GRID_INTERVAL, Y_INIT + y * GRID_INTERVAL);
    }

    /**
     * 根据指定位置的点找到所属Place位置
     */
    static Place convertLocationToPlace(Point point) {
        final int x = (point.x - X_INIT) / GRID_INTERVAL;
        final int y = (point.y - Y_INIT) / GRID_INTERVAL;
        if (x >= ChessDefined.RANGE_X || y >= ChessDefined.RANGE_Y) {
            return null;
        }
        return Place.of(x, y);
    }

    /**
     * 获取默认的一套棋盘棋子配置
     */
    static java.util.List<ChessPiece> geneDefaultPieceSituation() {
        List<ChessPiece> list = new ArrayList<>(32);
        // 添加红色棋子
        list.add(new ChessPiece("红車1", Piece.RED_CAR, Place.of(0, 9)));
        list.add(new ChessPiece("红馬1", Piece.RED_HORSE, Place.of(1, 9)));
        list.add(new ChessPiece("红相1", Piece.RED_ELEPHANT, Place.of(2, 9)));
        list.add(new ChessPiece("红仕1", Piece.RED_COUNSELOR, Place.of(3, 9)));
        list.add(new ChessPiece("红帅", Piece.RED_BOSS, Place.of(4, 9)));
        list.add(new ChessPiece("红仕2", Piece.RED_COUNSELOR, Place.of(5, 9)));
        list.add(new ChessPiece("红相2", Piece.RED_ELEPHANT, Place.of(6, 9)));
        list.add(new ChessPiece("红馬2", Piece.RED_HORSE, Place.of(7, 9)));
        list.add(new ChessPiece("红車2", Piece.RED_CAR, Place.of(8, 9)));

        list.add(new ChessPiece("红砲1", Piece.RED_CANNON, Place.of(1, 7)));
        list.add(new ChessPiece("红砲2", Piece.RED_CANNON, Place.of(7, 7)));
        list.add(new ChessPiece("红兵1", Piece.RED_SOLDIER, Place.of(0, 6)));
        list.add(new ChessPiece("红兵2", Piece.RED_SOLDIER, Place.of(2, 6)));
        list.add(new ChessPiece("红兵3", Piece.RED_SOLDIER, Place.of(4, 6)));
        list.add(new ChessPiece("红兵4", Piece.RED_SOLDIER, Place.of(6, 6)));
        list.add(new ChessPiece("红兵5", Piece.RED_SOLDIER, Place.of(8, 6)));

        // 添加黑色棋子
        list.add(new ChessPiece("黑车1", Piece.BLACK_CAR, Place.of(0, 0)));
        list.add(new ChessPiece("黑马1", Piece.BLACK_HORSE, Place.of(1, 0)));
        list.add(new ChessPiece("黑象1", Piece.BLACK_ELEPHANT, Place.of(2, 0)));
        list.add(new ChessPiece("黑士1", Piece.BLACK_COUNSELOR, Place.of(3, 0)));
        list.add(new ChessPiece("黑将", Piece.BLACK_BOSS, Place.of(4, 0)));
        list.add(new ChessPiece("黑士2", Piece.BLACK_COUNSELOR, Place.of(5, 0)));
        list.add(new ChessPiece("黑象2", Piece.BLACK_ELEPHANT, Place.of(6, 0)));
        list.add(new ChessPiece("黑马2", Piece.BLACK_HORSE, Place.of(7, 0)));
        list.add(new ChessPiece("黑车2", Piece.BLACK_CAR, Place.of(8, 0)));

        list.add(new ChessPiece("黑炮1", Piece.BLACK_CANNON, Place.of(1, 2)));
        list.add(new ChessPiece("黑炮2", Piece.BLACK_CANNON, Place.of(7, 2)));
        list.add(new ChessPiece("黑卒1", Piece.BLACK_SOLDIER, Place.of(0, 3)));
        list.add(new ChessPiece("黑卒2", Piece.BLACK_SOLDIER, Place.of(2, 3)));
        list.add(new ChessPiece("黑卒3", Piece.BLACK_SOLDIER, Place.of(4, 3)));
        list.add(new ChessPiece("黑卒4", Piece.BLACK_SOLDIER, Place.of(6, 3)));
        list.add(new ChessPiece("黑卒5", Piece.BLACK_SOLDIER, Place.of(8, 3)));
        return list;
    }

}
```

什么是接口 (Interface)？

在 Java 中，接口是一种引用类型，它类似于类，但有几个关键区别。接口可以看作是一个完全抽象的类，它定义了一组方法和常量，但通常不提供方法的具体实现。一个类可以 `implements` (实现) 一个或多个接口，从而承诺提供接口中定义的所有方法的具体实现。

接口主要用于以下目的：

1.  **定义契约**：接口规定了实现它的类必须具有哪些行为（方法）。这就像一份合同，类签署了这份合同（实现接口），就必须履行合同中的条款（实现方法）。
2.  **实现多重继承**：Java 的类只支持单继承（一个类只能有一个父类），但一个类可以实现多个接口，这使得 Java 可以间接实现多重继承的效果。
3.  **实现抽象**：隐藏方法的具体实现，只暴露方法签名。
4.  **组织常量**：将相关的常量组织在一起。

---

结合 `ChessDefined.java` 进行分析

`ChessDefined.java` 文件就是一个接口的典型应用，尽管它主要使用了接口的部分特性。

```java
public interface ChessDefined {
    // ...
}
```

1. 常量集合

接口中声明的任何字段（变量）都默认是 `public`、`static` 和 `final` 的。这意味着它们是**常量**，一旦被赋值就不能再改变。

在 `ChessDefined.java` 中，你可以看到很多这样的常量定义：

```java
// 棋盘X轴范围 (public static final int RANGE_X = 9;)
int RANGE_X = 9;
// 棋盘Y轴范围 (public static final int RANGE_Y = 10;)
int RANGE_Y = 10;
// 棋盘尺寸 (public static final Dimension boardRect = ...)
Dimension boardRect = new Dimension(536, 638);
// 棋子宽度 (public static final int PIECE_WIDTH = 56;)
int PIECE_WIDTH = 56;
// ... 其他常量
```

将这些与棋盘定义相关的尺寸、坐标等数值作为常量放在一个接口里，有以下好处：

*   **集中管理**：所有配置信息都在一个地方，方便查找和修改。
*   **防止魔法数值**：在代码中直接使用 `ChessDefined.RANGE_X` 而不是硬编码的数字 `9`，使代码更易读、更易维护。

2. 静态方法 (Static Methods)

从 Java 8 开始，接口可以包含 `static` 方法。静态方法属于接口本身，而不属于任何实现该接口的类的实例。你可以直接通过接口名来调用它们。

在 `ChessDefined.java` 中，定义了几个静态工具方法：

```java
/**
 * 根据所属Place位置得到棋子相应坐标
 */
static Point convertPlaceToLocation(int x, int y) {
    return new Point(X_INIT + x * GRID_INTERVAL, Y_INIT + y * GRID_INTERVAL);
}

/**
 * 根据指定位置的点找到所属Place位置
 */
static Place convertLocationToPlace(Point point) {
    // ...
}

/**
 * 获取默认的一套棋盘棋子配置
 */
static java.util.List<ChessPiece> geneDefaultPieceSituation() {
    // ...
}
```

这些方法提供了与棋盘定义相关的功能，例如：

*   `convertPlaceToLocation`: 将棋盘的逻辑位置（如 `(0, 9)`）转换为屏幕上的像素坐标。
*   `convertLocationToPlace`: 将屏幕像素坐标转换回棋盘的逻辑位置。
*   `geneDefaultPieceSituation`: 生成一套标准的初始棋子布局。

将这些工具方法放在接口中，使得它们与相关的常量紧密地组织在一起，逻辑上非常清晰。其他类可以直接通过 `ChessDefined.convertPlaceToLocation(...)` 来调用，而无需创建接口的实例。

**值得一提的是**，`convertPlaceToLocation` 方法给棋盘缩放和棋子缩放提供了思路

```java
static Point convertPlaceToLocation(int x, int y) {
    return new Point(X_INIT + x * GRID_INTERVAL, Y_INIT + y * GRID_INTERVAL);
}
```

这里的`GRID_INTERVAL`如果可以根据窗口尺寸自动调节，就意味着棋子的坐标可以自动调整

### ChessPiece

ChessDefined.java

```java
static java.util.List<ChessPiece> geneDefaultPieceSituation() {
    List<ChessPiece> list = new ArrayList<>(32);
//List存储了ChessPiece的对象，实现了ChessPiece对象的集中创建、添加和管理
    // 添加红色棋子
    list.add(new ChessPiece("红車1", Piece.RED_CAR, Place.of(0, 9)));
    list.add(new ChessPiece("红馬1", Piece.RED_HORSE, Place.of(1, 9)));
    list.add(new ChessPiece("红相1", Piece.RED_ELEPHANT, Place.of(2, 9)));
    list.add(new ChessPiece("红仕1", Piece.RED_COUNSELOR, Place.of(3, 9)));
    list.add(new ChessPiece("红帅", Piece.RED_BOSS, Place.of(4, 9)));
    list.add(new ChessPiece("红仕2", Piece.RED_COUNSELOR, Place.of(5, 9)));
    list.add(new ChessPiece("红相2", Piece.RED_ELEPHANT, Place.of(6, 9)));
    list.add(new ChessPiece("红馬2", Piece.RED_HORSE, Place.of(7, 9)));
    list.add(new ChessPiece("红車2", Piece.RED_CAR, Place.of(8, 9)));

    list.add(new ChessPiece("红砲1", Piece.RED_CANNON, Place.of(1, 7)));
    list.add(new ChessPiece("红砲2", Piece.RED_CANNON, Place.of(7, 7)));
    list.add(new ChessPiece("红兵1", Piece.RED_SOLDIER, Place.of(0, 6)));
    list.add(new ChessPiece("红兵2", Piece.RED_SOLDIER, Place.of(2, 6)));
    list.add(new ChessPiece("红兵3", Piece.RED_SOLDIER, Place.of(4, 6)));
    list.add(new ChessPiece("红兵4", Piece.RED_SOLDIER, Place.of(6, 6)));
    list.add(new ChessPiece("红兵5", Piece.RED_SOLDIER, Place.of(8, 6)));

    // 添加黑色棋子
    list.add(new ChessPiece("黑车1", Piece.BLACK_CAR, Place.of(0, 0)));
    list.add(new ChessPiece("黑马1", Piece.BLACK_HORSE, Place.of(1, 0)));
    list.add(new ChessPiece("黑象1", Piece.BLACK_ELEPHANT, Place.of(2, 0)));
    list.add(new ChessPiece("黑士1", Piece.BLACK_COUNSELOR, Place.of(3, 0)));
    list.add(new ChessPiece("黑将", Piece.BLACK_BOSS, Place.of(4, 0)));
    list.add(new ChessPiece("黑士2", Piece.BLACK_COUNSELOR, Place.of(5, 0)));
    list.add(new ChessPiece("黑象2", Piece.BLACK_ELEPHANT, Place.of(6, 0)));
    list.add(new ChessPiece("黑马2", Piece.BLACK_HORSE, Place.of(7, 0)));
    list.add(new ChessPiece("黑车2", Piece.BLACK_CAR, Place.of(8, 0)));

    list.add(new ChessPiece("黑炮1", Piece.BLACK_CANNON, Place.of(1, 2)));
    list.add(new ChessPiece("黑炮2", Piece.BLACK_CANNON, Place.of(7, 2)));
    list.add(new ChessPiece("黑卒1", Piece.BLACK_SOLDIER, Place.of(0, 3)));
    list.add(new ChessPiece("黑卒2", Piece.BLACK_SOLDIER, Place.of(2, 3)));
    list.add(new ChessPiece("黑卒3", Piece.BLACK_SOLDIER, Place.of(4, 3)));
    list.add(new ChessPiece("黑卒4", Piece.BLACK_SOLDIER, Place.of(6, 3)));
    list.add(new ChessPiece("黑卒5", Piece.BLACK_SOLDIER, Place.of(8, 3)));
    return list;
}
```

来看看ChessPiece.java

```java
package cn.cpf.app.chess.swing;

import cn.cpf.app.chess.modal.Piece;
import cn.cpf.app.chess.modal.Place;
import lombok.ToString;

/**
 * 棋子类
 *
 * @author cpf
 */
@ToString //这也是Lombok库提供的一个注解，它的作用是编译时自动为ChessPiece生成toString()方法
public class ChessPiece extends JPiece {

    public final String name;

    public final Piece piece;

    public ChessPiece(String name, Piece piece, Place place) {
        super(piece, place);
        this.name = name;
        this.piece = piece;
    }
//这个ChessPiece类看起来很简洁，但其实浓缩了大量内容，Piece和Place是其中的核心
}
```

#### @ToString

`@ToString` 是 [Project Lombok](https://projectlombok.org/) 库提供的一个注解。

它的作用是在编译时自动为 `ChessPiece` 类生成一个 `toString()` 方法。这个方法会返回一个包含类名、以及所有字段名和值的字符串，方便在日志记录或调试时输出对象信息，从而避免了手动编写和维护样板代码。

#### **Piece**



## ChessMenuBar

ChessFrame.java

```java
...
// 添加菜单
ChessMenuBar menuBar = new ChessMenuBar();
menuBar.setVisible(true);
setJMenuBar(menuBar);
...
```

ChessMenuBar.java

```java
package cn.cpf.app.chess.swing;
import ...
/**
 * <b>Description : </b> 面板菜单
 * <p>
 * <b>created in </b> 2018/9/8
 * </p>
 *
 * @author CPF
 **/
@Slf4j //是一个由 Lombok 库提供的注解，全称 Simple Logging Facade for Java，即日志记录器，把它添加到类中，就会自动添加 private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ChessMenuBar.class);可以直接在类中使用名为log的静态常量 Logger 对象
public class ChessMenuBar extends JMenuBar {

    private static final long serialVersionUID = 1L;

    public void sendCommand(CommandExecutor.CommandType commandType) {
        Application.context().getCommandExecutor().sendCommand(commandType);
    }

    public ChessMenuBar() {
        addSettingMenu();
        addDebugMenu();
        addMenuToMenuBar("终止撤销或AI计算", e -> sendCommand(CommandExecutor.CommandType.SuspendCallBackOrAiRun));
    }

    private void addSettingMenu() {
        JMenu muSetting = new JMenu("设置");
        add(muSetting);

        addItemToMenu(muSetting, "重新开局", e -> {
            List<ChessPiece> list = ChessDefined.geneDefaultPieceSituation();
            Application.context().init(new Situation(list, new SituationRecord(), Application.config().getFirstPart(), LocalDateTime.now()));
        });

        muSetting.add(new JSeparator());

        addItemToMenu(muSetting, "保存棋局", e -> {
            try {
                Situation situation = Application.context().getSituation();
                final String str = JsonUtils.toJson(situation);
                String fileName = String.format("situation-%s-%s.chess.bin", situation.getSituationStartTime().toEpochSecond(ZoneOffset.of("+8")), LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMdd-HHmmss")));
                final String userDir = System.getProperty("user.dir");
                final File saveDir = new File(userDir + File.separator + "save");
                FileSystemUtils.insureFileDirExist(saveDir);
                File file = new File(saveDir.getPath() + File.separator + fileName);
                assert !file.exists() : "文件已存在";
                try (FileWriter writer = new FileWriter(file)) {
                    writer.write(str);
                    writer.flush();
                }
            } catch (IOException ioException) {
                ioException.printStackTrace();
            }
        });

        addItemToMenu(muSetting, "加载棋局", e -> {
            final String userDir = System.getProperty("user.dir");
            File file = new File(userDir + File.separator + "save/");
            if (!file.exists() || !file.isDirectory()) {
                file = file.getParentFile();
            }
            JFileChooser jfc = new JFileChooser(file);
            jfc.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);
            jfc.showOpenDialog(muSetting);
            File f = jfc.getSelectedFile();
            if (f != null) {
                try {
                    final String json = IoUtils.readFile(f).trim();
                    final Situation situation = JsonUtils.fromJson(json, Situation.class);
                    Application.context().init(situation);
                } catch (IOException ioException) {
                    ioException.printStackTrace();
                }
            }
        });

        muSetting.add(new JSeparator());

        /* 添加移动棋子动画选择框 */
        JCheckBoxMenuItem cm = new JCheckBoxMenuItem("移动棋子动画");
        addLambdaMouseListener(cm, e -> Application.config().setCartoon(cm.getState()));
        muSetting.add(cm);
        // 初始化值
        cm.setState(Application.config().isCartoon());

        muSetting.add(new JSeparator());

        /* 添加 AI 计算模式选择框 */
        JCheckBoxMenuItem checkMod = new JCheckBoxMenuItem("被将军时也可以乱动");
        addLambdaMouseListener(checkMod, e -> Application.config().setActiveWhenBeCheck(checkMod.getState()));
        muSetting.add(checkMod);
        // 初始化值
        checkMod.setState(Application.config().isActiveWhenBeCheck());

        muSetting.add(new JSeparator());

        /* 添加 AI 计算模式选择框 */
        JCheckBoxMenuItem aiCalcMod = new JCheckBoxMenuItem("多核并行计算");
        addLambdaMouseListener(aiCalcMod, e -> Application.config().setParallel(aiCalcMod.getState()));
        muSetting.add(aiCalcMod);
        // 初始化值
        aiCalcMod.setState(Application.config().isParallel());

        muSetting.add(new JSeparator());
        /* 添加游戏模式单选按钮组 */
        ButtonGroup playModalGroup = new ButtonGroup();
        JRadioButtonMenuItem rmManAi = new JRadioButtonMenuItem("人机对弈", true);
        JRadioButtonMenuItem rmManMan = new JRadioButtonMenuItem("人人对弈");
        JRadioButtonMenuItem rmAiAi = new JRadioButtonMenuItem("机机对弈");
        addLambdaMouseListener(rmManAi, e -> {
            AppConfig config = Application.config();
            config.setBlackPlayerType(PlayerType.COM);
            config.setRedPlayerType(PlayerType.PEOPLE);
        });
        addLambdaMouseListener(rmManMan, e -> {
            AppConfig config = Application.config();
            config.setBlackPlayerType(PlayerType.PEOPLE);
            config.setRedPlayerType(PlayerType.PEOPLE);
        });
        addLambdaMouseListener(rmAiAi, e -> {
            AppConfig config = Application.config();
            config.setBlackPlayerType(PlayerType.COM);
            config.setRedPlayerType(PlayerType.COM);
        });
        playModalGroup.add(rmManAi);
        playModalGroup.add(rmManMan);
        playModalGroup.add(rmAiAi);
        muSetting.add(rmManAi);
        muSetting.add(rmManMan);
        muSetting.add(rmAiAi);

        muSetting.add(new JSeparator());
        /* 设置难度单选按钮组 */
        ButtonGroup searchDeepBtnGroup = new ButtonGroup();
        final int searchDeepLevel = Application.config().getSearchDeepLevel();
        JRadioButtonMenuItem rmDeep4 = new JRadioButtonMenuItem("搜索深度-4", searchDeepLevel == 4);
        JRadioButtonMenuItem rmDeep6 = new JRadioButtonMenuItem("搜索深度-6", searchDeepLevel == 6);
        JRadioButtonMenuItem rmDeep8 = new JRadioButtonMenuItem("搜索深度-8", searchDeepLevel == 8);
        addLambdaMouseListener(rmDeep4, e -> Application.config().setSearchDeepLevel(4));
        addLambdaMouseListener(rmDeep6, e -> Application.config().setSearchDeepLevel(6));
        addLambdaMouseListener(rmDeep8, e -> Application.config().setSearchDeepLevel(8));
        searchDeepBtnGroup.add(rmDeep4);
        searchDeepBtnGroup.add(rmDeep6);
        searchDeepBtnGroup.add(rmDeep8);
        muSetting.add(rmDeep4);
        muSetting.add(rmDeep6);
        muSetting.add(rmDeep8);
        // 初始化
    }

    private void addDebugMenu() {
        JMenu muDebug = new JMenu("功能");
        add(muDebug);
        addItemToMenu(muDebug, "终止撤销或AI计算", e -> sendCommand(CommandExecutor.CommandType.SuspendCallBackOrAiRun));
        addItemToMenu(muDebug, "撤销一步", e -> sendCommand(CommandExecutor.CommandType.CallBackOneTime));
        addItemToMenu(muDebug, "持续撤销", e -> sendCommand(CommandExecutor.CommandType.SustainCallBack));
        addItemToMenu(muDebug, "AI计算一次", e -> sendCommand(CommandExecutor.CommandType.AiRunOneTime));
        addItemToMenu(muDebug, "AI持续运算", e -> sendCommand(CommandExecutor.CommandType.SustainAiRun));
        addItemToMenu(muDebug, "COM角色运行", e -> sendCommand(CommandExecutor.CommandType.SustainAiRunIfNextIsAi));
    }

    /**
     * 在菜单 JMenu 下添加一个选择项, 标签为 label, 点击触发事件 listener
     *
     * @param jMenu    菜单
     * @param label    标签
     * @param listener 触发执行逻辑
     */
    private void addItemToMenu(@NonNull JMenu jMenu, String label, @NonNull LambdaMouseListener listener) {
        JMenuItem menuItem = new JMenuItem(label);
        menuItem.addMouseListener(listener);
        jMenu.add(menuItem);
    }

    /**
     * 在当前菜单工具栏 下添加一个选择项, 标签为 label, 点击触发事件 listener
     *
     * @param label    标签
     * @param listener 触发执行逻辑
     */
    private void addMenuToMenuBar(String label, @NonNull LambdaMouseListener listener) {
        JMenuItem menuItem = new JMenuItem(label);
        menuItem.addMouseListener(listener);
        add(menuItem);
    }

    private void addLambdaMouseListener(Component component, @NonNull LambdaMouseListener listener) {
        component.addMouseListener(listener);
    }
}
```

### @Slf4j 便捷工具

`@Slf4j` 是一个由 Project Lombok 库提供的注解。

* **`@Slf4j` 是什么？**

它是一个方便的工具，可以在编译时自动为你的类生成一个 SLF4J (Simple Logging Facade for Java) 的日志记录器。

当你将 `@Slf4j` 注解添加到一个类上时，Lombok 会自动生成如下代码：

```java
private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(YourClassName.class);
```

这样，你就可以在类中直接使用一个名为 `log` 的静态常量 `Logger` 对象，而无需手动编写上述样板代码。

- **有什么好处？**

1.  **代码简洁**：无需在每个需要日志记录的类中手动声明 `Logger`，减少了大量重复代码。
2.  **提高可读性**：隐藏了日志记录器的初始化细节，使开发者能更专注于业务逻辑。
3.  **一致性与不易出错**：确保了日志记录器声明的一致性（`private static final`），并避免了因复制粘贴而导致 `getLogger()` 中类名错误的问题。

- **如何使用？**

1. **添加依赖**：在你的项目构建文件（如 Maven 的 `pom.xml`）中添加 Lombok 和 SLF4J 的依赖。

   ```xml
   <!-- Lombok -->
   <dependency>
       <groupId>org.projectlombok</groupId>
       <artifactId>lombok</artifactId>
       <version>1.18.32</version>
       <scope>provided</scope>
   </dependency>
   <!-- SLF4J API -->
   <dependency>
       <groupId>org.slf4j</groupId>
       <artifactId>slf4j-api</artifactId>
       <version>2.0.13</version>
   </dependency>
   <!-- SLF4J 的一个实现, 例如 Logback -->
   <dependency>
       <groupId>ch.qos.logback</groupId>
       <artifactId>logback-classic</artifactId>
       <version>1.5.6</version>
       <scope>runtime</scope>
   </dependency>
   ```

2. **IDE 支持**：确保你的 IDE（如 IntelliJ IDEA）安装了 Lombok 插件，以便 IDE 能够识别 Lombok 生成的代码，避免显示错误。

3. **在类上添加@注解**：

   ```java
   import lombok.extern.slf4j.Slf4j;
   
   @Slf4j
   public class MyClass {
       // ...
   }
   ```

4. **使用 `log` 对象记录日志：(以Application.java为例)**

   ```java
   @Slf4j
   public class Application {
   ...
       public static void main(String[] args) {
           EventQueue.invokeLater(() -> {
               try {
   ...
               } catch (Exception e) {
                   log.error("", e);
   //可以很方便地打印详细错误信息，是debug的好助手
           });
       }
   
   }
   ```



# Situation

来到Situation situation = new Situation(...);来解读situation类

## 解析Transient

```java
private static final long serialVersionUID = 1L;

/**
 * 棋子数组
 */
private final transient ChessPiece[][] pieceArrays;
/**
 * 红方boss, 单独标出
 */
@Getter
private transient ChessPiece redBoss;
/**
 * 黑方boss, 单独标出
 */
@Getter
private transient ChessPiece blackBoss;

@Getter
private transient int redPieceNum;

@Getter
private transient int blackPieceNum;
/**
 * 下棋记录
 */
@Getter
private final SituationRecord situationRecord;
@Getter
private final LocalDateTime situationStartTime;
/**
 * 活着的棋子列表
 */
@Getter
@SuppressWarnings("java:S1948")
private final List<ChessPiece> pieceList;
/**
 * 下一步行走的势力
 */
@Getter
private Part nextPart;
```

这个类的有些变量声明很特殊，使用了transient

`transient` 是 Java 中的一个关键字，用于修饰字段（成员变量）。它的主要作用是告诉 Java 序列化机制在序列化对象时忽略该字段。

当一个对象被序列化时（例如，写入文件或通过网络传输），默认情况下，它的所有非静态（non-static）和非瞬态（non-transient）字段都会被转换成字节流。当这个对象被反序列化时，这些字段会从字节流中恢复。

在 `Situation` 类中，`pieceArrays` 字段被声明为 `transient`，有以下几个可能的原因：

1.  **字段值可以派生**：`pieceArrays` 的内容可以在对象反序列化后根据其他字段（如 `pieceList`）重新计算和恢复。从构造函数中可以看出，`pieceArrays` 是根据传入的 `list`（后来成为 `pieceList`）初始化的。因此，只序列化 `pieceList` 就足够了，这样可以减小序列化后文件的大小，并且在反序列化时重新构建 `pieceArrays`。

2.  **字段类型不可序列化**：`pieceArrays` 是一个 `ChessPiece[][]` 类型的数组。如果 `ChessPiece` 类没有实现 `java.io.Serializable` 接口，那么尝试序列化 `Situation` 对象将会抛出 `java.io.NotSerializableException` 异常。`ChessPiece` 似乎是一个 UI 组件（位于 `swing` 包下），UI 组件通常包含对图形界面系统资源的引用，这些资源是不可序列化的。因此，将 `pieceArrays` 标记为 `transient` 是必需的，以避免序列化失败。

3.  **安全或临时数据**：该字段可能包含一些敏感信息或仅在运行时有效的临时状态，不应该被持久化。

总结来说，在当前代码中，`pieceArrays` 被标记为 `transient` 主要是因为它是一个与 UI 相关的、不可序列化的数据结构，并且它的状态可以从其他被序列化的字段（如 `pieceList`）中恢复。






简化方式:
1\) 通过 `import` 缩短类名，只写 `MainService.class`。  
2\) 在基类里增加一个更短的辅助方法 (例如 `svc()` / `s()`)。  
3\) 在子类里缓存成字段，后续直接用字段，不再每次 `getService(...)`。

下面给出改造示例。

`src/com/intellij/window/service/MultiServiceWindow.java`  
说明: 增加 `svc()` 简化调用，创建时自动 `init()`，统一释放。
```java
java
package com.intellij.window.service;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public abstract class MultiServiceWindow extends JFrame {

    private final Map<Class<? extends AbstractService>, AbstractService> services = new HashMap<>();

    @SafeVarargs
    protected MultiServiceWindow(String title, Dimension size, boolean resizable,
                                 Class<? extends AbstractService>... serviceClasses) {
        super(title);
        this.setSize(size);
        this.setResizable(resizable);
        for (Class<? extends AbstractService> cls : serviceClasses) {
            try {
                AbstractService s = cls.getDeclaredConstructor().newInstance();
                try { s.init(); } catch (Exception ignore) {}
                services.put(cls, s);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        this.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
    }

    protected <T extends AbstractService> T getService(Class<T> cls) {
        return cls.cast(services.get(cls));
    }

    // 简化调用: svc(MainService.class)
    protected <T extends AbstractService> T svc(Class<T> cls) {
        return getService(cls);
    }

    protected abstract void initWindowContent();

    protected void disposeServices() {
        services.values().forEach(s -> {
            try { s.dispose(); } catch (Exception ignore) {}
        });
        services.clear();
    }
}
```

`src/com/intellij/window/MainWindow.java`  
说明: 缓存成字段，后续直接用，避免重复写 `svc(MainService.class)`。
```java
java
package com.intellij.window;

import com.intellij.window.service.MultiServiceWindow;
import com.intellij.window.service.MainService;
import com.intellij.window.service.WelcomeService;

import javax.swing.*;
import java.awt.*;

public class MainWindow extends MultiServiceWindow {

    private final MainService main;
    private final WelcomeService welcome;

    public MainWindow(String name, String path) {
        super("项目: " + name, new Dimension(1000, 600), true,
              MainService.class, WelcomeService.class);
        this.main = svc(MainService.class);
        this.welcome = svc(WelcomeService.class);
        main.setPath(path);
        initWindowContent();
    }

    @Override
    protected void initWindowContent() {
        JPanel panel = new JPanel(new FlowLayout());
        JButton runBtn = new JButton("Run");
        runBtn.addActionListener(e -> main.runButtonAction());
        JButton buildBtn = new JButton("Build");
        buildBtn.addActionListener(e -> main.buildButtonAction());
        JButton welcomeBtn = new JButton("Welcome");
        welcomeBtn.addActionListener(e -> welcome.openWelcome());
        panel.add(runBtn);
        panel.add(buildBtn);
        panel.add(welcomeBtn);
        setContentPane(panel);
    }

    public void disposeAll() {
        disposeServices();
    }
}
```

简化方式:
1\) 通过 `import` 缩短类名，只写 `MainService.class`。  
2\) 在基类里增加一个更短的辅助方法 (例如 `svc()` / `s()`)。  
3\) 在子类里缓存成字段，后续直接用字段，不再每次 `getService(...)`。

下面给出改造示例。

`src/com/intellij/window/service/MultiServiceWindow.java`  
说明: 增加 `svc()` 简化调用，创建时自动 `init()`，统一释放。
```java
java
package com.intellij.window.service;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public abstract class MultiServiceWindow extends JFrame {

    private final Map<Class<? extends AbstractService>, AbstractService> services = new HashMap<>();

    @SafeVarargs
    protected MultiServiceWindow(String title, Dimension size, boolean resizable,
                                 Class<? extends AbstractService>... serviceClasses) {
        super(title);
        this.setSize(size);
        this.setResizable(resizable);
        for (Class<? extends AbstractService> cls : serviceClasses) {
            try {
                AbstractService s = cls.getDeclaredConstructor().newInstance();
                try { s.init(); } catch (Exception ignore) {}
                services.put(cls, s);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        this.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
    }

    protected <T extends AbstractService> T getService(Class<T> cls) {
        return cls.cast(services.get(cls));
    }

    // 简化调用: svc(MainService.class)
    protected <T extends AbstractService> T svc(Class<T> cls) {
        return getService(cls);
    }

    protected abstract void initWindowContent();

    protected void disposeServices() {
        services.values().forEach(s -> {
            try { s.dispose(); } catch (Exception ignore) {}
        });
        services.clear();
    }
}
```

`src/com/intellij/window/MainWindow.java`  
说明: 缓存成字段，后续直接用，避免重复写 `svc(MainService.class)`。
```java
java
package com.intellij.window;

import com.intellij.window.service.MultiServiceWindow;
import com.intellij.window.service.MainService;
import com.intellij.window.service.WelcomeService;

import javax.swing.*;
import java.awt.*;

public class MainWindow extends MultiServiceWindow {

    private final MainService main;
    private final WelcomeService welcome;

    public MainWindow(String name, String path) {
        super("项目: " + name, new Dimension(1000, 600), true,
              MainService.class, WelcomeService.class);
        this.main = svc(MainService.class);
        this.welcome = svc(WelcomeService.class);
        main.setPath(path);
        initWindowContent();
    }

    @Override
    protected void initWindowContent() {
        JPanel panel = new JPanel(new FlowLayout());
        JButton runBtn = new JButton("Run");
        runBtn.addActionListener(e -> main.runButtonAction());
        JButton buildBtn = new JButton("Build");
        buildBtn.addActionListener(e -> main.buildButtonAction());
        JButton welcomeBtn = new JButton("Welcome");
        welcomeBtn.addActionListener(e -> welcome.openWelcome());
        panel.add(runBtn);
        panel.add(buildBtn);
        panel.add(welcomeBtn);
        setContentPane(panel);
    }

    public void disposeAll() {
        disposeServices();
    }
}
```