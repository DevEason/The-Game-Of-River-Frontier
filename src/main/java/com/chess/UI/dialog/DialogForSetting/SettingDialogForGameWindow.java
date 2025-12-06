package com.chess.UI.dialog.DialogForSetting;

import com.chess.UI.dialog.AbstractDialog;
import com.chess.UI.service.GameService;
import com.chess.UI.window.GameWindow;

import java.awt.*;

public class SettingDialogForGameWindow extends AbstractDialog<GameService> {
    GameWindow parent;
    public SettingDialogForGameWindow(GameWindow parent){
        this.parent = parent;
        super(parent,"游戏设置",new Dimension(400, 500), GameService.class);
        initDialog();
    }
    private void initDialog(){

    }
}
