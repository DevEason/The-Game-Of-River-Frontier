package com.chess.UI.service;

import com.chess.UI.component.panel.AbstractPanel;
import com.chess.UI.dialog.AbstractDialog;
import com.chess.UI.window.AbstractWindow;

import java.awt.*;
import java.util.function.Function;

/**
 * AbstractService是所有窗口业务层实现的顶层抽象。
 * 这个类只进行各项实际业务处理，不负责UI相关内容，特别要求：
 * - 不能编写任何构造方法
 * 开始享用吧！
 */
public abstract class AbstractService {

    private AbstractWindow<? extends AbstractService> window;
    private AbstractPanel<? extends AbstractService> panel;
    private AbstractDialog<? extends AbstractService> dialog;
    private Function<String, Component> componentGetter;
//    private static Map<String,Component> componentMap;

    public Boolean isVisitor;

    /**
     * 方便AbstractWindows进行服务配置，快速指定当前Service所属的窗口。
     * @param window 当前业务层所属窗口
     */
    public final void setWindow(AbstractWindow<? extends AbstractService> window, Function<String, Component> componentGetter) {
        this.window = window;
        this.componentGetter = componentGetter;
    }

    /**
     * 方便AbstractPanel进行服务配置，快速指定当前Service所属的组件。
     * @param panel 当前业务层所属窗口
     */
    public final void setPanel(AbstractPanel<? extends AbstractService> panel, Function<String, Component> componentGetter) {
        this.panel = panel;
        this.componentGetter = componentGetter;
    }

    /**
     * 方便AbstractDialog进行服务配置，快速指定当前Service所属的组件。
     * @param dialog 当前业务层所属对话框
     */
    public final void setDialog(AbstractDialog<? extends AbstractService> dialog, Function<String, Component> componentGetter) {
        this.dialog = dialog;
        this.componentGetter = componentGetter;
    }

//    public final void setComponentMap(Map<String,Component> componentMap){
//        this.componentMap = componentMap;
//    }
//
//    /**
//     * 通过组件名称，快速得到对应组件对象
//     * @param componentName 组件名称
//     * @return 组件对象
//     */
//    @SuppressWarnings("unchecked")
//    protected final <T extends Component> T getComponent(String componentName){
//        return (T) this.componentGetter.apply(componentName);
//    }
//
//    /**
//     * 通过组件对象，快速得到对应组件名称
//     * @param component 组件对象
//     * @return 组件名称
//     */
//    public String getComponentName(Component component){
//        for (Map.Entry<String, Component> entry : componentMap.entrySet()) {
//            if (entry.getValue() == component) {
//                return entry.getKey();
//            }
//        }
//        return null;
//    }

    /**
     * 获取当前业务实现的所属窗口
     * @return 窗口
     */
    protected final AbstractWindow<? extends AbstractService> getWindow(){
        return this.window;
    }

    /**
     * 获取当前业务实现的所属面板
     * @return 面板
     */
    protected final AbstractPanel<? extends AbstractService> getPanel(){
        return this.panel;
    }

    protected final AbstractDialog<? extends AbstractService> getDialog(){
        return this.dialog;
    }
}
