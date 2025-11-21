package com.chess.UI.dialog;

import com.chess.UI.window.AbstractWindow;

import java.awt.*;

public class SettingDialog extends AbstractDialog{
    public SettingDialog(AbstractWindow<?> parent) {
        super(parent, "设置", new Dimension(500,600));
    }

    @Override
    protected void initDialogContent() {

    }
}
