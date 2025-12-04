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

public class CreateRoomDialog extends AbstractDialog<WebsiteService> {
    String ip;
    public CreateRoomDialog(AbstractDialog parent) {
        super(parent, "创建房间", new Dimension(600, 500), WebsiteService.class);
        super.setModal(false);
        ip = service.getIP();
        setCloseAction(_ -> {
            service.giveUpCreateRoom();
            this.closeDialog();
            parent.openDialog();
        });
        initCreateRoomDialog();
    }
    private void initCreateRoomDialog(){
        setContentPane(new universalContentPane(Data.AccountInfo.Skin.Grid_Background,
                "创建房间", "黑体", 25, 50, 600, 500, 30, 1));
        setLayout(new MigLayout("insets 0", "10%[10%]5%[15%]15%[15%]5%[15%]10%", "20%[15%]5%[15%]5%[15%]5%[15%]5%"));
        addComponent(this, "createRoomDialog.label.ip",
                new JLabel("本机IP", SwingConstants.CENTER), "cell 0 0, grow", jLabel -> {
                    jLabel.setFont(new Font("黑体", Font.BOLD, 25));
                    jLabel.setForeground(Color.BLACK);
                });
        addComponent(this, "createRoomDialog.betterTextField.enterIP",
                new BetterTextField(true), "cell 1 0, span 2 1, grow");
        addComponent(this, "createRoomDialog.betterButton.getLocalIP",
                new BetterButton("获取本机IP"), "cell 3 0, grow", betterButton -> {
                    betterButton.addActionListener(_ -> {
                        ((BetterTextField) getComponent(
                        "createRoomDialog.betterTextField.enterIP")).setText(service.getIP());
                    });
                });
        addComponent(this, "createRoomDialog.betterButton.create",
                new BetterButton("创建"), "cell 1 1, grow", betterButton -> {
                    betterButton.addActionListener(_ -> {
                        service.createRoom();
                    });
                });
        addComponent(this, "createRoomDialog.betterButton.cancel",
                new BetterButton("取消"), "cell 2 1, grow", betterButton -> {
                    betterButton.addActionListener(_ -> {
                        service.giveUpCreateRoom();
                    });
                });
        addComponent(this, "createRoomDialog.JLabel.stateMessage",
                new JLabel("", SwingConstants.LEADING), "cell 0 2, span 4 1, grow",
                jLabel -> {
                    jLabel.setFont(new Font("黑体", Font.PLAIN, 25));
                    jLabel.setForeground(Color.BLACK);
                    service.initCreateRoomLabel(jLabel);
                });
        addComponent(this, "createRoomDialog.betterButton.choosePart",
                new BetterButton(null, "/image/goNext.png"), "cell 3 3, grow", betterButton -> {
                    betterButton.addActionListener(_ -> {
                        if(service.isSucceedInConnect()){
                            this.closeDialog();
                            new ChoosePartDialog(this).openDialog();
                        }
                    });
                });
    }
}
