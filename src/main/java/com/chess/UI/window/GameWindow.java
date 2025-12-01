package com.chess.UI.window;

import com.chess.Game.Data;
import com.chess.Game.GameRecord.GameMode;
import com.chess.Game.GameRecord.GameRecord;
import com.chess.Game.Model.Part;
import com.chess.Game.Model.Piece;
import com.chess.UI.component.otherComponents.universalContentPane;
import com.chess.UI.component.panel.DisplayPanel;
import com.chess.UI.service.GameService;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

public class GameWindow extends AbstractWindow<GameService> {
    private final GameMode gameMode;
    private final GameRecord gameRecord;
    AbstractWindow<?> parent;

    public GameWindow(GameMode gameMode, AbstractWindow<?> parent, GameRecord gameRecord) {
        super(gameMode.toString(), new Dimension(1300,837), false, GameService.class);
        this.gameMode = gameMode;
        this.gameRecord = gameRecord;
        this.parent = parent;
        setCloseAction(_ -> {
            this.hideWindow();
            if(gameMode == GameMode.seeHistory){
                HistoryWindow.getHistoryWindow().openWindow();
            }else {
                if(gameRecord != null){
                    //说明是从中途开始下棋的，需要更新HistoryWindow中显示的棋局情况
                    HistoryWindow.getHistoryWindow().initWindowContent();
                }
                parent.openWindow();
                service.initPieces(piece ->
                    piece.pieceComponent.refreshPiece()
                );
                System.out.println(Data.data.listOfGameRecord.get(GameService.currentGameIndex));
            }
        });
        initWindowContent();
    }

    @Override
    protected void initWindowContent() {
        getContentPane().removeAll();
        setContentPane(new universalContentPane(Data.AccountInfo.Skin.Wooden_Background,
                null,null,0,0,1300,837,0,1,
                true,gameMode == GameMode.seeHistory));
        if(gameMode == GameMode.seeHistory){
            //如果是查看历史记录，肯定要传入非空的gameRecord，直接读取并还原棋局即可
            setLayout(new MigLayout("insets 0","1050[250]","[250]"));
            addComponent(this,"gameWindow.panel.displayPanel", new DisplayPanel(),"cell 0 0,grow");
            setTitle("查看历史：" + gameRecord.gameName);
            GameService.totalSteps = gameRecord.listOfMove.size();

        }else{
            setLayout(null);
            if(gameRecord != null){ //gameRecord非空代表传入了历史游戏，此时需要恢复上次的棋局
                setTitle("继续游戏：" + gameRecord.gameName);
                //关键！PieceComponent就是靠下面这个索引来读取和存储gameRecord的
                GameService.currentGameIndex = gameRecord.gameID;
                service.reinstatePieces(gameRecord);
            }else{ //如果传入了null，就代表要开始新游戏
                //初始化棋子位置
                service.initPieces(piece -> {
                    if(piece != Piece.Null_Piece){
                        addPiece(this,piece);
                        piece.pieceComponent.addMouseLocationMonitor(this);
                        piece.pieceComponent.setActive(piece.part == Part.Red);
                    }
                });
                //新建gameRecord并初始化
                service.createNewGame(gameMode,0);
                setTitle("新游戏：" + Data.data.listOfGameRecord.getLast().gameName);
            }


        }


    }

}
