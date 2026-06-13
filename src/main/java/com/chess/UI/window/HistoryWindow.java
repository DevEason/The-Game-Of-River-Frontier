package com.chess.UI.window;

import com.chess.Game.Audio.ChessSound;
import com.chess.Game.Audio.SoundType;
import com.chess.Game.Data;
import com.chess.Game.GameRecord.GameMode;
import com.chess.UI.component.JField.BetterTextField;
import com.chess.UI.component.panel.BetterScrollPane;
import com.chess.UI.component.otherComponents.GameListItem;
import com.chess.UI.component.panel.universalContentPane;
import com.chess.UI.dialog.DialogForAccount.GameNameChangeDialog;
import com.chess.UI.layout.ListLayout;
import com.chess.UI.service.HistoryService;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

import static com.chess.UI.window.EntryWindow.getEntryWindow;

public class HistoryWindow extends AbstractWindow<HistoryService> {
    static HistoryWindow historyWindow = new HistoryWindow();
    public static HistoryWindow getHistoryWindow(){
        Data.updateGameResult(); Data.updateChessLevel();
        return historyWindow;
    }
    private HistoryWindow() {
        super("历史战绩", new Dimension(1000,800), false, HistoryService.class);
        setCloseAction(_ -> {
            this.dispose();
            ChessSound.stopHistorySound();
            getEntryWindow().openWindow();
            ChessSound.playSound(SoundType.CENTRAL_HALL, true);
        });
        initWindowContent();
    }

    @Override
    public void initWindowContent() {
        // 背景自适应窗口大小
        setContentPane(new universalContentPane(
                Data.AccountInfo.Skin.Wooden_Background,
                "历史战绩","楷体",90,100,
                getWidth(), getHeight(), // 关键修改
                40,1, universalContentPane.BgPhoto.HongRi));
        setLayout(new MigLayout("insets 0", "15![250!]5![175!]20![500!]15!",
                "120![60!]15![60!]15![80!]15![60!]15![80!]15![80!][120!]40!"));

        //棋力等级
        addComponent(this, "historyWindow.label.chessLevel",
                new JLabel("棋力等级",SwingConstants.CENTER), "cell 0 0, grow",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 30));
                    label.setForeground(Color.BLACK);
                });
        addComponent(this, "historyWindow.label.chessLevelValue",
                new JLabel(String.format("%.1f", Data.data.accountInfo.level), SwingConstants.CENTER),
                "cell 1 0, grow", label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 30));
                    label.setForeground(new Color(145, 109, 242));
                });
        //累计对决（概览）
        addComponent(this, "historyWindow.label.totalBattle",
                new JLabel("累计对决",SwingConstants.CENTER), "cell 0 1, grow",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 30));
                    label.setForeground(Color.BLACK);
                });
        addComponent(this, "historyWindow.label.totalBattleValue",
                new JLabel(String.valueOf(Data.data.listOfGameRecord.size()),
                        SwingConstants.CENTER), "cell 1 1, grow",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 30));
                    label.setForeground(new Color(54, 108, 241));
                });
        //累计对决（细节）
        addComponent(this, "historyWindow.label.totalDetails",
                new JLabel("<html><div style=\"text-align:center;\">"
                        + "累计 " +
                        "<font color = '#854CFF'>胜</font>" +
                        "/<font color = '#EE7B22'>平</font>" +
                        "/<font color = 'red'>负</font>" +
                        "<br>(不包括自娱自乐)</div></html>",SwingConstants.CENTER),
                "cell 0 2, grow", label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 30));
                    label.setForeground(Color.BLACK);
                });
        addComponent(this, "historyWindow.label.totalDetailsValue",
                new JLabel("<html><font color = '#366CF1'>" +
                        (Data.data.accountInfo.winOnline + Data.data.accountInfo.winAI) + "</font>"
                        + "/<font color = '#EE7B22'>" +
                        (Data.data.accountInfo.drawOnline + Data.data.accountInfo.drawAI) + "</font>"
                        + "/<font color = 'red'>" +
                        (Data.data.accountInfo.loseOnline + Data.data.accountInfo.loseAI) + "</font>",
                        SwingConstants.CENTER), "cell 1 2, grow",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 30));
                    label.setForeground(Color.BLACK);
                });
        //自娱自乐
        addComponent(this, "historyWindow.label.selfPlay",
                new JLabel("<html>自娱自乐</html>",
                        SwingConstants.CENTER), "cell 0 3, grow",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 30));
                    label.setForeground(Color.BLACK);
                });
        addComponent(this, "historyWindow.label.selfPlayValue",
                new JLabel(String.valueOf(Data.getGameNum(GameMode.playWithMyself)),
                        SwingConstants.CENTER), "cell 1 3, grow",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 30));
                    label.setForeground(Color.BLACK);
                });
        //AI陪练
        addComponent(this, "historyWindow.label.aiBattle",
                new JLabel("<html><div style=\"text-align:center;\">"
                        + "AI陪练 <font color = '#366CF1'>总</font><br>" +
                        "<font color = '#854CFF'>胜</font>" +
                        "/<font color = '#EE7B22'>平</font>" +
                        "/<font color = 'red'>负</font>" +
                        "/<font color = 'green'>待续</font></div></html>",SwingConstants.CENTER),
                "cell 0 4, grow",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 30));
                    label.setForeground(Color.BLACK);
                });
        addComponent(this, "historyWindow.label.aiBattleValue",
                new JLabel("<html><div style=\"text-align:center;\">"
                        + "<font color = '#366CF1'>" + Data.getGameNum(GameMode.playWithAI) + "</font>"
                        + "<br><font color = '#854CFF'>" + Data.data.accountInfo.winAI + "</font>"
                        + "/<font color = '#EE7B22'>" + Data.data.accountInfo.drawAI + "</font>"
                        + "/<font color = 'red'>" + Data.data.accountInfo.loseAI + "</font>"
                        + "/<font color = 'green'>" + Data.data.accountInfo.notOverAI + "</font></div></html>",
                        SwingConstants.CENTER), "cell 1 4, grow",
                label -> label.setFont(new Font("黑体", Font.BOLD, 30)));
        //联机游戏
        addComponent(this, "historyWindow.label.websiteBattle",
                new JLabel("<html><div style=\"text-align:center;\">"
                        + "联机游戏 <font color = '#366CF1'>总</font><br>" +
                        "<font color = '#854CFF'>胜</font>" +
                        "/<font color = '#EE7B22'>平</font>" +
                        "/<font color = 'red'>负</font></div></html>",SwingConstants.CENTER),
                "cell 0 5, grow", label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 30));
                    label.setForeground(Color.BLACK);
                });
        addComponent(this, "historyWindow.label.websiteBattleValue",
                new JLabel("<html><div style=\"text-align:center;\">"
                        + "<font color = '#366CF1'>" + Data.getGameNum(GameMode.playOnWebsite) + "</font>"
                        + "<br><font color = '#854CFF'>" + Data.data.accountInfo.winOnline + "</font>"
                        + "/<font color = '#EE7B22'>" + Data.data.accountInfo.drawOnline + "</font>"
                        + "/<font color = 'red'>" + Data.data.accountInfo.loseOnline + "</font></div></html>",
                        SwingConstants.CENTER), "cell 1 5, grow",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 30));
                    label.setForeground(Color.BLACK);
                });
        //搜索栏
        addComponent(this,"historyWindow.betterTextField.searchField",
                new BetterTextField(true),"cell 2 0, grow",
                field -> field.addKeyListener(service.refreshListAdapter()));
        initRecordList();
        ChessSound.stopSound(SoundType.CENTRAL_HALL);
        ChessSound.playHistorySound();
    }

    public void initRecordList(){
        JTextField searchField = this.getComponent("historyWindow.betterTextField.searchField");
        String search = searchField.getText();
        //装载所有项目Item的面板，这里使用ListLayout来展示为列表形式
        JPanel listPanel = new JPanel();
        listPanel.setOpaque(false);
        listPanel.setLayout(new ListLayout());
        //获取游戏记录列表，开始装载
        Data.data.listOfGameRecord.stream()
            .filter(gameRecord -> gameRecord.gameName != null &&
                        (gameRecord.gameName.contains(search) ||
                        gameRecord.gameMode.name().contains(search) ||
                        (gameRecord.startTime.toLocalDate().toString() + "  " + gameRecord.startTime.toLocalTime().withNano(0)).contains(search) ||
                        gameRecord.listOfState.getLast().toString().contains(search) ||
                        (gameRecord.gameMode == GameMode.playWithAI && (("AI深度：" + gameRecord.aiDepth).contains(search))) ||
                        String.valueOf(gameRecord.gameID).contains(search) ||
                        (gameRecord.listOfMove.size() + "步").contains(search) ||
                        (gameRecord.webOpponentName != null && ("对手：" + gameRecord.webOpponentName).contains(search)) ||
                        (gameRecord.gameMode == GameMode.playOnWebsite && ("[" + gameRecord.webOpponentLevel + "级]").contains(search)) ||
                        (gameRecord.myPart != null && ("我方：" + gameRecord.myPart.getName()).contains(search))))
            .sorted((a, b) -> Integer.compare(b.gameID, a.gameID)) // 按gameID倒序排列
            .forEach(gameRecord ->      //GameListItem是自定义列表Item组件，很好看的
                    this.addComponent(listPanel, "historyWindow.scrollPanel.item."+ gameRecord.gameID,
                         new GameListItem(gameRecord), null, item -> {
                    item.setClickAction(() -> service.enterGame(gameRecord));
                    item.configurePopupMenu(menu -> {
                        JMenuItem deleteRecord = new JMenuItem("删除该记录");
                            deleteRecord.setFont(new Font("仿宋",Font.BOLD,18));
                            deleteRecord.addActionListener(_ -> service.deleteRecord(gameRecord));
                            deleteRecord.setBackground(new Color(196, 207, 255, 255));
                        JMenuItem changeGameName = new JMenuItem("重命名");
                            changeGameName.setFont(new Font("仿宋",Font.BOLD,18));
                            changeGameName.addActionListener(_ ->
                                    new GameNameChangeDialog(this,gameRecord).openDialog());
                            changeGameName.setBackground(new Color(196, 207, 255, 255));
                        menu.setBackground(new Color(73, 113, 232, 255));
                        menu.add(changeGameName);
                        menu.add(deleteRecord);
                    });
                }));
        //如果原本就有此组件，那么就移除
        JScrollPane recordList = this.getComponent("history.scroll.recordList");
        if(recordList != null) this.remove(recordList);
        //替换成一个全新的项目列表组件
        recordList = new BetterScrollPane(listPanel);
        this.addComponent("history.scroll.recordList", recordList,
                "cell 2 1, span 1 6, grow", null);
        revalidate();
        repaint();
    }

    public void refreshText(){
        //棋力等级
        ((JLabel)getComponent("historyWindow.label.chessLevelValue")).
                setText(String.format("%.1f", Data.data.accountInfo.level));
        //累计对决（概览）
        ((JLabel)getComponent("historyWindow.label.totalBattleValue")).
                setText(String.valueOf(Data.data.listOfGameRecord.size()));
        //累计对决（细节）
        ((JLabel)getComponent("historyWindow.label.totalDetailsValue")).
                setText("<html><font color = '#366CF1'>" +
                        (Data.data.accountInfo.winOnline + Data.data.accountInfo.winAI) + "</font>"
                        + "/<font color = '#EE7B22'>" +
                        (Data.data.accountInfo.drawOnline + Data.data.accountInfo.drawAI) + "</font>"
                        + "/<font color = 'red'>" +
                        (Data.data.accountInfo.loseOnline + Data.data.accountInfo.loseAI) + "</font>");
        //自娱自乐
        ((JLabel)getComponent("historyWindow.label.selfPlayValue")).
                setText(String.valueOf(Data.getGameNum(GameMode.playWithMyself)));
        //AI陪练
        ((JLabel)getComponent("historyWindow.label.aiBattleValue")).
                setText("<html><div style=\"text-align:center;\">"
                        + "<font color = '#366CF1'>" + Data.getGameNum(GameMode.playWithAI) + "</font>"
                        + "<br><font color = '#854CFF'>" + Data.data.accountInfo.winAI + "</font>"
                        + "/<font color = '#EE7B22'>" + Data.data.accountInfo.drawAI + "</font>"
                        + "/<font color = 'red'>" + Data.data.accountInfo.loseAI + "</font>"
                        + "/<font color = 'green'>" + Data.data.accountInfo.notOverAI + "</font></div></html>");
        //联机游戏
        ((JLabel)getComponent("historyWindow.label.websiteBattleValue")).
                setText("<html><div style=\"text-align:center;\">"
                        + "<font color = '#366CF1'>" + Data.getGameNum(GameMode.playOnWebsite) + "</font>"
                        + "<br><font color = '#854CFF'>" + Data.data.accountInfo.winOnline + "</font>"
                        + "/<font color = '#EE7B22'>" + Data.data.accountInfo.drawOnline + "</font>"
                        + "/<font color = 'red'>" + Data.data.accountInfo.loseOnline + "</font></div></html>");
    }
}
