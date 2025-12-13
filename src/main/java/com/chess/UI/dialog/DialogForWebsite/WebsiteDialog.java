package com.chess.UI.dialog.DialogForWebsite;

import com.chess.Game.Audio.ChessSound;
import com.chess.Game.Audio.SoundType;
import com.chess.Game.Data;
import com.chess.UI.component.button.BetterButton;
import com.chess.UI.component.otherComponents.universalContentPane;
import com.chess.UI.dialog.AbstractDialog;
import com.chess.UI.service.WebsiteService;
import com.chess.UI.window.EntryWindow;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

public class WebsiteDialog extends AbstractDialog<WebsiteService> {
    public WebsiteDialog() {
        super(EntryWindow.getEntryWindow(), "网络连接", new Dimension(600, 500), WebsiteService.class);
        initWebsiteDialog();
        ChessSound.stopSound(SoundType.CENTRAL_HALL);
        ChessSound.playSound(SoundType.LAN, true);
    }

    private void initWebsiteDialog(){
        setContentPane(new universalContentPane(Data.AccountInfo.Skin.Wooden_Background,
                "网络连接", "黑体", 30, 50, 600, 500, 30, 1, universalContentPane.BgPhoto.HongRi));
        setLayout(new MigLayout("insets 0", "30%[40%]30%", "30%[20%]10%[20%]20%"));
        addComponent(this, "websiteDialog.button.createRoom",
                new BetterButton("创建房间", "/image/createRoom.png", 80),
                "cell 0 0, grow", betterButton -> {
                    betterButton.addActionListener(_ -> {
                        closeDialog();
                        new CreateRoomDialog(this).openDialog();
                    });
                });
        addComponent(this, "websiteDialog.button.joinRoom",
                new BetterButton("加入房间", "/image/joinRoom.png", 80),
                "cell 0 1, grow", betterButton -> {
                    betterButton.addActionListener(_ -> {
                        closeDialog();
                        new JoinRoomDialog(this).openDialog();
                    });
                });
        setCloseAction(
                dialog -> {
                    ChessSound.stopSound(SoundType.LAN);
                    ChessSound.playSound(SoundType.CENTRAL_HALL, true);
                }
        );
    }
}
