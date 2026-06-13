package com.chess.UI.dialog.DialogForWebsite;

import com.chess.Game.Audio.ChessSound;
import com.chess.Game.Audio.SoundType;
import com.chess.Game.Data;
import com.chess.Game.GameRecord.GameMode;
import com.chess.Game.Model.Part;
import com.chess.UI.component.button.BetterButton;
import com.chess.UI.component.panel.universalContentPane;
import com.chess.UI.dialog.AbstractDialog;
import com.chess.UI.service.WebsiteService;
import com.chess.UI.service.WebsiteService.Side;
import com.chess.UI.window.EntryWindow;
import com.chess.UI.window.GameWindow;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

import static com.chess.UI.service.WebsiteService.getService;

public class ChoosePartDialog extends AbstractDialog<WebsiteService> {
    private final Side side;
    private final AbstractDialog<?> parent;
    public ChoosePartDialog(AbstractDialog parent, Side side){
        super(parent, "选择势力", new Dimension(500, 400), WebsiteService.class);
        this.side = side;
        this.parent = parent;
        setCloseAction(_ -> {
            this.closeDialog();
            parent.openDialog();
        });
        initChoosePartDialog();
    }
    private void initChoosePartDialog(){
        setContentPane(new universalContentPane(Data.AccountInfo.Skin.Wooden_Background,
                "选择势力", "黑体", 25, 50, 500, 400, 30, 1, universalContentPane.BgPhoto.HeiShan));
        setLayout(new MigLayout("insets 0", "5%[20%]10%[12%]6%[12%]10%[20%]5%", "15%[12%]5%[12%]5%[12%]5%[12%]5%[12%]5%"));
        addComponent(this, "choosePartDialog.JLabel.myPart",
                new JLabel("我方：", SwingConstants.CENTER), "cell 0 0, span 2 1, grow",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 25));
                    label.setForeground(Color.BLACK);
                    getService().initMyPartLabel(label);
                    if(getService().getMyPart() != null) {
                        if(getService().getMyPart() == Part.Red) label.setText("<html>我方：<font color='red'>红方</font></html>");
                        else label.setText("<html>我方：<font color='black'>黑方</font></html>");
                    }
                });
        addComponent(this, "choosePartDialog.JLabel.enemyPart",
                new JLabel("对方：", SwingConstants.CENTER), "cell 2 0, span 2 1, grow",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 25));
                    label.setForeground(Color.BLACK);
                    getService().initEnemyPartLabel(label);
                    if(getService().getEnemyPart() != null) {
                        if(getService().getEnemyPart() == Part.Red) label.setText("<html>对方：<font color='red'>红方</font></html>");
                        else label.setText("<html>对方：<font color='black'>黑方</font></html>");
                    }
                });
        addComponent(this, "choosePartDialog.BetterButton.selectRed",
                new BetterButton("选择红方", Color.RED), "cell 1 1, span 2 1, grow",
                betterButton -> betterButton.addActionListener(_ ->{
                    if(!getService().isEnemyInGame()) getService().choosePart(side, Part.Red);
                    else ((JLabel)getComponent("choosePartDialog.JLabel.stateMessage")).setText("对方已在游戏中，无法改变势力");
                }));
        addComponent(this, "choosePartDialog.BetterButton.selectBlack",
                new BetterButton("选择黑方", Color.BLACK), "cell 1 2, span 2 1, grow",
                betterButton -> betterButton.addActionListener(_ ->{
                    if(!getService().isEnemyInGame()) getService().choosePart(side, Part.Black);
                    else ((JLabel)getComponent("choosePartDialog.JLabel.stateMessage")).setText("对方已在游戏中，无法改变势力");
                }));
        addComponent(this, "choosePartDialog.BetterButton.randomSelect",
                new BetterButton("随机选择", new Color(50, 73, 55)), "cell 1 3, span 2 1, grow",
                betterButton -> betterButton.addActionListener(_ -> {
                    if(!getService().isEnemyInGame()) getService().randomPart(side);
                    else ((JLabel)getComponent("choosePartDialog.JLabel.stateMessage")).setText("对方已在游戏中，无法改变势力");
                }));
        addComponent(this, "choosePartDialog.JLabel.stateMessage",
                new JLabel("", SwingConstants.CENTER), "cell 0 4, span 3 1, grow",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 18));
                    label.setForeground(Color.BLACK);
                    getService().initChoosePartTipLabel(label);
                    if(getService().isEnemyInGame()) label.setText("对方已进入游戏，请尽快进入游戏");
                });
        addComponent(this, "choosePartDialog.BetterButton.next",
                new BetterButton(null, "/image/goNext.png", 0, 15), "cell 3 4, grow",
                betterButton -> betterButton.addActionListener(_ -> {
                    if(getService().checkPart()){
                        this.closeDialog();
                        parent.closeDialog();
                        EntryWindow.getEntryWindow().hideWindow();
                        ChessSound.stopSound(SoundType.CENTRAL_HALL);
                        new GameWindow(GameMode.playOnWebsite, this, null, getService().getMyPart()).openWindow();
                    }
                }));
    }




}
