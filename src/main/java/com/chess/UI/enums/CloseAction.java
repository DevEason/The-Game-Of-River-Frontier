package com.chess.UI.enums;

import com.chess.UI.window.AbstractWindow;

import java.awt.*;
import java.util.function.Consumer;

/**
 * 预定义的窗口关闭行为
 * 不同窗口的关闭行为都不一样
 * 在此统一定义窗口关闭行为
 * 方便AbstractWindow把默认关闭行为存储为变量
 * 并方便子类随时修改和调用
 */
public enum CloseAction {
    DISPOSE(Window::dispose),    //调用窗口的dispose方法
    EXIT(_ -> System.exit(0));   //调用窗口的退出方法

    private final Consumer<AbstractWindow<?>> action;
    CloseAction(Consumer<AbstractWindow<?>> action){
        this.action = action;
    }

    public void doAction(AbstractWindow<?> window){
        action.accept(window);
    }
}
