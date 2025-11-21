package com.chess.UI.dialog;

import com.chess.UI.component.button.BetterButton;
import com.chess.UI.component.contentPane.LoginContentPane;
import com.chess.UI.service.LoginService;
import com.chess.UI.window.AbstractWindow;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

import static com.chess.UI.window.EntryWindow.getEntryWindow;

public class LoginOrRegisterDialog extends AbstractDialog<LoginService> {
    private final String text;

    public LoginOrRegisterDialog(AbstractWindow<?> parent, String title) {
        super(parent, title, new Dimension(500, 300), LoginService.class);
        this.text = title;
        setCloseAction(_ ->{
            closeDialog();
            parent.openWindow();
        });
        initDialogContent();
    }

    protected void initDialogContent() {
        setContentPane(new LoginContentPane(null, 40));
        if (text.equals("登录")) initLoginContent();
        if (text.equals("注册")) initRegisterContent();
    }

    private void initLoginContent() {
        setLayout(new MigLayout("insets 0, debug",
                "3%[33%]2%[24%]2%[33%]3%", "10%[20%]10%[20%]10%[20%]10%"));
        addComponent(this, "loginWindow.loginOrRegisterDialog.JLabel.enterUserName",
                new JLabel("请输入用户名", SwingConstants.CENTER), "cell 0 0, grow, center",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 25));
                    label.setForeground(Color.BLACK);
                }
        );
        addComponent(this, "loginWindow.loginOrRegisterDialog.JLabel.enterPassword",
                new JLabel("请输入密码", SwingConstants.CENTER), "cell 0 1, grow, center",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 25));
                    label.setForeground(Color.BLACK);
                }
        );
        addComponent(this, "loginWindow.loginOrRegisterDialog.JTextField.enterUserName",
                new JTextField(), "cell 1 0, span 2 1, grow");
        addComponent(this, "loginWindow.loginOrRegisterDialog.JTextField.enterPassword",
                new JPasswordField(), "cell 1 1,span 2 1, grow");
        addComponent(this, "loginWindow.loginOrRegisterDialog.button.login",
                new BetterButton("登录"), "cell 1 2, grow",
            button -> { button.addActionListener(_ -> {
                       if(service.judgeUserNameAndPasswordAreCorrect(
                        ((JTextField) getComponent("loginWindow.loginOrRegisterDialog.JTextField.enterUserName")).getText(),
                        new String(((JPasswordField) getComponent("loginWindow.loginOrRegisterDialog.JTextField.enterPassword")).getPassword())
                        )){
                           this.closeDialog();
                           getEntryWindow().openWindow();
                       }else{

                       };});
                }
            );

    }
    private void initRegisterContent() {

    }
}
