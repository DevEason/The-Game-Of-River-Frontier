package com.chess.UI.dialog.DialogForAccount;

import com.chess.Game.Data;
import com.chess.Game.DataManager;
import com.chess.UI.component.JField.BetterPasswordField;
import com.chess.UI.component.JField.BetterTextField;
import com.chess.UI.component.button.BetterButton;
import com.chess.UI.component.otherComponents.universalContentPane;
import com.chess.UI.dialog.AbstractDialog;
import com.chess.UI.service.AccountService;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

public class UserNameChangeDialog extends AbstractDialog<AccountService> {
    private final AbstractDialog<?> parent;
    public UserNameChangeDialog(AbstractDialog<?> parent) {
        super(parent, "更改用户名", new Dimension(500,300), AccountService.class);
        this.parent = parent;
        SwingUtilities.invokeLater(this::initDialogContent);
    }

    private void initDialogContent(){
        setContentPane(new universalContentPane(Data.AccountInfo.Skin.Wooden_Background,
                "更改用户名","黑体",30,40,500,300,40,1, universalContentPane.BgPhoto.ZhuZi));
        setLayout(new MigLayout("insets 0","3%[33%]2%[24%]2%[33%]3%","25%[18%]8%[18%]8%[18%]"));
        addComponent(this, "entryWindow.accountDialog.nameChangeDialog.JLabel.enterNewName",
                new JLabel("请输入新的用户名", SwingConstants.CENTER), "cell 0 0, grow, center",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 20));
                    label.setForeground(Color.BLACK);
                }
        );
        addComponent(this, "entryWindow.accountDialog.nameChangeDialog.JLabel.enterCurrentPassword",
                new JLabel("请输入当前账户密码", SwingConstants.CENTER), "cell 0 1, grow, center",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 20));
                    label.setForeground(Color.BLACK);
                }
        );
        addComponent(this,"entryWindow.accountDialog.nameChangeDialog.betterTextField.enterNewName",
                new BetterTextField(true),"cell 1 0, span 2 1, grow",
                betterTextField -> {
                    betterTextField.setText(Data.data.accountInfo.user.userName);
                });
        addComponent(this,"entryWindow.accountDialog.nameChangeDialog.betterPasswordField.enterPassword",
            new BetterPasswordField(true),"cell 1 1, span 2 1, grow");
        addComponent(this,"entryWindow.accountDialog.nameChangeDialog.betterButton.confirm",
            new BetterButton("确定"),"cell 1 2, grow", button ->{
            button.addActionListener(_ -> {
                String inputNewUserName = ((BetterTextField) getComponent(
                        "entryWindow.accountDialog.nameChangeDialog.betterTextField.enterNewName")).getText();
                String inputCurrentPassword = new String(((BetterPasswordField) getComponent(
                    "entryWindow.accountDialog.nameChangeDialog.betterPasswordField.enterPassword")).getPassword());
                if(service.judgeNameChange(parent, inputCurrentPassword, inputNewUserName)){
                    closeDialog();
                    DataManager.saveData();
                }
            });
        });

    }

}
