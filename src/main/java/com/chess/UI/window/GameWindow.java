package com.chess.UI.window;

import com.chess.Game.Audio.ChessSound;
import com.chess.Game.Audio.SoundType;
import com.chess.Game.Data;
import com.chess.Game.GameRecord.GameMode;
import com.chess.Game.GameRecord.GameRecord;
import com.chess.Game.GameRecord.State;
import com.chess.Game.Model.Part;
import com.chess.Game.Model.Piece;
import com.chess.UI.component.button.BetterButton;
import com.chess.UI.component.button.CheckButton;
import com.chess.UI.component.otherComponents.BetterSlider;
import com.chess.UI.component.otherComponents.PieceComponent;
import com.chess.UI.component.panel.universalContentPane;
import com.chess.UI.component.panel.DisplayPanel;
import com.chess.UI.dialog.AbstractDialog;
import com.chess.UI.dialog.DialogForSetting.SettingDialog;
import com.chess.UI.service.AccountService;
import com.chess.UI.service.GameService;
import com.chess.UI.service.WebsiteService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class GameWindow extends AbstractWindow<GameService> {
    private final GameMode gameMode;
    private final GameRecord gameRecord;
    AbstractWindow<?> parentWindow = null;
    AbstractDialog<?> parentDialog = null;
    Part myPart;
    JLabel partTip;

    public GameWindow(GameMode gameMode, Object parent, GameRecord gameRecord, Part myPart) {
        super(gameMode.toString(), new Dimension(1300,837), false, GameService.class);
        this.gameMode = gameMode;
        this.gameRecord = gameRecord;
        if(parent instanceof AbstractWindow<?>) this.parentWindow = (AbstractWindow<?>) parent;
        if(parent instanceof AbstractDialog<?>) this.parentDialog = (AbstractDialog<?>) parent;
        this.myPart = myPart;
        if (gameMode == GameMode.playOnWebsite) ChessSound.stopSound(SoundType.LAN);
        else ChessSound.stopSound(SoundType.CENTRAL_HALL);
        setCloseAction(_ -> {
            GameService.gameContentPaneListener.stopShowing();
            if(gameMode == GameMode.playOnWebsite) {
                //联机游戏
                if (!State.isOver(GameService.gameRecord.listOfState.getLast()) && WebsiteService.getService().isEnemyInGame()) {
                    UIManager.put("OptionPane.messageFont", new Font("微软雅黑", Font.PLAIN, 18));
                    UIManager.put("OptionPane.buttonFont", new Font("黑体", Font.BOLD, 16));
                    int option = JOptionPane.showOptionDialog(this,
                            "<html>当前联机对战还未结束，退出意味着投降<br><font color='red'>一个人可以被摧毁，但不可被打败，真的要投降吗？</font></html>", "警告",
                            JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE, AccountService.icon,
                            new String[]{"我投降", "继续战斗"}, "我投降");
                    if (option == JOptionPane.YES_OPTION) {
                        if (myPart == Part.Red) GameService.gameRecord.listOfState.add(State.Red_Surrender);
                        else GameService.gameRecord.listOfState.add(State.Black_Surrender);
                        WebsiteService.getService().setGameComeEnd(true);
                        WebsiteService.getService().sendChatToOtherSide("surrender");
                        ExitWebsiteGame();
                    }
                }else ExitWebsiteGame();
            }else{
                //自娱自乐 和 AI陪练
                this.hideWindow();
                ChessSound.stopSound(SoundType.GAME_START);
                ChessSound.stopStateSound();
                service.initPieces(piece -> piece.pieceComponent.refreshPiece());
                if(gameMode == GameMode.seeHistory){
                    //查看历史记录：要保存当前播放到哪一步
                    gameRecord.displayStep = GameService.currentStep;
                    if(GameService.display) DisplayPanel.getDisplayPanel().clickDisplayButton();
                    GameService.emptyChessAndBoardColor();
                } else{
                    //从中途开始下棋，需要更新HistoryWindow中显示的棋局情况
                    if(gameRecord != null) parentWindow.initWindowContent();
                    if(!Data.data.accountInfo.saveUnstartedGame && gameRecord == null
                            && Data.data.listOfGameRecord.getLast().listOfMove.isEmpty()) Data.data.listOfGameRecord.removeLast();
                    else {
                        System.out.println(Data.data.listOfGameRecord.get(GameService.currentGameIndex));
                    }
                }
                if(gameMode == GameMode.playWithAI){
                    ChessSound.stopSound(SoundType.GAME_START);
                    //Data.data.accountInfo.winAI += State.isWin(myPart, GameService.gameRecord.listOfState.getLast()) ? 1: 0;
                    GameService.aiPlayForMe = false;
                    if(gameRecord != null){
                        HistoryWindow.getHistoryWindow().openWindow();
                    }else{
                        ((AbstractWindow<?>)parentDialog.getParent()).openWindow();
                        if (parentDialog.getParent() == EntryWindow.getEntryWindow() || parentDialog.getParent() == EntryWindowForVisitor.getEntryWindowForVisitor()) {
                            ChessSound.playSound(SoundType.CENTRAL_HALL, true);
                        }
                        parentDialog.openDialog();
                    }
                }else {
                    ChessSound.stopSound(SoundType.GAME_START);
                    parentWindow.openWindow();
                    if (parentWindow == EntryWindow.getEntryWindow() || parentWindow == EntryWindowForVisitor.getEntryWindowForVisitor()) {
                        ChessSound.playSound(SoundType.CENTRAL_HALL, true);
                    }
                }
            }
            Data.updateGameResult();
            Data.updateChessLevel();
        });
        initWindowContent();
    }

    private void ExitWebsiteGame(){
        WebsiteService.getService().existGame();
        this.hideWindow();
        ChessSound.playSound(SoundType.CENTRAL_HALL, true);
        ChessSound.stopSound(SoundType.GAME_START);
        ChessSound.stopStateSound();
        service.initPieces(piece -> piece.pieceComponent.refreshPiece());
        if(WebsiteService.getService().isGameComeEnd()) {
            //Data.data.accountInfo.winOnline += State.isWin(myPart, GameService.gameRecord.listOfState.getLast()) ? 1: 0;
            System.out.println(Data.data.listOfGameRecord.get(GameService.currentGameIndex));
        }
        else Data.data.listOfGameRecord.removeLast();
        EntryWindow.getEntryWindow().openWindow();
        parentDialog.openDialog();
    }

    @Override
    protected void initWindowContent() {
        getContentPane().removeAll();
        if(gameMode == GameMode.seeHistory){
            //如果是查看历史记录，肯定要传入非空的gameRecord，直接读取并还原棋局即可
            setTitle("查看历史：" + gameRecord.gameName);
            GameService.totalSteps = gameRecord.listOfMove.size();
            if(gameRecord.displayStep == -1) GameService.currentStep = GameService.totalSteps;
            else GameService.currentStep = gameRecord.displayStep;
            GameService.gameRecord = gameRecord;
            GameService.gameWindow = this;
            GameService.currentGameIndex = gameRecord.gameID;
            setLayout(null);
            //背景自适应窗口大小
            setContentPane(new universalContentPane(
                    Data.AccountInfo.Skin.Wooden_Background,
                    null,null,0,0,
                    getWidth(), getHeight(), // 关键修改
                    0,1, true,true, universalContentPane.BgPhoto.HongRi));
            service.reinstatePieces(gameRecord, GameService.currentStep);
            addComponent(this,"gameWindow.panel.displayPanel", DisplayPanel.getDisplayPanel(),
                    scalePoint(new Point(1050, 0)), scaleSize(new Dimension(240, 240)), // 可选：用缩放
                    DisplayPanel::notifyStepChange);
        }else{
            setLayout(null);
            //背景自适应窗口大小
            setContentPane(new universalContentPane(
                    Data.AccountInfo.Skin.Wooden_Background,
                    null,null,0,0,
                    getWidth(), getHeight(), // 关键修改
                    0,1, true,false, universalContentPane.BgPhoto.HongRi));
            if(gameRecord != null){
                //gameRecord非空代表继续游戏，此时需要恢复上次的棋局
                ChessSound.stopHistorySound();
                ChessSound.playSound(SoundType.GAME_START, true);
                setTitle("继续游戏：" + gameRecord.gameName);
                //关键！PieceComponent就是靠下面这个索引来读取和存储gameRecord的
                GameService.gameRecord = gameRecord;
                GameService.currentGameIndex = gameRecord.gameID;
                GameService.currentStep = gameRecord.listOfMove.size();
                GameService.gameWindow = this;
                myPart = gameRecord.myPart;
                GameService.aiDepth = gameRecord.aiDepth;
                GameService.aiPlayForMe = false;
                if(gameRecord.gameMode == GameMode.playWithAI) GameService.myPart = gameRecord.myPart;
                service.reinstatePieces(gameRecord);
            }else{
                //开始新游戏
                ChessSound.playSound(SoundType.GAME_START, true);
                GameService.currentStep = 0;
                GameService.myPart = myPart;
                //初始化棋子位置
                service.initPieces(piece -> {
                    if(piece != Piece.Null_Piece){
                        addPiece(this, piece);
                        piece.pieceComponent.addMouseLocationMonitor(this);
                        if(gameMode == GameMode.playWithMyself) piece.pieceComponent.setActive(piece.part == Part.Red);
                        else if (gameMode == GameMode.playWithAI) piece.pieceComponent.setActive(myPart == Part.Red && piece.part == Part.Red);
                        else if(WebsiteService.getService().isEnemyInGame()){
                            piece.pieceComponent.setActive(myPart == Part.Red && piece.part == Part.Red);
                        }else piece.pieceComponent.setActive(false);
                    }
                });
                //新建gameRecord并初始化
                service.createNewGame(gameMode);//该方法已初始化GameService.currentGameIndex和GameService.currentStep
                setTitle("新游戏：" + Data.data.listOfGameRecord.getLast().gameName);
            }
            if(gameMode == GameMode.playWithMyself || gameMode == GameMode.playWithAI){
                addComponent(this,"gameWindow.button.regret",
                        new BetterButton("悔棋", 20, 50, "/image/regret.png", 20),
                        new Point(1100, 740), new Dimension(100,40), betterButton ->
                                betterButton.addActionListener(_ -> {
                                    if(gameMode == GameMode.playWithAI){
                                        if (GameService.currentStep == 1 && GameService.myPart == Part.Black) {
                                            ((JLabel) getComponent("gameWindow.JLabel.AIPlayTip")).setText("<html>无法悔掉<br>AI第一步棋</html>");
                                        } else if (GameService.aiEndPlay && PieceComponent.previousMoveHasEnd) {
                                            ((JLabel) getComponent("gameWindow.JLabel.AIPlayTip")).setText("");
                                            service.regret();
                                        } else
                                            ((JLabel) getComponent("gameWindow.JLabel.AIPlayTip")).setText("<html>AI还在落子<br>暂不能悔棋</html>");
                                    }else service.regret();
                                }));
            }
            if(gameMode == GameMode.playOnWebsite){
                addComponent(this, "gameWindow.JLabel.PartTip", new JLabel("", SwingConstants.LEADING),
                    new Point(1060, 130), new Dimension(250, 100), label -> {
                            label.setFont(new Font("黑体", Font.BOLD, 28));
                            label.setForeground(Color.BLACK);
                            if(myPart == Part.Black) label.setText("<html>我方：<font color='black'>黑方</font>");
                            else label.setText("<html>我方：<font color='red'>红方</font></html>");
                        });
                addComponent(this, "gameWindow.JLabel.HeartBeatTip", new JLabel("", SwingConstants.LEADING),
                        new Point(1060, 740), new Dimension(200, 60), label -> {
                            label.setFont(new Font("黑体", Font.BOLD, 18));
                            label.setForeground(Color.BLACK);
                            WebsiteService.getService().initGammeWindowHeartBeatTip(label);
                        });
            }
            if(gameMode == GameMode.playWithAI){
                addComponent(this, "gameWindow.JLabel.PartTip", new JLabel("", SwingConstants.LEADING),
                        new Point(1060, 130), new Dimension(250, 100), label -> {
                            label.setFont(new Font("黑体", Font.BOLD, 28));
                            label.setForeground(Color.BLACK);
                            if(myPart == Part.Black) label.setText("<html>我方：<font color='black'>黑方</font>");
                            else label.setText("<html>我方：<font color='red'>红方</font>");
                            partTip = label;
                        });
                addComponent(this, "gameWindow.JLabel.AIDepth", new JLabel("AI深度", SwingConstants.CENTER),
                        new Point(1110, 490), new Dimension(250, 100), label -> {
                            label.setFont(new Font("黑体", Font.BOLD, 25));
                            label.setForeground(Color.BLACK);
                        });
                addComponent(this, "gameWindow.BetterSlider.AIDepth",
                        new BetterSlider(1, 8, GameService.aiDepth),
                        new Point(1210, 570), new Dimension(50, 150), betterSlider ->
                                betterSlider.addMouseListener(new MouseAdapter() {
                            @Override
                            public void mouseReleased(MouseEvent e) {
                                GameService.aiDepth = betterSlider.getValue();
                            }
                        }));
                addComponent(this, "gameWindow.JLabel.AIThinking",
                        new JLabel("", SwingConstants.LEFT), new Point(1130, 440), new Dimension(250, 100),
                        label -> {
                            GameService.aiThinkingLabel = label;
                            label.setFont(new Font("黑体", Font.BOLD, 24));
                            label.setForeground(new Color(127, 117, 251));
                        });
                addComponent(this, "gameWindow.JLabel.AIPlayForMe",
                        new JLabel("AI替我下", SwingConstants.CENTER),
                        new Point(1075, 620), new Dimension(150, 50), label -> {
                            label.setFont(new Font("黑体", Font.BOLD, 22));
                            label.setForeground(Color.BLACK);
                        });
                addComponent(this, "gameWindow.JLabel.AIPlayTip",
                        new JLabel("", SwingConstants.CENTER), new Point(1060, 380), new Dimension(200, 100), label -> {
                            label.setFont(new Font("黑体", Font.BOLD, 22));
                            label.setForeground(Color.RED);
                        });
                addComponent(this, "gameWindow.CheckButton.AIPlayForMe",
                        new CheckButton(), new Point(1110, 670), new Dimension(80, 45),
                        checkButton -> checkButton.addMouseListener(new MouseAdapter() {
                            @Override
                            public void mouseClicked(MouseEvent e) {
                                if((GameService.gameRecord.listOfPart.getLast() == GameService.myPart && GameService.aiEndPlay && PieceComponent.previousMoveHasEnd)
                                        || checkButton.isSelected()){
                                    ((JLabel)getComponent("gameWindow.JLabel.AIPlayTip")).setText("");
                                    checkButton.actionPerformer();
                                    GameService.aiPlayForMe = checkButton.isSelected();
                                    if (GameService.aiPlayForMe)
                                        Piece.Null_Piece.pieceComponent.handleAIMove(GameService.myPart, false);
                                }else{
                                    ((JLabel)getComponent("gameWindow.JLabel.AIPlayTip")).setText("当前轮到AI落子");
                                }
                            }
                        }));
            }
            if(gameMode == GameMode.playWithMyself){
                addComponent(this, "gameWindow.BetterButton.AITips",
                        new BetterButton("AI提示", 20, 50, "/image/robot.png", 20),
                        new Point(1100, 680), new Dimension(130, 40), betterButton ->
                                betterButton.addActionListener(_ -> service.AISuggestion()));
                addComponent(this, "gameWindow.JLabel.AIThinking",
                        new JLabel("", SwingConstants.LEFT), new Point(1130, 600), new Dimension(250, 100),
                        label -> {
                            GameService.aiThinkingLabel = label;
                            label.setFont(new Font("黑体", Font.BOLD, 24));
                            label.setForeground(Color.BLACK);
                        });
            }
            addComponent(this, "gameWindow.JLabel.tips", new JLabel("", SwingConstants.CENTER),
                    new Point(1060, 100), new Dimension(220,40), label -> {
                        label.setFont(new Font("黑体", Font.BOLD, 20));
                        label.setForeground(new Color(103, 42, 17));
                        service.initTipLabel(label);
                    });
            addComponent(this, "gameWindow.BetterButton.setting",
                    new BetterButton(null, "/image/setting.png"), new Point(1210, 735),
                    new Dimension(45, 50), betterButton ->
                            betterButton.addActionListener(_ -> new SettingDialog(this).openDialog()));
        }

    }

}
