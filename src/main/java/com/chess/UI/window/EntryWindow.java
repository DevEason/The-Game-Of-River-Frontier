package com.chess.UI.window;

import com.chess.Data.DataMover;
import com.chess.UI.component.BetterButton;
import com.chess.UI.component.EntryContentPane;
import com.chess.UI.enums.CloseAction;
import com.chess.UI.service.EntryService;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

public class EntryWindow extends AbstractWindow<EntryService>{
    public EntryWindow(){
        super("中国象棋欢迎你~", new Dimension(1000,800), false, EntryService.class);
        //设定窗口关闭行为为直接退出程序
        this.setDefaultCloseAction(CloseAction.EXIT);
        //初始化窗口组件
        this.initWindowContent();
    }

    @Override
    protected boolean onClose() {
        //退出程序时，配置文件记得保存一下
        DataMover.saveData();
        return true;  //欢迎窗口点击直接关闭就可以了
    }

    @Override
    protected void initWindowContent() {
        //首先设置窗口的根容器（一个窗口有且仅有一个根容器）
        setContentPane(new EntryContentPane());//自己写的，比较美观
        //首先设置布局
        setLayout(new MigLayout("insets 0",
                "25%[20%]10%[20%]25%",
                "30%[10%]5%[15%]10%[15%]5%[15%]5%"));
        //其次是添加单机游戏按钮
        addComponent(this,"entryWindow.button.localGame",
                new BetterButton("单机游戏", "/image/boxingRight.png", "/image/boxingLeft.png"),
                "cell 0 0, span 2 1, grow", button -> {
            button.addActionListener(_ -> service.openLocalGame());
        });

    }
}
