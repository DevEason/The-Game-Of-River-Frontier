package com.chess.UI.dialog;

import com.chess.UI.window.AbstractWindow;

import java.awt.*;

public class LoginOrRegisterDialog extends AbstractDialog{
    public LoginOrRegisterDialog(AbstractWindow parent, String title) {
        super(parent, title, new Dimension(500,300));
        initDialogContent();
    }

    @Override
    protected void initDialogContent() {

    }
}
