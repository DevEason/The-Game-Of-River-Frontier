package com.chess.UI.dialog.DialogForAccount;

import com.chess.Game.Data;
import com.chess.Game.GameRecord.GameRecord;
import com.chess.UI.component.JField.BetterTextField;
import com.chess.UI.component.button.BetterButton;
import com.chess.UI.component.otherComponents.universalContentPane;
import com.chess.UI.dialog.AbstractDialog;
import com.chess.UI.service.HistoryService;
import com.chess.UI.window.AbstractWindow;
import com.chess.UI.window.HistoryWindow;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

public class GameNameChangeDialog extends AbstractDialog<HistoryService> {
    private final GameRecord gameRecord;
    public GameNameChangeDialog(AbstractWindow<?> parent, GameRecord gameRecord) {
        super(parent, "更改游戏名", new Dimension(500,250), HistoryService.class);
        this.gameRecord = gameRecord;
        initDialogContent();
    }

    private void initDialogContent() {
        setContentPane(new universalContentPane(Data.AccountInfo.Skin.Wooden_Background,
                "更改游戏名", "黑体", 30, 40, 500, 300, 40, 1, universalContentPane.BgPhoto.HeiShan));
        setLayout(new MigLayout("insets 0", "3%[33%]2%[24%]2%[33%]3%", "35%[25%]10%[25%]5%"));
        addComponent(this, "historyWindow.gameNameChangeDialog.JLabel.enterNewGameName",
                new JLabel("请输入新的游戏名", SwingConstants.CENTER), "cell 0 0, grow, center",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 20));
                    label.setForeground(Color.BLACK);
                }
        );
        addComponent(this, "historyWindow.gameNameChangeDialog.betterTextField.enterNewGameName",
                new BetterTextField(true), "cell 1 0, span 2 1, grow",
        betterTextField -> {
                    betterTextField.setText(gameRecord.gameName);
        });
        addComponent(this, "historyWindow.gameNameChangeDialog.betterButton.confirm",
            new BetterButton("确定"), "cell 1 1, grow", button ->
                button.addActionListener(_ -> {
                    gameRecord.gameName = ((BetterTextField) getComponent(
                            "historyWindow.gameNameChangeDialog.betterTextField.enterNewGameName")).getText();
                    HistoryWindow.getHistoryWindow().initRecordList();
                    closeDialog();
            }));
    }
}
