package com.chess.UI.window;

import com.chess.UI.component.button.BetterButton;
import com.chess.UI.component.contentPane.LoginContentPane;
import com.chess.UI.dialog.LoginOrRegisterDialog;
import com.chess.UI.service.AccountService;
import net.miginfocom.swing.MigLayout;

import java.awt.*;

import static com.chess.UI.window.EntryWindowForVisitor.getEntryWindowForVisitor;

public class LoginWindow extends AbstractWindow<AccountService> {
    static LoginWindow loginWindow = new LoginWindow(false,400,550);
    static LoginWindow loginWindowForVisitor = new LoginWindow(true,300,400);

    private final boolean forVisitor;
    private LoginWindow(Boolean forVisitor,int width, int height) {
        super("中国象棋",new Dimension(width,height),false, AccountService.class);
        this.forVisitor = forVisitor;
        setCloseAction(_ -> {
            if(forVisitor){
                this.hideWindow();
                getEntryWindowForVisitor().openWindow();
            }else{
                System.exit(0);
            }
        });
        initWindowContent();
    }

    public static LoginWindow getLoginWindow(){return loginWindow;}
    public static LoginWindow getLoginWindowForVisitor(){return loginWindowForVisitor;}

    @Override
    protected void initWindowContent() {
        if(forVisitor){
            setContentPane(new LoginContentPane("登录/注册",40));
            setLayout(new MigLayout("insets 0","20%[60%]20%","15%[15%]10%[15%]"));

        }else{
            setContentPane(new LoginContentPane("中国象棋欢迎你",40));
            setLayout(new MigLayout("insets 0","20%[60%]20%","13%[12%]6%[12%]6%[12%]"));
        }
        addComponent(this,"loginWindow.button.login",
            new BetterButton("登录"),"cell 0 1, grow",button ->
            button.addActionListener(_ -> {
                new LoginOrRegisterDialog(this,"登录").openDialog();
            })
        );
        addComponent(this,"loginWindow.button.register",
            new BetterButton("注册"),"cell 0 2, grow",button ->
            button.addActionListener(_ -> {
                new LoginOrRegisterDialog(this,"注册").openDialog();
            })
        );
        if (!forVisitor) {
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
}
