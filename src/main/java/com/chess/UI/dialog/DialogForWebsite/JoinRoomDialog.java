package com.chess.UI.dialog.DialogForWebsite;

import com.chess.Game.Data;
import com.chess.UI.component.JField.BetterTextField;
import com.chess.UI.component.button.BetterButton;
import com.chess.UI.component.otherComponents.universalContentPane;
import com.chess.UI.dialog.AbstractDialog;
import com.chess.UI.service.WebsiteService;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

public class JoinRoomDialog extends AbstractDialog<WebsiteService> {
    public JoinRoomDialog(AbstractDialog parent){
        super(parent, "加入房间", new Dimension(600, 500), WebsiteService.class);
        super.setModal(false);
        setCloseAction(_ -> {
            service.giveUpJoinRoom();
            this.closeDialog();
            parent.openDialog();
        });
        initJoinRoomDialog();
    }

    private void initJoinRoomDialog(){
        setContentPane(new universalContentPane(Data.AccountInfo.Skin.Grid_Background,
                "加入房间", "黑体", 25, 50, 600, 500, 30, 1));
        setLayout(new MigLayout("insets 0", "5%[15%]5%[10%]15%[20%]20%", "20%[15%]5%[15%]5%[15%]5%[15%]5%"));
        addComponent(this, "JoinRoomDialog.JLabel.enterOpponentIP",
                new JLabel("输入对手IP", SwingConstants.CENTER), "cell 0 0, grow", label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 25));
                    label.setForeground(Color.BLACK);
                });
        addComponent(this, "JoinRoomDialog.betterTextField.enterOpponentIP",
                new BetterTextField(true), "cell 1 0, span 2 1, grow");
        addComponent(this, "JoinRoomDialog.betterButton.join",
                new BetterButton("加入"), "cell 1 1, grow", betterButton -> {
                    betterButton.addActionListener(_ -> {
                        String opponentIP = ((BetterTextField) getComponent("JoinRoomDialog.betterTextField.enterOpponentIP")).getText();
                        service.joinRoom(opponentIP);
                    });
                });
        addComponent(this, "JoinRoomDialog.betterButton.cancel",
                new BetterButton("取消"), "cell 2 1, grow", betterButton -> {
                    betterButton.addActionListener(_ -> {
                        service.giveUpJoinRoom();
                    });
                });
        addComponent(this, "JoinRoomDialog.JLabel.stateMessage",
                new JLabel("", SwingConstants.CENTER), "cell 0 2, span 3 1, grow", label -> {
                    label.setFont(new Font("黑体", Font.PLAIN, 25));
                    label.setForeground(Color.BLACK);
                    service.initJoinRoomLabel(label);
                });
        addComponent(this, "JoinRoomDialog.betterButton.choosePart",
                new BetterButton(null, "/image/goNext.png"), "cell 2 3, grow",
                betterButton -> betterButton.addActionListener(_ -> {
                    if(service.isSucceedInJoin()){
                        this.closeDialog();
                        new ChoosePartDialog(this).openDialog();
                    }
                }));

    }
}
