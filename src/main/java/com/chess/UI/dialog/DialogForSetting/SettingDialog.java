package com.chess.UI.dialog.DialogForSetting;

import com.chess.Game.Data;
import com.chess.UI.component.otherComponents.universalContentPane;
import com.chess.UI.dialog.AbstractDialog;
import com.chess.UI.service.AbstractService;
import com.chess.UI.window.AbstractWindow;

import java.awt.*;

public class SettingDialog extends AbstractDialog<AbstractService> {
    public SettingDialog(AbstractWindow<?> parent) {
        super(parent, "设置", new Dimension(500,600),AbstractService.class);
        initDialogContent();
    }

    protected void initDialogContent() {
        setContentPane(new universalContentPane(Data.AccountInfo.Skin.Wooden_Background,
                "设置","黑体",40,50,500,600,40,1));
    }
}
