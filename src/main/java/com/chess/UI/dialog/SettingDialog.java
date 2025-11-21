package com.chess.UI.dialog;

import com.chess.UI.service.AbstractService;
import com.chess.UI.window.AbstractWindow;

import java.awt.*;

public class SettingDialog extends AbstractDialog<AbstractService>{
    public SettingDialog(AbstractWindow<?> parent) {
        super(parent, "设置", new Dimension(500,600),AbstractService.class);
    }

    protected void initDialogContent() {

    }
}
