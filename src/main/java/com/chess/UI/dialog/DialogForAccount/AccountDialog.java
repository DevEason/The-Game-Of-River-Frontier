package com.chess.UI.dialog.DialogForAccount;

import com.chess.Game.Data;
import com.chess.Game.DataManager;
import com.chess.UI.component.button.BetterButton;
import com.chess.UI.component.panel.universalContentPane;
import com.chess.UI.dialog.AbstractDialog;
import com.chess.UI.service.AccountService;
import com.chess.UI.window.AbstractWindow;
import com.chess.UI.window.LoginWindow;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

/**
 * 当前用户：xxx
 * 修改用户名
 * 修改密码
 * 退出登录
 * 注销账户
 */
public class AccountDialog extends AbstractDialog<AccountService> {
    private final AbstractWindow<?> parent;

    public AccountDialog(AbstractWindow<?> parent) {
        super(parent, "账户", new Dimension(500,700), AccountService.class);
        this.parent = parent;
        initDialogContent();
    }

    protected void initDialogContent() {
        getContentPane().removeAll();
        setContentPane(new universalContentPane(Data.AccountInfo.Skin.Wooden_Background,
            "账户","黑体",40,75,500,700,40,1,
                universalContentPane.BgPhoto.TaiJi, -8, -10));
        setLayout(new MigLayout("insets 0","20%[60%]20%","20%[10%]5%[10%]5%[10%]5%[10%]5%[10%]10%"));
        addComponent(this,"entryWindow.accountDialog.JLabel.userName",
            new JLabel("用户名："+Data.data.accountInfo.user.userName,SwingConstants.CENTER),
            "cell 0 0, grow",label -> label.setFont(new Font("黑体",Font.BOLD,30)));
        addComponent(this,"entryWindow.accountDialog.button.changeName",
            new BetterButton("更改用户名"),"cell 0 1, grow",button ->
                        button.addActionListener(_ ->
                                new UserNameChangeDialog(this).openDialog()));
        addComponent(this,"entryWindow.accountDialog.button.changePassword",
            new BetterButton("修改密码"),"cell 0 2, grow",button ->
                        button.addActionListener(_ ->
                                new PasswordChangeDialog(this).openDialog()));
        addComponent(this,"entryWindow.accountDialog.button.changePassword",
        new BetterButton("退出登录"),"cell 0 3, grow",button ->
                        button.addActionListener(_ -> {
            if (!DataManager.saveData()) {
                JOptionPane.showMessageDialog(this, "存档保存失败，请检查写入权限后重试。", "保存失败", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Data.data = new Data();
            closeDialog();
            parent.hideWindow();
            LoginWindow.getLoginWindow().openWindow();
        }));
        addComponent(this,"entryWindow.accountDialog.button.changePassword",
        new BetterButton("注销账号"),"cell 0 4, grow",button ->
                        button.addActionListener(_ ->
                                new AccountDeleteDialog(this).openDialog()));
    }
}
