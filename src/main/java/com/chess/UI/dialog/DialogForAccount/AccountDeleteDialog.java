package com.chess.UI.dialog.DialogForAccount;

import com.chess.Game.Data;
import com.chess.UI.component.JField.BetterPasswordField;
import com.chess.UI.component.button.BetterButton;
import com.chess.UI.component.otherComponents.universalContentPane;
import com.chess.UI.dialog.AbstractDialog;
import com.chess.UI.service.AccountService;
import com.chess.UI.window.EntryWindow;
import com.chess.UI.window.LoginWindow;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

public class AccountDeleteDialog extends AbstractDialog<AccountService> {
    private final AbstractDialog<?> parent;
    public AccountDeleteDialog(AbstractDialog<?> parent) {
        super(parent, "注销账号", new Dimension(600,300), AccountService.class);
        this.parent = parent;
        SwingUtilities.invokeLater(this::initDialogContent);
    }

    private void initDialogContent(){
        setContentPane(new universalContentPane(Data.AccountInfo.Skin.Wooden_Background,
                "注销账号","黑体",40,50,600,300,40,1, universalContentPane.BgPhoto.ZhuZi));
        setLayout(new MigLayout("insets 0","3%[33%]2%[24%]2%[33%]3%","35%[20%]15%[20%]10%"));
        addComponent(this, "entryWindow.accountDialog.accountDeleteDialog.JLabel.enterCurrentPassword",
            new JLabel("请输入当前账户密码", SwingConstants.CENTER), "cell 0 0, grow, center",
            label -> {
                label.setFont(new Font("黑体", Font.BOLD, 20));
                label.setForeground(Color.BLACK);
            }
        );
        addComponent(this,"entryWindow.accountDialog.accountDeleteDialog.betterPasswordField.enterPassword",
            new BetterPasswordField(true),"cell 1 0, span 2 1, grow");
        addComponent(this,"entryWindow.accountDialog.accountDeleteDialog.betterButton.confirm",
        new BetterButton("确认"),"cell 1 1, grow", button ->{
            button.addActionListener(_ -> {
                String inputPassword = new String(((BetterPasswordField) getComponent(
            "entryWindow.accountDialog.accountDeleteDialog.betterPasswordField.enterPassword")).getPassword());
                if(service.judgeAccountDelete(this,inputPassword)){
                    closeDialog();
                    parent.closeDialog();
                    EntryWindow.getEntryWindow().hideWindow();
                    LoginWindow.getLoginWindow().openWindow();
                }
            });
        });
    }

}
