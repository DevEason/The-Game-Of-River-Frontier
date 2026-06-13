package com.chess.UI.window;

import com.chess.Game.Audio.AudioLoader;
import com.chess.Game.Audio.ChessSound;
import com.chess.Game.Audio.SoundType;
import com.chess.Game.Data;
import com.chess.UI.component.button.BetterButton;
import com.chess.UI.component.panel.universalContentPane;
import com.chess.UI.dialog.DialogForAccount.LoginOrRegisterDialog;
import com.chess.UI.service.AccountService;
import com.chess.UI.service.GameService;
import net.miginfocom.swing.MigLayout;

import java.awt.*;

import static com.chess.UI.window.EntryWindowForVisitor.getEntryWindowForVisitor;

public class LoginWindow extends AbstractWindow<AccountService> {
    static LoginWindow loginWindow = new LoginWindow(false,400,550);
    static LoginWindow loginWindowForVisitor = new LoginWindow(true,300,400);

    private final boolean noVisitorOption;
    private LoginWindow(Boolean noVisitorOption, int width, int height) {
        super("中国象棋",new Dimension(width,height),false, AccountService.class);
        this.noVisitorOption = noVisitorOption;
        setCloseAction(_ -> {
            if(noVisitorOption){
                this.hideWindow();
                getEntryWindowForVisitor().openWindow();
            }else{
                AudioLoader.releaseAllAudio();
                System.exit(0);
            }
        });
        initWindowContent();
        ChessSound.playSound(SoundType.LOGIN,true);
    }

    public static LoginWindow getLoginWindow(){return loginWindow;}
    public static LoginWindow getLoginWindowForVisitor(){return loginWindowForVisitor;}

    @Override
    protected void initWindowContent() {
        if(noVisitorOption){
            setContentPane(new universalContentPane(
                    Data.AccountInfo.Skin.Wooden_Background,
                    "登录/注册","黑体",40,
                    80, getWidth(), getHeight(), // 关键修改
                    40,1, universalContentPane.BgPhoto.TaiJi, -8, -16));
            setLayout(new MigLayout("insets 0","20%[60%]20%","15%[15%]10%[15%]"));
        }else{
            setContentPane(new universalContentPane(
                    Data.AccountInfo.Skin.Wooden_Background,
                    "中国象棋欢迎你","黑体",40,
                    110, getWidth(), getHeight(), // 关键修改
                    40,1, universalContentPane.BgPhoto.TaiJi, -8, -16));
            setLayout(new MigLayout("insets 0","20%[60%]20%","13%[12%]6%[12%]6%[12%]"));
        }
        addComponent(this,"loginWindow.button.login",
            new BetterButton("登录"),"cell 0 1, grow",button ->
            button.addActionListener(_ -> new LoginOrRegisterDialog(this,"登录").openDialog())
        );
        addComponent(this,"loginWindow.button.register",
            new BetterButton("注册"),"cell 0 2, grow",button ->
            button.addActionListener(_ -> new LoginOrRegisterDialog(this,"注册").openDialog())
        );
        if (!noVisitorOption) {
            addComponent(this,"loginWindow.button.visitor",
                    new BetterButton("游客模式"),"cell 0 3, grow",button ->
                            button.addActionListener(_ -> {
                                GameService.isVisitor = true;
                                this.hideWindow();
                                getEntryWindowForVisitor().openWindow();
                                ChessSound.stopSound(SoundType.LOGIN);
                                ChessSound.playSound(SoundType.CENTRAL_HALL,true);
                                System.out.println("点击游客模式按钮，修改GameService.isVisitor为" + GameService.isVisitor);
                            })
            );
        }

    }
}
