package com.chess.UI.window;

import com.chess.Game.DataManager;
import com.chess.UI.component.panel.DisplayPanel;
import com.chess.UI.component.contentPane.GameContentPane;
import com.chess.UI.service.GameService;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

import static com.chess.UI.window.HistoryWindow.getHistoryWindow;

public class GameWindow extends AbstractWindow<GameService> {
    public boolean seeHistory;
    AbstractWindow<?> parent;

    public GameWindow(String title, Boolean seeHistory, AbstractWindow<?> parent) {
        super(title, new Dimension(1200,837), false, GameService.class);
        this.seeHistory = seeHistory;
        this.parent = parent;
        setLayout(null);
        setCloseAction(_ -> {
            this.hideWindow();
            if(seeHistory){
                getHistoryWindow().openWindow();
            }else {
                if (!service.isOver && !service.isStop) {
                    int result = JOptionPane.showConfirmDialog(
                        this,
                        "游戏还在进行，确定要暂停并退出吗？",
                        "退出确认",
                        JOptionPane.YES_NO_OPTION
                    );
                    if (result == JOptionPane.YES_OPTION) {
                        DataManager.saveData();
                        parent.openWindow();
                    }
                }else {
                    DataManager.saveData();
                    parent.openWindow();
                }
            }
        });
        initWindowContent();
    }

    @Override
    protected void initWindowContent() {
        getContentPane().removeAll();
        setContentPane(new GameContentPane());
        setLayout(new MigLayout("insets 0","1000[200]","[200]"));
        if(seeHistory){
            addComponent(this,"gameWindow.panel.displayPanel",
            new DisplayPanel(),"cell 0 0,grow");
        }
        revalidate();
        repaint();
    }
}
