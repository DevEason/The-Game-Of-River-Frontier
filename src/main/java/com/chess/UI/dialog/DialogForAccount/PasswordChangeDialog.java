package com.chess.UI.dialog.DialogForAccount;

import com.chess.Game.Data;
import com.chess.Game.DataManager;
import com.chess.UI.component.JField.BetterPasswordField;
import com.chess.UI.component.button.BetterButton;
import com.chess.UI.component.otherComponents.universalContentPane;
import com.chess.UI.dialog.AbstractDialog;
import com.chess.UI.service.AccountService;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

public class PasswordChangeDialog extends AbstractDialog<AccountService> {
    private final AbstractDialog<?> parent;
    public PasswordChangeDialog(AbstractDialog<?> parent) {
        super(parent, "修改密码", new Dimension(500,400), AccountService.class);
        this.parent = parent;
        initDialogContent();
    }

    private void initDialogContent(){
        setContentPane(new universalContentPane(Data.AccountInfo.Skin.Wooden_Background,
                "修改密码","黑体",30,40,500,400,40,1, universalContentPane.BgPhoto.HongRi));
        setLayout(new MigLayout("insets 0","3%[33%]2%[24%]2%[33%]3%","20%[15%]5%[15%]5%[15%]5%[15%]5%"));
        addComponent(this, "entryWindow.accountDialog.passwordChangeDialog.JLabel.enterCurrentPassword",
                new JLabel("请输入原密码", SwingConstants.CENTER), "cell 0 0, grow, center",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 20));
                    label.setForeground(Color.BLACK);
                }
        );
        addComponent(this, "entryWindow.accountDialog.passwordChangeDialog.JLabel.enterNewPassword",
                new JLabel("请输入新密码", SwingConstants.CENTER), "cell 0 1, grow, center",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 20));
                    label.setForeground(Color.BLACK);
                }
        );
        addComponent(this, "entryWindow.accountDialog.passwordChangeDialog.JLabel.enterNewPasswordAgain",
                new JLabel("请确认新密码", SwingConstants.CENTER), "cell 0 2, grow, center",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 20));
                    label.setForeground(Color.BLACK);
                }
        );
        addComponent(this,"entryWindow.accountDialog.passwordChangeDialog.betterPasswordField.enterCurrentPassword",
                new BetterPasswordField(true),"cell 1 0, span 2 1, grow");
        addComponent(this,"entryWindow.accountDialog.passwordChangeDialog.betterPasswordField.enterNewPassword",
            new BetterPasswordField(true),"cell 1 1, span 2 1, grow");
        addComponent(this,"entryWindow.accountDialog.passwordChangeDialog.betterPasswordField.enterNewPasswordAgain",
                new BetterPasswordField(true),"cell 1 2, span 2 1, grow");
        addComponent(this,"entryWindow.accountDialog.passwordChangeDialog.betterButton.confirm",
            new BetterButton("确定"),"cell 1 3, grow", button ->{
            button.addActionListener(_ -> {
                String inputCurrentPassword = new String(((BetterPasswordField) getComponent(
                        "entryWindow.accountDialog.passwordChangeDialog.betterPasswordField.enterCurrentPassword")).getPassword());
                String inputNewPassword = new String(((BetterPasswordField) getComponent(
                    "entryWindow.accountDialog.passwordChangeDialog.betterPasswordField.enterNewPassword")).getPassword());
                String inputNewPasswordAgain = new String(((BetterPasswordField) getComponent(
                        "entryWindow.accountDialog.passwordChangeDialog.betterPasswordField.enterNewPasswordAgain")).getPassword());
                if(service.judgePasswordChange(parent, inputCurrentPassword, inputNewPassword, inputNewPasswordAgain)){
                    closeDialog();
                    DataManager.saveData();
                }
            });
        });
    }

}
