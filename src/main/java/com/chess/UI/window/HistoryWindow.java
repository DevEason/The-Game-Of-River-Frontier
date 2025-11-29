package com.chess.UI.window;

import com.chess.Game.Data;
import com.chess.Game.GameRecord.GameMode;
import com.chess.UI.component.button.BetterButton;
import com.chess.UI.component.otherComponents.universalContentPane;
import com.chess.UI.service.HistoryService;
import net.miginfocom.swing.MigLayout;

import java.awt.*;

import static com.chess.UI.window.EntryWindow.getEntryWindow;

public class HistoryWindow extends AbstractWindow<HistoryService> {
    static HistoryWindow historyWindow = new HistoryWindow();

    public static HistoryWindow getHistoryWindow(){
        return historyWindow;
    }

    private HistoryWindow() {
        super("历史战绩", new Dimension(1000,800), false, HistoryService.class);
        setCloseAction(_ -> {
            this.dispose();
            getEntryWindow().openWindow();
        });
        initWindowContent();
    }

    @Override
    protected void initWindowContent() {
        setContentPane(new universalContentPane(Data.AccountInfo.Skin.Wooden_Background,
                "历史战绩","楷体",90,100,1000,800,40,1));
        setLayout(new MigLayout("insets 0", "40%[20%]40%", "40%[20%]40%"));
        addComponent(this, "historyWindow.button.testSeeHistory",
            new BetterButton("测试查看历史"), "cell 0 0, grow",
            button -> button.addActionListener(_ -> {
                this.hideWindow();
                new GameWindow(GameMode.seeHistory,this).openWindow();;
            })
        );
    }
}
