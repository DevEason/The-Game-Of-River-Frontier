package com.chess.UI.window;

import com.chess.Data.DataMover;
import com.chess.Data.GameData.EachGame.SingleGameSetting.GameMode;
import com.chess.UI.component.BetterButton;
import com.chess.UI.component.EntryContentPane;
import com.chess.UI.enums.CloseAction;
import com.chess.UI.service.EntryService;
import net.miginfocom.swing.MigLayout;

import java.awt.*;

public class EntryWindow extends AbstractWindow<EntryService>{
    static EntryWindow entryWindow = new EntryWindow();

    private EntryWindow(){
        super("中国象棋欢迎你~", new Dimension(1000,800), false, EntryService.class);
        //设定窗口关闭行为为直接退出程序
        this.setDefaultCloseAction(CloseAction.EXIT);
        //初始化窗口组件
        this.initWindowContent();
    }

    public static EntryWindow getEntryWindow(){
        return entryWindow;
    }

    @Override
    protected boolean onClose() {
        //退出程序时，配置文件记得保存一下
        System.out.println("正在保存棋局数据...");
        DataMover.saveData();
        return true;  //欢迎窗口点击直接关闭就可以了
    }

    @Override
    protected void initWindowContent() {
        //首先设置窗口的根容器（一个窗口有且仅有一个根容器）
        setContentPane(new EntryContentPane());//自己写的，比较美观
        //设置布局
        setLayout(new MigLayout("insets 0",
                "20%[28%]4%[28%]20%",
                "30%[8%]3%[8%]3%[8%]3%[8%]3%[8%]"));
        //添加自娱自乐按钮
        addComponent(this,"entryWindow.button.playWithMyself",
                new BetterButton("自娱自乐", "/image/boxingRight.png", "/image/boxingLeft.png"),
                "cell 0 0, span 2 1, grow", button ->
            button.addActionListener(_ -> service.startGame(GameMode.playWithMyself))
        );
        //添加AI陪练按钮
        addComponent(this,"entryWindow.button.playWithAI",
                new BetterButton("AI陪练", "/image/robot.png"),
                "cell 0 1, span 2 1, grow",button ->
            button.addActionListener(_ -> service.startGame(GameMode.playWithAI))
        );
        //添加联机游戏按钮
        addComponent(this,"entryWindow.button.playOnWebsite",
                new BetterButton("联机游戏","/image/wifi.png"),
                "cell 0 2, span 2 1, grow", button ->
            button.addActionListener(_ -> service.startGame(GameMode.playOnWebsite))
        );
        //添加登录按钮
        addComponent(this,"entryWindow.button.login",
                new BetterButton("登录","/image/centralHall.png", 120),
                "cell 0 3, grow",button ->
            button.addActionListener(_ -> service.login())
        );
        //添加历史战绩按钮
        addComponent(this,"entryWindow.button.history",
                new BetterButton("历史战绩","/image/battleHistory.png", 90),
                "cell 1 3, grow",button ->
            button.addActionListener(_ -> service.seeHistory())
        );
        //添加设置按钮
        addComponent(this,"entryWindow.button.setting",
                new BetterButton("设置","/image/setting.png", 120),
                "cell 0 4, grow",button ->
            button.addActionListener(_ -> service.openSetting())
        );
        //添加退出按钮
        addComponent(this,"entryWindow.button.quit",
                new BetterButton("退出","/image/leave.png", 120),
                "cell 1 4, grow",button ->
            button.addActionListener(_ -> {if(onClose()) closeWindow();})
        );

    }
}
