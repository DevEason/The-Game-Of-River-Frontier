package com.chess.UI.window;

import com.chess.Game.Model.ChessBoard;
import com.chess.Game.Model.Piece;
import com.chess.Game.Model.Place;
import com.chess.UI.component.otherComponents.PieceComponent;
import com.chess.UI.service.AbstractService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * AbstractWindow 是当前项目中，所有窗口的顶层抽象类，继承自JFrame类。
 * 考虑到我们的窗口功能复杂，所以：
 * - 窗口内只需要编写组件部分，仅包括UI相关内容。
 * - 每个窗口都有一个对应的Service来对各项功能进行具体实现。
 * - 与管理类这种底层操作相关的，只能由Service来交互。
 * 因此，我们在编写窗口的时候需要分三层来写，这样逻辑会更加清晰一些，比如：
 * - HistoryWindow <-> HistoryService <-> Manager、Tools
 * - GameWindow <-> GameService <-> Manager、Tools
 */
public abstract class AbstractWindow <R extends AbstractService> extends JFrame {
    //窗口的默认关闭行为
    protected Consumer<AbstractWindow<?>> closeAction = Window::dispose;
    //窗口的业务层实现
    protected R service;
    //当前窗口中所有的组件表，方便业务层快速获取对应组件
    private final Map<String, Component> componentMap = new HashMap<>();
    // 可选：供绝对布局使用的缩放因子
    protected double uiScale = 1.0;

    /**
     * 所有继承自此类实现的窗口，都需要添加以下几个参数，用于快速设定窗口必要属性
     * @param title 窗口标题
     * @param defaultSize 默认大小
     * @param resizeable 是否可以修改大小
     */
    protected AbstractWindow(String title, Dimension defaultSize, boolean resizeable, Class<R> clazz){
        //首先设定窗口的标题、图标、默认大小、是否可修改大小
        this.setTitle(title);
        this.setIconImage(Toolkit.getDefaultToolkit().getImage(getClass().getResource("/image/AppIcon.png")));

        // 关键修改：仅在超出工作区时按比例缩小，避免把小窗放大
        GraphicsConfiguration gc = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getDefaultScreenDevice().getDefaultConfiguration();
        Rectangle screenBounds = gc.getBounds();
        Insets insets = Toolkit.getDefaultToolkit().getScreenInsets(gc);
        int workX = screenBounds.x + insets.left;
        int workY = screenBounds.y + insets.top;
        int workW = screenBounds.width - insets.left - insets.right;
        int workH = screenBounds.height - insets.top - insets.bottom;

        int targetW = defaultSize.width;
        int targetH = defaultSize.height;
        double scaleW = (double) workW / defaultSize.width;
        double scaleH = (double) workH / defaultSize.height;
        double scale = Math.min(scaleW, scaleH);

        if (scale < 1.0) { // 仅缩小
            targetW = (int) Math.floor(defaultSize.width * scale);
            targetH = (int) Math.floor(defaultSize.height * scale);
            uiScale = scale; // 缩小时提供缩放因子
        } else {
            uiScale = 1.0;   // 不缩放时为 1
        }

        //尺寸与是否可调整
        this.setSize(targetW, targetH);
        this.setResizable(resizeable);

        //在工作区内居中放置
        int x = workX + (workW - targetW) / 2;
        int y = workY + (workH - targetH) / 2;
        this.setLocation(Math.max(x, workX), Math.max(y, workY));

        //计算提供给绝对布局使用的缩放因子（与设计尺寸相比）
        uiScale = Math.min((double) targetW / defaultSize.width, (double) targetH / defaultSize.height);

        //这里我们将窗口设计成点击X号不直接关闭，由子类来决定是直接关闭还是做一些其他的事情
        this.setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        this.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                closeAction.accept(AbstractWindow.this);
            }
        });

        //最后设定窗口的业务层，直接反射创建并完成配置
        try {
            this.service = clazz.getConstructor().newInstance();
            this.service.setWindow(this, componentMap::get);
        } catch (ReflectiveOperationException e) {
            System.out.println(e.getMessage());
        }
        //至此，构造方法中对窗口的基本内容初始化完成
    }

    //供绝对布局时便捷缩放位置与尺寸
    protected Point scalePoint(Point p) {
        return new Point((int) Math.round(p.x * uiScale), (int) Math.round(p.y * uiScale));
    }
    protected Dimension scaleSize(Dimension d) {
        return new Dimension((int) Math.round(d.width * uiScale), (int) Math.round(d.height * uiScale));
    }

    /**
     * 传入外部长宽与窗口（内部）长宽，计算中心位置，用于窗口居中位置计算
     * @param outerWidth 外部宽度（如屏幕宽度）
     * @param outerHeight 外部高度（如屏幕高度）
     * @param innerWidth 外部宽度（如屏幕宽度）
     * @param innerHeight 外部高度（如屏幕高度）
     * @return 居中位置
     */
    private Point calculateCenter(double outerWidth, double outerHeight, double innerWidth, double innerHeight){
        int x = (int) ((outerWidth - innerWidth) / 2);
        int y = (int) ((outerHeight - innerHeight) / 2);
        return new Point(x, y);
    }

    /**
     * 关闭当前窗口
     */
    protected void setCloseAction(Consumer<AbstractWindow<?>> closeAction){
        this.closeAction = closeAction;
    }

    public final void hideWindow(){
        super.setVisible(false);
    }

    /**
     * 打开当前窗口: 直接展示当前窗口
     */
    public final void openWindow(){
        super.setVisible(true);
    }

    /**
     * 一律只能用我们自己的openWindow()方法展示窗口，原本的可见性设置直接封掉
     */
    @Override
    public final void setVisible(boolean b) {
        throw new UnsupportedOperationException("请使用openWindow()方法展示窗口！");
    }

    /**
     * 窗口初始化方法，也就是窗口内部该有什么组件，该怎么放，所有的组件初始化操作都在这里实现
     * 一般放在构造方法中调用，而具体的调用时机由子类决定
     */
    protected abstract void initWindowContent();

    /**
     * 根据组件名称获取对应组件，并自动转换为对应类型
     * 使用的是Map工具的key和value一一对应的特性
     * @param componentName 组件名称
     * @return 组件
     */
    @SuppressWarnings("unchecked")
    public final <T extends Component> T getComponent(String componentName){
        return (T) componentMap.get(componentName);
    }

    /**
     * 原版的组件添加方法太不方便了，要写很多行代码，这里写个更方便的方法。
     * 例如，本来应该这样写：
     * <pre>
     *     JButton button = new JButton();
     *     button.setLabel("我是按钮");
     *     button.setSize(100, 200);
     *     button.setLocation(200, 200);
     *     this.add(button);
     * </pre>
     * 现在可以写成：
     * <pre>
     *     this.addComponent("welcome.button.test", new JButton(), button -> {
     *          button.setLabel("我是按钮");
     *          button.setSize(100, 200);
     *          button.setLocation(200, 200);
     *     });
     * </pre>
     * 集组件配置、添加组件到容器、添加到组件表一步到位。
     * @param name 组件的名称
     * @param component 待添加的组件
     * @param constraints 组件约束
     * @param consumer 组件配置在这里写
     */
    protected final <T extends Component> void addComponent(String name, T component, String constraints, Consumer<T> consumer){
        if(consumer != null)
            consumer.accept(component);
        this.componentMap.put(name, component);
        this.add(component, constraints);
    }

    /**
     * 此方法是对指定的容器执行上述操作，用法相同。
     * @param target 指定容器
     * @param name 组件的名称
     * @param component 待添加的组件
     * @param constrains 组件约束
     * @param consumer 组件配置在这里写
     */
    protected <T extends Component> void addComponent(Container target, String name, T component, String constrains, Consumer<T> consumer){
        if(consumer != null)
            consumer.accept(component);
        this.componentMap.put(name, component);
        target.add(component,constrains);
    }

    /**
     * 此方法是对指定的容器执行上述操作，支持组件约束，用法相同。
     * @param target 指定容器
     * @param name 组件的名称
     * @param component 待添加的组件
     * @param constraints 组件约束
     * @param consumer 组件配置在这里写
     */
    protected <T extends Component> void addComponent(Container target, String name, T component, Object constraints, Consumer<T> consumer){
        if(consumer != null)
            consumer.accept(component);
        this.componentMap.put(name, component);
        target.add(component, constraints);
    }

    /**
     * 此方法是对指定的容器执行上述操作，支持组件约束，用法相同。
     * @param target 指定容器
     * @param name 组件的名称
     * @param component 待添加的组件
     * @param location 组件绝对位置
     * @param size 组件大小
     * @param consumer 组件配置在这里写
     */
    protected <T extends Component> void addComponent(Container target, String name, T component, Point location, Dimension size, Consumer<T> consumer){
        if(consumer != null)
            consumer.accept(component);
        this.componentMap.put(name, component);
        component.setBounds(location.x,location.y,size.width,size.height);
        target.add(component);
    }

    /**
     * 此方法是对指定的容器执行上述操作，支持组件约束，用法相同。
     * @param target 指定容器
     * @param name 组件的名称
     * @param component 待添加的组件
     * @param constraints 组件约束
     */
    protected <T extends Component> void addComponent(Container target, String name, T component, Object constraints){
        this.componentMap.put(name, component);
        target.add(component, constraints);
    }


    protected void addPiece(Container target, Piece piece){
        this.componentMap.put(piece.name(), piece.pieceComponent);
        Point p = ChessBoard.convertPlaceToPoint(piece.defaultPlace);
        piece.pieceComponent.setLocation(p.x - ChessBoard.PIECE_RADIUS, p.y - ChessBoard.PIECE_RADIUS);
        piece.pieceComponent.setSize(new Dimension(ChessBoard.PIECE_DIAMETER,ChessBoard.PIECE_DIAMETER));

        target.add(piece.pieceComponent);
    }

    /**
     * 不添加组件到当前容器，仅仅将组件添加到组件表中进行管理
     * @param name 组件名称
     * @param component 组件
     */
    protected final <T extends Component> void mapComponent(String name, T component){
        this.componentMap.put(name, component);
    }
}