package com.chess.UI.window;

import com.chess.UI.service.EntryService;

import java.awt.*;

public class EntryWindow extends AbstractWindow<EntryService>{
    public EntryWindow(String title, Dimension defaultSize, boolean resizeable, Class clazz) {
        super("中国象棋欢迎你~", new Dimension(600,400), false, EntryService.class);
    }

    @Override
    protected boolean onClose() {
        return false;
    }

    @Override
    protected void initWindowContent() {

    }
}
