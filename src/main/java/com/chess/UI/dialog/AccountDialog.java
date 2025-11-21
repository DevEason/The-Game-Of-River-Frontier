package com.chess.UI.dialog;

import com.chess.UI.service.LoginService;
import com.chess.UI.window.AbstractWindow;

import java.awt.*;

public class AccountDialog extends AbstractDialog<LoginService>{
    public AccountDialog(AbstractWindow<?> parent) {
        super(parent, "账户", new Dimension(400,600),LoginService.class);
        initDialogContent();
    }

    protected void initDialogContent() {

    }
}
