package com.chess.UI.window;

import com.chess.UI.service.HistoryService;

import java.awt.*;

import static com.chess.UI.window.EntryWindow.getEntryWindow;

public class HistoryWindow extends AbstractWindow<HistoryService> {
    /**
     * 所有继承自此类实现的窗口，都需要添加以下几个参数，用于快速设定窗口必要属性
     *
     * @param title       窗口标题
     * @param defaultSize 默认大小
     * @param resizeable  是否可以修改大小
     * @param clazz
     */
    public HistoryWindow() {
        super("历史战绩", new Dimension(1000,800), false, HistoryService.class);
    }

    @Override
    protected boolean onClose() {
        getEntryWindow().openWindow();
        return true;
    }

    @Override
    protected void initWindowContent() {

    }
}
