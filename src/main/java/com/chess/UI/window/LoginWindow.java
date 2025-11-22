package com.chess.UI.window;

import com.chess.UI.component.button.BetterButton;
import com.chess.UI.component.contentPane.LoginContentPane;
import com.chess.UI.dialog.LoginOrRegisterDialog;
import com.chess.UI.service.AccountService;
import net.miginfocom.swing.MigLayout;

import java.awt.*;

import static com.chess.UI.window.EntryWindowForVisitor.getEntryWindowForVisitor;

public class LoginWindow extends AbstractWindow<AccountService> {
    static LoginWindow loginWindow = new LoginWindow();
    private LoginWindow() {
        super("中国象棋",new Dimension(400,600),false, AccountService.class);
        setCloseAction(_ -> System.exit(0));
        initWindowContent();
    }

    public static LoginWindow getLoginWindow(){
        return loginWindow;
    }

    @Override
    protected void initWindowContent() {
        setContentPane(new LoginContentPane("中国象棋欢迎你",40));
        setLayout(new MigLayout("insets 0","20%[60%]20%","15%[10%]5%[10%]5%[10%]"));
        addComponent(this,"loginWindow.button.login",
            new BetterButton("登录"),"cell 0 1, grow",button ->
            button.addActionListener(_ -> {
                //this.hideWindow();
                new LoginOrRegisterDialog(this,"登录").openDialog();
            })
        );
        addComponent(this,"loginWindow.button.register",
            new BetterButton("注册"),"cell 0 2, grow",button ->
            button.addActionListener(_ -> {
                //this.hideWindow();
                new LoginOrRegisterDialog(this,"注册").openDialog();
            })
        );
        addComponent(this,"loginWindow.button.visitor",
            new BetterButton("游客模式"),"cell 0 3, grow",button ->
            button.addActionListener(_ -> {
                service.isVisitor = true;
                this.hideWindow();
                getEntryWindowForVisitor().openWindow();
                System.out.println("点击游客模式按钮，修改AbstractService.isVisitor为"+service.isVisitor);
            })
        );
    }
}
