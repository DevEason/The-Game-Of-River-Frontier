package com.chess.UI.window;

import com.chess.UI.service.WebsiteService;

import java.awt.*;

public class WebsiteWindow extends AbstractWindow<WebsiteService> {

    protected WebsiteWindow(String title, Dimension defaultSize, boolean resizeable, Class<WebsiteService> clazz) {
        super(title, defaultSize, resizeable, clazz);
    }

    @Override
    protected void initWindowContent() {

    }
}
