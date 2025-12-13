package com.chess.UI.window;

import com.chess.Game.Audio.AudioLoader;
import com.chess.Game.Audio.ChessSound;
import com.chess.Game.Audio.SoundType;
import com.chess.Game.Data;
import com.chess.Game.GameRecord.GameMode;
import com.chess.UI.component.button.BetterButton;
import com.chess.UI.component.otherComponents.universalContentPane;
import com.chess.UI.dialog.DialogForSetting.SettingDialog;
import com.chess.UI.dialog.DialogForAI.AIConfigureDialog;
import com.chess.UI.service.EntryService;
import net.miginfocom.swing.MigLayout;

import java.awt.*;

import static com.chess.UI.window.LoginWindow.getLoginWindowForVisitor;

public class EntryWindowForVisitor extends AbstractWindow<EntryService>{
    static EntryWindowForVisitor entryWindowForVisitor = new EntryWindowForVisitor();

    private EntryWindowForVisitor(){
        super("中国象棋欢迎你~", new Dimension(1000,800), false, EntryService.class);
        //设定窗口关闭行为: 保存数据并退出程序
        this.setCloseAction(_ -> {
            AudioLoader.releaseAllAudio();
            //游客模式不需要也不可以savaData
            System.exit(0);
        });
        //初始化窗口组件
        initWindowContent();
        ChessSound.stopSound(SoundType.LOGIN);
        ChessSound.playSound(SoundType.CENTRAL_HALL,true);
    }

    public static EntryWindowForVisitor getEntryWindowForVisitor(){
        return entryWindowForVisitor;
    }

    @Override
    protected void initWindowContent() {
        //首先设置窗口的根容器（一个窗口有且仅有一个根容器）
        setContentPane(new universalContentPane(Data.AccountInfo.Skin.Grid_Background,
                "中国象棋","楷体",100,150,1000,800,40,1, universalContentPane.BgPhoto.MeiHua));
        //设置布局
        setLayout(new MigLayout("insets 0",
                "20%[28%]4%[28%]20%",
                "32%[8%]4%[8%]4%[8%]4%[8%]"));
        //添加自娱自乐按钮
        addComponent(this,"entryWindowForVisitor.button.playWithMyself",
                new BetterButton("自娱自乐", "/image/boxingRight.png", "/image/boxingLeft.png",null,null),
                "cell 0 0, span 2 1, grow", button ->
            button.addActionListener(_ -> {
               this.hideWindow();
               new GameWindow(GameMode.playWithMyself,this,null, null).openWindow();
            })
        );
        //添加AI陪练按钮
        addComponent(this,"entryWindowForVisitor.button.playWithAI",
                new BetterButton("AI陪练", "/image/robot.png"),
                "cell 0 1, span 2 1, grow",button ->
            button.addActionListener(_ -> {
                new AIConfigureDialog(this).openDialog();
            })
        );
        //添加提示登录按钮
        addComponent(this,"entryWindowForVisitor.button.account",
                new BetterButton("当前为游客模式，点击登录/注册","/image/centralHall.png", 100),
                "cell 0 2, span2 1, grow",button ->
            button.addActionListener(_ -> {
                this.hideWindow();
                getLoginWindowForVisitor().openWindow();
                Data.data = new Data();
            })
        );
        //添加设置按钮
        addComponent(this,"entryWindowForVisitor.button.setting",
                new BetterButton("设置","/image/setting.png", 120),
                "cell 0 3, grow",button ->
            button.addActionListener(_ -> new SettingDialog(this).openDialog())
        );
        //添加退出按钮
        addComponent(this,"entryWindowForVisitor.button.quit",
                new BetterButton("退出","/image/leave.png", 120),
                "cell 1 3, grow",button ->
                    button.addActionListener(_ -> closeAction.accept(this))
        );
    }
    public void updateButton(){
        entryWindowForVisitor.getComponent("entryWindowForVisitor.button.playWithMyself").repaint();
        entryWindowForVisitor.getComponent("entryWindowForVisitor.button.playWithAI").repaint();
        entryWindowForVisitor.getComponent("entryWindowForVisitor.button.account").repaint();
        entryWindowForVisitor.getComponent("entryWindowForVisitor.button.setting").repaint();
        entryWindowForVisitor.getComponent("entryWindowForVisitor.button.quit").repaint();
    }
}
