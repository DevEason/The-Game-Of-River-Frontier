package com.chess.UI.dialog;

import com.chess.UI.component.contentPane.AccountContentPane;
import com.chess.UI.service.AccountService;
import com.chess.UI.window.AbstractWindow;

import java.awt.*;

public class AccountDialog extends AbstractDialog<AccountService>{
    public AccountDialog(AbstractWindow<?> parent) {
        super(parent, "账户", new Dimension(500,700), AccountService.class);
        initDialogContent();
    }

    protected void initDialogContent() {
        setContentPane(new AccountContentPane());
    }
}
