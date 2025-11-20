package com.chess.UI.window;

import com.chess.Data.DataMover;
import com.chess.UI.component.GameContentPane;
import com.chess.UI.service.GameService;
import org.ietf.jgss.GSSManager;

import javax.swing.*;
import java.awt.*;

import static com.chess.UI.window.EntryWindow.getEntryWindow;

public class GameWindow extends AbstractWindow<GameService> {
    /**
     * 所有继承自此类实现的窗口，都需要添加以下几个参数，用于快速设定窗口必要属性
     * @param title       窗口标题
     */
    public GameWindow(String title) {
        super(title, new Dimension(1200,837), false, GameService.class);
        initWindowContent();
    }

    @Override
    protected boolean onClose() {
        if (!service.isOver && !service.isStop) {
            int result = JOptionPane.showConfirmDialog(
                this,
                "游戏还在进行，确定要暂停并退出吗？",
                "退出确认",
                JOptionPane.YES_NO_OPTION
            );
            if (result == JOptionPane.YES_OPTION) {
                DataMover.saveData();
                getEntryWindow().openWindow();
                return true;
            }
            return false;
        }
        DataMover.saveData();
        getEntryWindow().openWindow();
        return true;
    }

    @Override
    protected void initWindowContent() {
        setContentPane(new GameContentPane());

    }
}
