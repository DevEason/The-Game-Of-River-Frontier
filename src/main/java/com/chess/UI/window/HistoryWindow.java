package com.chess.UI.window;

import com.chess.Game.Data;
import com.chess.Game.GameRecord.GameMode;
import com.chess.UI.component.JField.BetterTextField;
import com.chess.UI.component.button.BetterButton;
import com.chess.UI.component.otherComponents.BetterScrollPane;
import com.chess.UI.component.otherComponents.GameListItem;
import com.chess.UI.component.otherComponents.universalContentPane;
import com.chess.UI.dialog.GameNameChangeDialog;
import com.chess.UI.layout.ListLayout;
import com.chess.UI.service.HistoryService;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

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
    public void initWindowContent() {
        setContentPane(new universalContentPane(Data.AccountInfo.Skin.Wooden_Background,
                "历史战绩","楷体",90,100,1000,800,40,1));
        setLayout(new MigLayout("insets 0", "5%[18%][8%]10%[50%]",
                "120![60!]15![60!]15![60!]15![60!]15![60!]15![245!]60!"));
        addComponent(this, "historyWindow.label.chessLevel",
                new JLabel("棋力等级",SwingConstants.CENTER), "cell 0 0, grow",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 30));
                    label.setForeground(Color.BLACK);
                });
        addComponent(this, "historyWindow.label.chessLevelValue",
                new JLabel(String.valueOf(Data.data.accountInfo.user.level),
                        SwingConstants.CENTER), "cell 1 0, grow",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 30));
                    label.setForeground(Color.BLACK);
                });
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
                    label.setForeground(Color.BLACK);
                });
        addComponent(this, "historyWindow.label.selfPlay",
                new JLabel("<html>自娱自乐<br>[总]</html>",
                        SwingConstants.CENTER), "cell 0 2, grow",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 30));
                    label.setForeground(Color.BLACK);
                });
        addComponent(this, "historyWindow.label.selfPlayValue",
                new JLabel(String.valueOf(Data.getGameNum(GameMode.playWithMyself)),
                        SwingConstants.CENTER), "cell 1 2, grow",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 30));
                    label.setForeground(Color.BLACK);
                });
        addComponent(this, "historyWindow.label.aiBattle",
                new JLabel("<html>AI陪练<br>[胜/总]</html>",SwingConstants.CENTER),
                "cell 0 3, grow",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 30));
                    label.setForeground(Color.BLACK);
                });
        addComponent(this, "historyWindow.label.aiBattleValue",
                new JLabel("0/" + Data.getGameNum(GameMode.playWithAI),
                        SwingConstants.CENTER), "cell 1 3, grow",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 30));
                    label.setForeground(Color.BLACK);
                });
        addComponent(this, "historyWindow.label.websiteBattle",
                new JLabel("<html>联机游戏<br>[胜/总]</html>",SwingConstants.CENTER),
                "cell 0 4, grow",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 30));
                    label.setForeground(Color.BLACK);
                });
        addComponent(this, "historyWindow.label.websiteBattleValue",
                new JLabel("0/" + Data.getGameNum(GameMode.playOnWebsite),
                        SwingConstants.CENTER), "cell 1 4, grow",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 30));
                    label.setForeground(Color.BLACK);
                });
//        addComponent(this, "historyWindow.button.testSeeHistory",
//                new BetterButton("测试查看历史"), "cell 0 5, grow",
//                button -> button.addActionListener(_ -> {
//                    this.hideWindow();
//                    new GameWindow(GameMode.seeHistory,this).openWindow();;
//                }));
        addComponent(this,"historyWindow.betterTextField.searchField",
                new BetterTextField(true),"cell 2 0, grow",
                field -> field.addKeyListener(service.refreshListAdapter()));
        initRecordList();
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
                .sorted((a, b) -> Integer.compare(b.gameID, a.gameID)) // 按gameID倒序排列
                .filter(gameRecord -> gameRecord.gameName != null &&
                        (gameRecord.gameName.contains(search) || gameRecord.gameMode.name().contains(search) ||
                                gameRecord.startTime.toString().contains(search) ||
                                gameRecord.listOfState.getLast().name().contains(search)))
            .forEach(gameRecord ->      //GameListItem是自定义列表Item组件，很好看的
                    this.addComponent(listPanel, "historyWindow.scrollPanel.item."+ gameRecord.gameID,
                         new GameListItem(gameRecord.gameName, gameRecord.gameMode.name(),
                                gameRecord.startTime.toLocalDate().toString() + "  " +
                                        gameRecord.startTime.toLocalTime().withNano(0),
                                    gameRecord.listOfState.getLast().name()),
                            null, item -> {
                    item.setClickAction(() -> service.enterGame(gameRecord));
                    item.configurePopupMenu(menu -> {
                        JMenuItem deleteRecord = new JMenuItem("删除该记录");
                            deleteRecord.setFont(new Font("仿宋",Font.BOLD,18));
                            deleteRecord.addActionListener(_ -> service.deleteRecord(gameRecord));
                            deleteRecord.setBackground(new Color(255, 211, 135, 255));
                        JMenuItem changeGameName = new JMenuItem("重命名");
                            changeGameName.setFont(new Font("仿宋",Font.BOLD,18));
                            changeGameName.addActionListener(_ ->
                                    new GameNameChangeDialog(this,gameRecord).openDialog());
                            changeGameName.setBackground(new Color(255, 211, 135, 255));
                        menu.setBackground(new Color(244, 159, 105, 255));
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
        remove(getComponent("historyWindow.label.chessLevelValue"));
        remove(getComponent("historyWindow.label.totalBattleValue"));
        remove(getComponent("historyWindow.label.selfPlayValue"));
        remove(getComponent("historyWindow.label.aiBattleValue"));
        remove(getComponent("historyWindow.label.websiteBattleValue"));
        addComponent(this, "historyWindow.label.chessLevelValue",
                new JLabel(String.valueOf(Data.data.accountInfo.user.level),
                        SwingConstants.CENTER), "cell 1 0, grow",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 30));
                    label.setForeground(Color.BLACK);
                });

        addComponent(this, "historyWindow.label.totalBattleValue",
                new JLabel(String.valueOf(Data.data.listOfGameRecord.size()),
                        SwingConstants.CENTER), "cell 1 1, grow",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 30));
                    label.setForeground(Color.BLACK);
                });

        addComponent(this, "historyWindow.label.selfPlayValue",
                new JLabel(String.valueOf(Data.getGameNum(GameMode.playWithMyself)),
                        SwingConstants.CENTER), "cell 1 2, grow",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 30));
                    label.setForeground(Color.BLACK);
                });

        addComponent(this, "historyWindow.label.aiBattleValue",
                new JLabel("0/" + Data.getGameNum(GameMode.playWithAI),
                        SwingConstants.CENTER), "cell 1 3, grow",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 30));
                    label.setForeground(Color.BLACK);
                });
        addComponent(this, "historyWindow.label.websiteBattleValue",
                new JLabel("0/" + Data.getGameNum(GameMode.playOnWebsite),
                        SwingConstants.CENTER), "cell 1 4, grow",
                label -> {
                    label.setFont(new Font("黑体", Font.BOLD, 30));
                    label.setForeground(Color.BLACK);
                });
    }
}
