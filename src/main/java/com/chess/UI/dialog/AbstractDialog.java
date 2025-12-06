package com.chess.UI.dialog;

import com.chess.UI.service.AbstractService;
import com.chess.UI.window.AbstractWindow;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * 当前项目中所有对话框的顶层抽象类
 */
public abstract class AbstractDialog<R extends AbstractService> extends JDialog {

    //默认关闭行为
    protected Consumer<AbstractDialog<?>> closeAction = Window::dispose;
    //对话框中所有的组件表，方便业务层快速获取对应组件
    private final Map<String, Component> componentMap = new HashMap<>();
    //对话框的业务层实现
    protected R service;

    public AbstractDialog(AbstractWindow parent, String title, Dimension size, Class<R> clazz){
        super(parent, title, true);   //对话框默认情况下都采用这种模式
        this.setSize(size);                 //对话框的大小默认情况下无法进行修改
        this.setResizable(false);
        this.setLocation(this.calculateCenter());  //对话框也要相对于当前窗口进行居中
        this.setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        this.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                AbstractDialog.this.closeDialog();
            }
        });
        this.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                closeAction.accept(AbstractDialog.this);
            }
        });
        //设定对话框的业务层，直接反射创建并完成配置
        try {
            this.service = clazz.getConstructor().newInstance();
            this.service.setDialog(this, componentMap::get);
        } catch (ReflectiveOperationException e) {
            System.out.println(e.getMessage());
        }
    }

    public AbstractDialog(AbstractDialog parent, String title, Dimension size, Class<R> clazz){
        super(parent, title, true);   //对话框默认情况下都采用这种模式
        this.setSize(size);                 //对话框的大小默认情况下无法进行修改
        this.setResizable(false);
        this.setLocation(this.calculateCenter());  //对话框也要相对于当前窗口进行居中
        this.setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        this.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                AbstractDialog.this.closeDialog();
            }
        });
        this.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                closeAction.accept(AbstractDialog.this);
            }
        });
        //设定对话框的业务层，直接反射创建并完成配置
        try {
            this.service = clazz.getConstructor().newInstance();
            this.service.setDialog(this, componentMap::get);
        } catch (ReflectiveOperationException e) {
            System.out.println(e.getMessage());
        }
    }

    /**
     * 关闭当前窗口
     */
    protected void setCloseAction(Consumer<AbstractDialog<?>> closeAction){
        this.closeAction = closeAction;
    }

    public void closeDialog() {
        this.dispose();
    }

    public void hideDialog(){
        super.setVisible(false);
    }

    public void openDialog() {
        super.setVisible(true);
    }

    /**
     * 一律只能用我们自己的openDialog()方法展示对话框，原本的可见性设置直接封掉
     */
    @Override
    public void setVisible(boolean b) {
        throw new UnsupportedOperationException("请使用openDialog()方法展示对话框！");
    }

    /**
     * 计算当前对话框的居中位置，对话框的居中是相对于窗口的，所以说不能向像窗口那样计算
     * 我们要拿到窗口的位置，然后计算窗口的中心位置再减去对话框的尺寸，就是居中位置了
     * @return 对话框居中位置
     */
    private Point calculateCenter(){
        Point windowPoint = this.getParent().getLocation();
        Dimension windowSize = this.getParent().getSize();
        int x = (int) (windowPoint.getX() + windowSize.getWidth() / 2 - this.getWidth() / 2.0);
        int y = (int) (windowPoint.getY() + windowSize.getHeight() / 2 - this.getHeight() / 2.0);
        return new Point(x, y);
    }

    /**
     * 原版的组件添加方法太不方便了，要写很多行代码，这里调整一下
     * @param component 待添加的组件
     * @param consumer 组件配置在这里写
     */
    protected <T extends Container> void addComponent(T component, Consumer<T> consumer){
        if(consumer != null)
            consumer.accept(component);
        this.add(component);
    }

    protected <T extends Component> void addComponent(Container target, String name, T component, String constrains, Consumer<T> consumer){
        if(consumer != null)
            consumer.accept(component);
        this.componentMap.put(name, component);
        target.add(component,constrains);
    }

    protected <T extends Component> void addComponent(Container target, String name, T component, String constrains){
        this.componentMap.put(name, component);
        target.add(component,constrains);
    }

    protected <T extends Component> void addComponent(Container target, String name, T component, Object constrains){
        this.componentMap.put(name, component);
        target.add(component,constrains);
    }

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
}

