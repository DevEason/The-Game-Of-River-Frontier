package com.chess.UI.dialog.DialogForWebsite;

import com.chess.Game.Data;
import com.chess.UI.component.JField.BetterTextField;
import com.chess.UI.component.button.BetterButton;
import com.chess.UI.component.otherComponents.universalContentPane;
import com.chess.UI.dialog.AbstractDialog;
import com.chess.UI.service.WebsiteService;
import com.chess.UI.service.WebsiteService.Side;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

import static com.chess.UI.service.WebsiteService.getService;

public class JoinRoomDialog extends AbstractDialog<WebsiteService> {
    public JoinRoomDialog(AbstractDialog parent){
        super(parent, "加入房间", new Dimension(600, 500), WebsiteService.class);
        setCloseAction(_ -> {
            getService().giveUpJoinRoom();
            this.closeDialog();
            parent.openDialog();
        });
        initJoinRoomDialog();
    }

    private void initJoinRoomDialog(){
        setContentPane(new universalContentPane(Data.AccountInfo.Skin.Wooden_Background,
                "加入房间", "黑体", 25, 50, 600, 500, 30, 1,
                universalContentPane.BgPhoto.ZhuZi, -400, 0));
        setLayout(new MigLayout("insets 0", "5%[15%]5%[15%]20%[15%]5%[15%]5%", "20%[12%]5%[12%]5%[12%]5%[10%]2%[12%]5%"));
        addComponent(this, "joinRoomDialog.label.ip",
                new JLabel("本机IP", SwingConstants.CENTER), "cell 0 0, grow", jLabel -> {
                    jLabel.setFont(new Font("黑体", Font.BOLD, 25));
                    jLabel.setForeground(Color.BLACK);
                });
        addComponent(this, "joinRoomDialog.JLabel.LocalIP",
                new JLabel(getService().getLocalIP(), SwingConstants.CENTER), "cell 1 0, span 2 1, grow", label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 25));
                    label.setForeground(Color.BLACK);
                });
        addComponent(this, "joinRoomDialog.betterButton.refreshLocalIP",
                new BetterButton("刷新"), "cell 3 0, grow", betterButton -> {
                    betterButton.addActionListener(_ -> {
                        ((JLabel) getComponent(
                                "joinRoomDialog.JLabel.LocalIP")).setText(getService().getLocalIP());
                        System.out.println("刷新本机IP: " + getService().getLocalIP());
                    });
                });
        addComponent(this, "JoinRoomDialog.JLabel.enterOpponentIP",
                new JLabel("输入对手IP", SwingConstants.CENTER), "cell 0 1, grow", label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 25));
                    label.setForeground(Color.BLACK);
                });
        addComponent(this, "JoinRoomDialog.betterTextField.enterOpponentIP",
                new BetterTextField(true), "cell 1 1, span 2 1, grow",
                betterTextField -> betterTextField.setText(Data.data.accountInfo.lan.opponentIP));
        addComponent(this, "JoinRoomDialog.betterButton.join",
                new BetterButton("加入"), "cell 1 2, grow", betterButton -> {
                    betterButton.addActionListener(_ -> {
                        String opponentIP = ((BetterTextField) getComponent("JoinRoomDialog.betterTextField.enterOpponentIP")).getText();
                        getService().joinRoom(opponentIP);
                    });
                });
        addComponent(this, "JoinRoomDialog.betterButton.cancel",
                new BetterButton("取消"), "cell 2 2, grow", betterButton -> {
                    betterButton.addActionListener(_ -> {
                        getService().giveUpJoinRoom();
                        ((JLabel)getComponent("JoinRoomDialog.JLabel.stateMessage")).setText("取消");
                    });
                });
        addComponent(this, "JoinRoomDialog.JLabel.stateMessage",
                new JLabel("", SwingConstants.CENTER), "cell 0 3, span 4 1, grow", label -> {
                    label.setFont(new Font("黑体", Font.PLAIN, 25));
                    label.setForeground(Color.BLACK);
                    getService().initJoinRoomLabel(label);
                });
        addComponent(this, "JoinRoomDialog.betterButton.choosePart",
                new BetterButton(null, "/image/goNext.png", 0, 15), "cell 3 4, grow",
                betterButton -> betterButton.addActionListener(_ -> {
                    if(getService().isSucceedInJoin()){
                        this.closeDialog();
                        new ChoosePartDialog(this, Side.CLIENT).openDialog();
                    }
                }));

    }
}
