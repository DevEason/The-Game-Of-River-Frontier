package com.chess.UI.dialog.DialogForAccount;

import com.chess.Game.Data;
import com.chess.Game.DataManager;
import com.chess.UI.component.button.BetterButton;
import com.chess.UI.component.panel.universalContentPane;
import com.chess.UI.component.JField.BetterPasswordField;
import com.chess.UI.component.JField.BetterTextField;
import com.chess.UI.dialog.AbstractDialog;
import com.chess.UI.service.AccountService;
import com.chess.UI.service.GameService;
import com.chess.UI.window.AbstractWindow;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

import static com.chess.UI.window.EntryWindow.getEntryWindow;

public class LoginOrRegisterDialog extends AbstractDialog<AccountService> {
    private final String title;
    private String nameToRegisterOrLogin = null;
    private final AbstractWindow<?> parent;
    private final int dialogHeight;

    public LoginOrRegisterDialog(AbstractWindow<?> parent, String title) {
        int dialogHeight = 500;
        this.title = title;
        this.parent = parent;
        this.dialogHeight = dialogHeight;
        if (title.equals("登录")) dialogHeight = 300;
        if (title.equals("注册")) dialogHeight = 375;
        super(parent, title, new Dimension(500, dialogHeight), AccountService.class);
        setCloseAction(_ ->{
            closeDialog();
            parent.openWindow();
        });
        initDialogContent();
    }

    public LoginOrRegisterDialog(AbstractWindow<?> parent, String title, String nameToRegisterOrLogin) {
        int dialogHeight = 500;
        this.title = title;
        this.parent = parent;
        this.dialogHeight = dialogHeight;
        if (title.equals("登录")) dialogHeight = 300;
        if (title.equals("注册")) dialogHeight = 375;
        super(parent, title, new Dimension(500, dialogHeight), AccountService.class);
        this.nameToRegisterOrLogin = nameToRegisterOrLogin;
        setCloseAction(_ ->{
            closeDialog();
            parent.openWindow();
        });
        initDialogContent();
    }

    protected void initDialogContent() {
        setContentPane(new universalContentPane(Data.AccountInfo.Skin.Grid_Background,
            null,"黑体",-1,-1,500,dialogHeight,40,1));
        if (title.equals("登录")) initLoginContent();
        if (title.equals("注册")) initRegisterContent();
    }

    //注册
    private void initLoginContent() {
        //布局
        setLayout(new MigLayout("insets 0",
                "3%[33%]2%[24%]2%[33%]3%", "10%[20%]10%[20%]10%[20%]10%"));
        //文字：请输入用户名
        addComponent(this, "loginWindow.loginOrRegisterDialog.JLabel.login.enterUserName",
                new JLabel("请输入用户名", SwingConstants.CENTER), "cell 0 0, grow, center",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 25));
                    label.setForeground(Color.BLACK);
                }
        );
        //文字：请输入密码
        addComponent(this, "loginWindow.loginOrRegisterDialog.JLabel.login.enterPassword",
                new JLabel("请输入密码", SwingConstants.CENTER), "cell 0 1, grow, center",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 25));
                    label.setForeground(Color.BLACK);
                }
        );
        //文字输入框：用户名
        addComponent(this, "loginWindow.loginOrRegisterDialog.BetterTextField.login.enterUserName",
                new BetterTextField(false), "cell 1 0, span 3 1, grow",
                betterTextField -> {
                    if(nameToRegisterOrLogin != null) betterTextField.setText(nameToRegisterOrLogin);
                });
        //密码输入框：密码
        addComponent(this, "loginWindow.loginOrRegisterDialog.BetterPasswordField.login.enterPassword",
                new BetterPasswordField(false), "cell 1 1,span 3 1, grow");
        //按钮：登录
        addComponent(this, "loginWindow.loginOrRegisterDialog.button.login",
                new BetterButton("登录"), "cell 1 2, grow",
            button -> button.addActionListener(_ -> {
                    String inputUserName = ((BetterTextField) getComponent(
                        "loginWindow.loginOrRegisterDialog.BetterTextField.login.enterUserName")).getText();
                    String inputPassword = new String(((BetterPasswordField) getComponent(
                        "loginWindow.loginOrRegisterDialog.BetterPasswordField.login.enterPassword")).getPassword());
                    synchronized (DataManager.class){
                        if(service.loginJudge(inputUserName,inputPassword,this)){
                            GameService.isVisitor = false;
                            this.closeDialog();
                            parent.hideWindow();
                            getEntryWindow().openWindow();
                        }
                    }})
            );

    }

    //注册
    private void initRegisterContent() {
        //布局
        setLayout(new MigLayout("insets 0",
                "3%[33%]2%[24%]2%[33%]3%", "6%[16%]8%[16%]8%[16%]8%[16%]6%"));
        //文字：请输入用户名
        addComponent(this, "loginWindow.loginOrRegisterDialog.JLabel.register.enterUserName",
                new JLabel("请输入用户名", SwingConstants.CENTER), "cell 0 0, grow, center",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 25));
                    label.setForeground(Color.BLACK);
                }
        );
        //文字：请输入密码
        addComponent(this, "loginWindow.loginOrRegisterDialog.JLabel.register.enterPassword",
                new JLabel("请输入密码", SwingConstants.CENTER), "cell 0 1, grow, center",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 25));
                    label.setForeground(Color.BLACK);
                }
        );
        //文字：请再次输入密码
        addComponent(this, "loginWindow.loginOrRegisterDialog.JLabel.register.enterPassword",
                new JLabel("再次输入密码", SwingConstants.CENTER), "cell 0 2, grow, center",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 25));
                    label.setForeground(Color.BLACK);
                }
        );
        //文字输入框：用户名
        addComponent(this, "loginWindow.loginOrRegisterDialog.BetterTextField.register.enterUserName",
                new BetterTextField(false), "cell 1 0, span 3 1, grow",
                betterTextField -> {
                    if(nameToRegisterOrLogin != null) betterTextField.setText(nameToRegisterOrLogin);
                });
        //密码输入框：密码
        addComponent(this, "loginWindow.loginOrRegisterDialog.BetterPasswordField.register.enterPassword",
                new BetterPasswordField(false), "cell 1 1,span 3 1, grow");
        //密码输入框：再次输入密码
        addComponent(this, "loginWindow.loginOrRegisterDialog.BetterPasswordField.register.enterPasswordAgain",
                new BetterPasswordField(false), "cell 1 2,span 3 1, grow");
        //按钮：注册
        addComponent(this, "loginWindow.loginOrRegisterDialog.button.register",
                new BetterButton("注册"), "cell 1 3, grow",
                button -> button.addActionListener(_ -> {
                    String inputUserName = ((BetterTextField) getComponent(
                        "loginWindow.loginOrRegisterDialog.BetterTextField.register.enterUserName")).getText();
                    String password1 = new String(((BetterPasswordField) getComponent(
                        "loginWindow.loginOrRegisterDialog.BetterPasswordField.register.enterPassword")).getPassword());
                    String password2 = new String(((BetterPasswordField) getComponent(
                        "loginWindow.loginOrRegisterDialog.BetterPasswordField.register.enterPasswordAgain")).getPassword());
                    if(service.registerJudge(inputUserName,password1,password2,this)){
                        GameService.isVisitor = false;
                        this.closeDialog();
                        parent.hideWindow();
                        getEntryWindow().openWindow();
                        synchronized (DataManager.class){
                            DataManager.initData(inputUserName,password1);
                        }
                    }})
        );

    }
}
