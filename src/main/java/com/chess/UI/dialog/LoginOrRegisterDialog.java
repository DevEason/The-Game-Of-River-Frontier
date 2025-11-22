package com.chess.UI.dialog;

import com.chess.UI.component.button.BetterButton;
import com.chess.UI.component.contentPane.LoginContentPane;
import com.chess.UI.component.otherComponents.BetterPasswordField;
import com.chess.UI.component.otherComponents.BetterTextField;
import com.chess.UI.service.LoginService;
import com.chess.UI.window.AbstractWindow;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

import static com.chess.UI.window.EntryWindow.getEntryWindow;

public class LoginOrRegisterDialog extends AbstractDialog<LoginService> {
    private final String title;

    public LoginOrRegisterDialog(AbstractWindow<?> parent, String title) {
        int dialogHeight = 500;
        this.title = title;
        if (title.equals("登录")) dialogHeight = 300;
        if (title.equals("注册")) dialogHeight = 375;
        super(parent, title, new Dimension(500, dialogHeight), LoginService.class);
        setCloseAction(_ ->{
            closeDialog();
            parent.openWindow();
        });
        initDialogContent();
    }

    protected void initDialogContent() {
        setContentPane(new LoginContentPane(null, 40));
        if (title.equals("登录")) initLoginContent();
        if (title.equals("注册")) initRegisterContent();
    }

    private void initLoginContent() {
        setLayout(new MigLayout("insets 0",
                "3%[33%]2%[24%]2%[33%]3%", "10%[20%]10%[20%]10%[20%]10%"));
        addComponent(this, "loginWindow.loginOrRegisterDialog.JLabel.login.enterUserName",
                new JLabel("请输入用户名", SwingConstants.CENTER), "cell 0 0, grow, center",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 25));
                    label.setForeground(Color.BLACK);
                }
        );
        addComponent(this, "loginWindow.loginOrRegisterDialog.JLabel.login.enterPassword",
                new JLabel("请输入密码", SwingConstants.CENTER), "cell 0 1, grow, center",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 25));
                    label.setForeground(Color.BLACK);
                }
        );
        addComponent(this, "loginWindow.loginOrRegisterDialog.BetterTextField.login.enterUserName",
                new BetterTextField(), "cell 1 0, span 3 1, grow");
        addComponent(this, "loginWindow.loginOrRegisterDialog.BetterPasswordField.login.enterPassword",
                new BetterPasswordField(), "cell 1 1,span 3 1, grow");
        addComponent(this, "loginWindow.loginOrRegisterDialog.button.login",
                new BetterButton("登录"), "cell 1 2, grow",
            button -> { button.addActionListener(_ -> {
                   if(service.loginJudge(
                    ((BetterTextField) getComponent("loginWindow.loginOrRegisterDialog.BetterTextField.login.enterUserName")).getText(),
                    new String(((BetterPasswordField) getComponent("loginWindow.loginOrRegisterDialog.BetterPasswordField.login.enterPassword")).getPassword())
                    )){
                       this.closeDialog();
                       getEntryWindow().openWindow();
                   }else{

                   };});
                }
            );

    }
    private void initRegisterContent() {
        setLayout(new MigLayout("insets 0",
                "3%[33%]2%[24%]2%[33%]3%", "6%[16%]8%[16%]8%[16%]8%[16%]6%"));
        addComponent(this, "loginWindow.loginOrRegisterDialog.JLabel.register.enterUserName",
                new JLabel("请输入用户名", SwingConstants.CENTER), "cell 0 0, grow, center",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 25));
                    label.setForeground(Color.BLACK);
                }
        );
        addComponent(this, "loginWindow.loginOrRegisterDialog.JLabel.register.enterPassword",
                new JLabel("请输入密码", SwingConstants.CENTER), "cell 0 1, grow, center",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 25));
                    label.setForeground(Color.BLACK);
                }
        );
        addComponent(this, "loginWindow.loginOrRegisterDialog.JLabel.register.enterPassword",
                new JLabel("再次输入密码", SwingConstants.CENTER), "cell 0 2, grow, center",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 25));
                    label.setForeground(Color.BLACK);
                }
        );
        addComponent(this, "loginWindow.loginOrRegisterDialog.BetterTextField.register.enterUserName",
                new BetterTextField(), "cell 1 0, span 3 1, grow");
        addComponent(this, "loginWindow.loginOrRegisterDialog.BetterPasswordField.register.enterPassword",
                new BetterPasswordField(), "cell 1 1,span 3 1, grow");
        addComponent(this, "loginWindow.loginOrRegisterDialog.BetterPasswordField.register.enterPasswordAgain",
                new BetterPasswordField(), "cell 1 2,span 3 1, grow");
        addComponent(this, "loginWindow.loginOrRegisterDialog.button.register",
                new BetterButton("注册"), "cell 1 3, grow",
                button -> { button.addActionListener(_ -> {
                    if(service.registerJudge(
                            ((BetterTextField) getComponent("loginWindow.loginOrRegisterDialog.BetterTextField.register.enterUserName")).getText(),
                            new String(((BetterPasswordField) getComponent("loginWindow.loginOrRegisterDialog.BetterPasswordField.register.enterPassword")).getPassword()),
                            new String(((BetterPasswordField) getComponent("loginWindow.loginOrRegisterDialog.BetterPasswordField.register.enterPasswordAgain")).getPassword())
                    )){
                        this.closeDialog();
                        getEntryWindow().openWindow();
                    }else{

                    };});
                }
        );

    }
}
