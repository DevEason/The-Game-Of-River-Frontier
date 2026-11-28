package com.chess.UI.window;

import com.chess.Game.Audio.AudioLoader;
import com.chess.Game.Audio.ChessSound;
import com.chess.Game.Audio.SoundType;
import com.chess.Game.Data;
import com.chess.Game.DataManager;
import com.chess.Game.GameRecord.GameMode;
import com.chess.UI.component.button.BetterButton;
import com.chess.UI.component.panel.universalContentPane;
import com.chess.UI.dialog.DialogForAccount.AccountDialog;
import com.chess.UI.dialog.DialogForSetting.SettingDialog;
import com.chess.UI.dialog.DialogForAI.AIConfigureDialog;
import com.chess.UI.dialog.DialogForWebsite.WebsiteDialog;
import com.chess.UI.service.AbstractService;
import net.miginfocom.swing.MigLayout;

import javax.swing.JOptionPane;
import java.awt.*;

import static com.chess.UI.window.HistoryWindow.getHistoryWindow;

public class EntryWindow extends AbstractWindow<AbstractService>{
    static EntryWindow entryWindow = new EntryWindow();

    private EntryWindow(){
        super("中国象棋欢迎你~", new Dimension(1000,800), false, AbstractService.class);
        //设定窗口关闭行为: 保存数据并退出程序
        this.setCloseAction(_ -> {
            if (!DataManager.saveData()) {
                int option = JOptionPane.showConfirmDialog(this,
                        "存档保存失败。退出后，本次未保存的进度将丢失。仍然退出吗？",
                        "保存失败", JOptionPane.YES_NO_OPTION, JOptionPane.ERROR_MESSAGE);
                if (option != JOptionPane.YES_OPTION) return;
            }
            AudioLoader.releaseAllAudio();
            System.exit(0);
        });
        //初始化窗口组件
        initWindowContent();
        ChessSound.stopSound(SoundType.LOGIN);
        ChessSound.playSound(SoundType.CENTRAL_HALL, true);
    }

    public static EntryWindow getEntryWindow(){
        return entryWindow;
    }

    @Override
    protected void initWindowContent() {
        //背景自适应窗口大小
        setContentPane(new universalContentPane(
                Data.AccountInfo.Skin.Grid_Background,
                "中国象棋","楷体",100,150,
                getWidth(), getHeight(), // 关键修改
                40,1, universalContentPane.BgPhoto.MeiHua));
        setLayout(new MigLayout("insets 0",
                "20%[28%]4%[28%]20%",
                "30%[8%]3%[8%]3%[8%]3%[8%]3%[8%]"));
        //添加自娱自乐按钮
        addComponent(this,"entryWindow.button.playWithMyself",
                new BetterButton("自娱自乐", "/image/boxingRight.png", "/image/boxingLeft.png",null,null),
                "cell 0 0, span 2 1, grow", button ->
            button.addActionListener(_ -> {
                this.hideWindow();
                new GameWindow(GameMode.playWithMyself,this,null, null).openWindow();
            })
        );
        //添加AI陪练按钮
        addComponent(this,"entryWindow.button.playWithAI",
                new BetterButton("AI陪练", "/image/robot.png"),
                "cell 0 1, span 2 1, grow",button ->
            button.addActionListener(_ -> new AIConfigureDialog(this).openDialog())
        );
        //添加联机游戏按钮
        addComponent(this,"entryWindow.button.playOnWebsite",
                new BetterButton("联机游戏","/image/wifi.png"),
                "cell 0 2, span 2 1, grow", button ->
            button.addActionListener(_ -> new WebsiteDialog().openDialog())
        );
        //添加账户按钮
        addComponent(this,"entryWindow.button.account",
                new BetterButton("账户","/image/centralHall.png", 120),
                "cell 0 3, grow",button ->
            button.addActionListener(_ -> new AccountDialog(this).openDialog())
        );
        //添加历史战绩按钮
        addComponent(this,"entryWindow.button.history",
                new BetterButton("历史战绩","/image/battleHistory.png", 90),
                "cell 1 3, grow",button ->
            button.addActionListener(_ -> {
                hideWindow();
                getHistoryWindow().openWindow();
                getHistoryWindow().initWindowContent();
            })
        );
        //添加设置按钮
        addComponent(this,"entryWindow.button.setting",
                new BetterButton("设置","/image/setting.png", 120),
                "cell 0 4, grow",button ->
            button.addActionListener(_ -> new SettingDialog(this).openDialog())
        );
        //添加退出按钮
        addComponent(this,"entryWindow.button.quit",
                new BetterButton("退出","/image/leave.png", 120),
                "cell 1 4, grow",button ->
            button.addActionListener(_ ->
                    closeAction.accept(this))
        );

    }

    public void updateButton(){
        entryWindow.getComponent("entryWindow.button.playWithMyself").repaint();
        entryWindow.getComponent("entryWindow.button.playWithAI").repaint();
        entryWindow.getComponent("entryWindow.button.playOnWebsite").repaint();
        entryWindow.getComponent("entryWindow.button.account").repaint();
        entryWindow.getComponent("entryWindow.button.history").repaint();
        entryWindow.getComponent("entryWindow.button.setting").repaint();
        entryWindow.getComponent("entryWindow.button.quit").repaint();
    }
}
