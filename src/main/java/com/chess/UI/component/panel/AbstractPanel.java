package com.chess.UI.component.panel;

import com.chess.UI.service.AbstractService;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class AbstractPanel <R extends AbstractService> extends JPanel {
    //业务层实现
    protected R service;
    //当前面板所有的组件表，方便业务层快速获取对应组件
    private final Map<String, Component> componentMap = new HashMap<>();

    @SuppressWarnings("unchecked")
    public final <T extends Component> T getComponent(String componentName){
        return (T) componentMap.get(componentName);
    }

    protected <T extends Component> void addComponent(String name, T component, String constrains, Consumer<T> consumer){
        if(consumer != null)
            consumer.accept(component);
        componentMap.put(name, component);
        add(component,constrains);
    }

    protected <T extends Component> void addComponent(String name, T component, String constrains){
        componentMap.put(name, component);
        add(component,constrains);
    }

    public AbstractPanel(Dimension defaultSize, Class<R> clazz) {
        setSize(defaultSize);
        //设定面板的业务层，直接反射创建并完成配置
        try {
            this.service = clazz.getConstructor().newInstance();
            this.service.setPanel(this, componentMap::get);
        } catch (ReflectiveOperationException e) {
            System.out.println(e.getMessage());
        }
    }
}
