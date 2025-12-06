package com.chess.UI.window;

import com.chess.Game.Data;
import com.chess.Game.GameRecord.GameMode;
import com.chess.Game.GameRecord.GameRecord;
import com.chess.Game.Model.Part;
import com.chess.Game.Model.Piece;
import com.chess.UI.component.button.BetterButton;
import com.chess.UI.component.otherComponents.universalContentPane;
import com.chess.UI.component.panel.DisplayPanel;
import com.chess.UI.service.GameService;

import javax.swing.*;
import java.awt.*;

public class GameWindow extends AbstractWindow<GameService> {
    private final GameMode gameMode;
    private final GameRecord gameRecord;
    AbstractWindow<?> parent;
    Part myPart;

    public GameWindow(GameMode gameMode, AbstractWindow<?> parent, GameRecord gameRecord, Part myPart) {
        super(gameMode.toString(), new Dimension(1300,837), false, GameService.class);
        this.gameMode = gameMode;
        this.gameRecord = gameRecord;
        this.parent = parent;
        this.myPart = myPart;
        setCloseAction(_ -> {
            this.hideWindow();
            parent.openWindow();
            service.initPieces(piece -> piece.pieceComponent.refreshPiece());
            if(gameMode != GameMode.seeHistory){
                if(gameRecord != null){
                    //说明是从中途开始下棋的，需要更新HistoryWindow中显示的棋局情况
                    parent.initWindowContent();
                }
                System.out.println(Data.data.listOfGameRecord.get(GameService.currentGameIndex));
            }else{
                //要保存当前播放到哪一步
                gameRecord.displayStep = GameService.currentStep;
                if(GameService.display) {
                    DisplayPanel.getDisplayPanel().clickDisplayButton();
                }
                GameService.emptyChessAndBoardColor();
            }
        });
        initWindowContent();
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
            setContentPane(new universalContentPane(Data.AccountInfo.Skin.Wooden_Background,
                    null,null,0,0,1300,837,0,1,
                    true,true));
            service.reinstatePieces(gameRecord, GameService.currentStep);
            addComponent(this,"gameWindow.panel.displayPanel", DisplayPanel.getDisplayPanel(),
                    new Point(1050, 0), new Dimension(240, 240), DisplayPanel::notifyStepChange);
        }else{
            setLayout(null);
            setContentPane(new universalContentPane(Data.AccountInfo.Skin.Wooden_Background,
                    null,null,0,0,1300,837,0,1,
                    true,false));
            if(gameRecord != null){ //gameRecord非空代表传入了历史游戏，此时需要恢复上次的棋局
                setTitle("继续游戏：" + gameRecord.gameName);
                //关键！PieceComponent就是靠下面这个索引来读取和存储gameRecord的
                GameService.gameRecord = gameRecord;
                GameService.currentGameIndex = gameRecord.gameID;
                GameService.currentStep = gameRecord.listOfMove.size();
                GameService.gameWindow = this;
                service.reinstatePieces(gameRecord);
            }else{ //如果传入了null，就代表要开始新游戏
                GameService.currentStep = 0;
                //初始化棋子位置
                service.initPieces(piece -> {
                    if(piece != Piece.Null_Piece){
                        addPiece(this,piece);
                        piece.pieceComponent.addMouseLocationMonitor(this);
                        piece.pieceComponent.setActive(piece.part == Part.Red);
                    }
                });
                //新建gameRecord并初始化
                service.createNewGame(gameMode,0);//该方法已初始化GameService.currentGameIndex和GameService.currentStep
                setTitle("新游戏：" + Data.data.listOfGameRecord.getLast().gameName);
            }
            if(gameMode == GameMode.playWithMyself || gameMode == GameMode.playWithAI){
                addComponent(this,"gameWindow.button.regret",
                        new BetterButton("悔棋", 20, 50, "/image/regret.png", 20),
                        new Point(1160, 740), new Dimension(100,40), betterButton -> {
                            betterButton.addActionListener(_ -> service.regret());
                        });
            }
            if(gameMode == GameMode.playOnWebsite){
                addComponent(this, "gameWindow.JLabel.PartTip", new JLabel("", SwingConstants.CENTER),
                    new Point(1060, 740), new Dimension(150, 60), label -> {
                            label.setFont(new Font("黑体", Font.BOLD, 25));
                            label.setForeground(Color.BLACK);
                            if(myPart == Part.Black) label.setText("<html>我方：<font color='black'>黑方</font></html>");
                            else label.setText("<html>我方：<font color='red'>红方</font></html>");
                        });
            }
            addComponent(this, "gameWindow.JLabel.tips", new JLabel("", SwingConstants.CENTER),
                    new Point(1060, 95), new Dimension(220,40), label -> {
                        label.setFont(new Font("黑体", Font.BOLD, 20));
                        label.setForeground(new Color(103, 42, 17));
                        service.initTipLabel(label);
                    });
        }

    }

}
