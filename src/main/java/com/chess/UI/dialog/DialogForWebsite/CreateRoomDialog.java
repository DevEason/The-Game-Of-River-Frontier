package com.chess.UI.dialog.DialogForWebsite;

import com.chess.Game.Data;
import com.chess.UI.component.button.BetterButton;
import com.chess.UI.component.otherComponents.universalContentPane;
import com.chess.UI.dialog.AbstractDialog;
import com.chess.UI.service.GameService;
import com.chess.UI.service.WebsiteService;
import com.chess.UI.service.WebsiteService.Side;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

import static com.chess.UI.service.WebsiteService.getService;

public class CreateRoomDialog extends AbstractDialog<WebsiteService> {
    String ip;
    public CreateRoomDialog(AbstractDialog parent) {
        super(parent, "创建房间", new Dimension(600, 500), WebsiteService.class);
        ip = getService().getLocalIP();
        setCloseAction(_ -> {
            getService().giveUpCreateRoom();
            this.closeDialog();
            parent.openDialog();
        });
        initCreateRoomDialog();
    }
    private void initCreateRoomDialog(){
        setContentPane(new universalContentPane(Data.AccountInfo.Skin.Wooden_Background,
                "创建房间", "黑体", 25, 50, 600, 500, 30, 1,
                universalContentPane.BgPhoto.ZhuZi, -400, 0));
        setLayout(new MigLayout("insets 0", "5%[10%]10%[15%]15%[15%]5%[15%]10%", "20%[15%]10%[15%]5%[15%]5%[10%]5%"));
        addComponent(this, "createRoomDialog.label.ip",
                new JLabel("本机IP", SwingConstants.CENTER), "cell 0 0, grow", jLabel -> {
                    jLabel.setFont(new Font("黑体", Font.BOLD, 25));
                    jLabel.setForeground(Color.BLACK);
                });
        addComponent(this, "createRoomDialog.JLabel.LocalIP",
                new JLabel(getService().getLocalIP(), SwingConstants.CENTER), "cell 1 0, span 2 1, grow", label -> {
                label.setFont(new Font("黑体", Font.BOLD, 25));
                label.setForeground(Color.BLACK);
        });
        addComponent(this, "createRoomDialog.betterButton.refreshLocalIP",
                new BetterButton("刷新"), "cell 3 0, grow", betterButton -> {
                    betterButton.addActionListener(_ -> {
                        ((JLabel) getComponent(
                        "createRoomDialog.JLabel.LocalIP")).setText(getService().getLocalIP());
                        System.out.println("刷新本机IP: " + service.getLocalIP());
                    });
                });
        addComponent(this, "createRoomDialog.betterButton.create",
                new BetterButton("创建"), "cell 1 1, grow", betterButton -> {
                    betterButton.addActionListener(_ -> {
                        getService().createRoom();
                    });
                });
        addComponent(this, "createRoomDialog.betterButton.cancel",
                new BetterButton("取消"), "cell 2 1, grow", betterButton -> {
                    betterButton.addActionListener(_ -> {
                        getService().giveUpCreateRoom();
                        ((JLabel)getComponent("createRoomDialog.JLabel.stateMessage")).setText("取消");
                    });
                });
        addComponent(this, "createRoomDialog.JLabel.stateMessage",
                new JLabel("", SwingConstants.LEFT), "cell 0 2, span 4 1, grow",
                jLabel -> {
                    jLabel.setFont(new Font("黑体", Font.PLAIN, 25));
                    jLabel.setForeground(Color.BLACK);
                    getService().initCreateRoomLabel(jLabel);
                });
        addComponent(this, "createRoomDialog.betterButton.choosePart",
                new BetterButton(null, "/image/goNext.png", 0, 15), "cell 3 3, grow", betterButton -> {
                    betterButton.addActionListener(_ -> {
                        if(getService().isSucceedInConnect()){
                            this.closeDialog();
                            new ChoosePartDialog(this, Side.HOST).openDialog();
                        }
                    });
                });
    }
}
