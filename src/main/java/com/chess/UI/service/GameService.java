package com.chess.UI.service;

import com.chess.Game.AI.ParallelAlphaBeta;
import com.chess.Game.Audio.ChessSound;
import com.chess.Game.Audio.SoundType;
import com.chess.Game.Data;
import com.chess.Game.GameRecord.*;
import com.chess.Game.Model.ChessBoard;
import com.chess.Game.Model.Part;
import com.chess.Game.Model.Piece;
import com.chess.Game.Model.Place;
import com.chess.UI.component.otherComponents.PieceComponent;
import com.chess.UI.component.panel.DisplayPanel;
import com.chess.UI.window.GameWindow;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class GameService extends AbstractService{
    public static boolean display = false;
    public static int currentStep = 0;
    public static int totalSteps;
    public static int currentGameIndex;
    public static Part myPart = null;
    public static GameRecord gameRecord;
    public static GameWindow gameWindow;
    public static JLabel tipLabel;
    public static JLabel aiThinkingLabel;
    public static int aiDepth = 3;
    public static boolean isVisitor;
    boolean aiThinking = false;
    public static boolean aiPlayForMe = false;

    //棋子初始化方法
    public void initPieces(Consumer<Piece> consumer){
        Piece.initPieces();
        for(Piece piece : Piece.pieceList){
            if(piece != Piece.Null_Piece) consumer.accept(piece);
        }
    }
    //新建棋局
    public void createNewGame(GameMode gameMode){
        Data.data.listOfGameRecord.add(new GameRecord(
                gameMode.toString() + Data.getGameNum(gameMode),
                Data.data.listOfGameRecord.size(),
                LocalDateTime.now(),
                new GameTimeOfTwoSides(),
                gameMode, aiDepth));
        currentGameIndex = Data.data.listOfGameRecord.size() - 1;
        currentStep = 0;
        gameRecord = Data.data.listOfGameRecord.getLast();
        gameRecord.listOfState.add(State.Red_To_Continue);
        gameRecord.listOfPart.add(Part.Red);
        gameRecord.listOfPieces.add(Piece.copyCurrentPieces());
        if(gameMode == GameMode.playWithAI && myPart == Part.Black){
            new Thread(() -> {
                    SwingUtilities.invokeLater(this::startAIThinkingUI);
                    Move aiMove = ParallelAlphaBeta.search(Piece.copyCurrentPieces(), Part.getOpposite(GameService.gameRecord.myPart),
                            GameService.aiDepth, GameService.gameRecord);
                    stopAIThinkingUI();
                    updatePieceAndRecord(aiMove, () -> highlightMove(aiMove));
                }
            ).start();
        }
        if(gameMode == GameMode.playOnWebsite) {
            gameRecord.webOpponentName = WebsiteService.getService().getOpponentName();
            gameRecord.webOpponentLevel = WebsiteService.getService().getOpponentLevel();
        }
        System.out.println("myPart: " + myPart);
        gameRecord.myPart = myPart;
    }
    //根据一个Move对象来更新所有棋子和状态(用于联网和AI)
    public static void updatePieceAndRecord(Move move){
        currentStep++;
        movePieceAndUpdatePlace(move, displayForward, 2, () -> {
            gameRecord.listOfMove.add(move);
            gameRecord.listOfPieces.add(Piece.copyCurrentPieces());
            gameRecord.listOfState.add(State.checkState(Piece.copyCurrentPieces(), gameRecord.listOfPart.getLast(), gameRecord));
            gameRecord.listOfPart.add(Part.getOpposite(gameRecord.listOfPart.getLast()));
            for(Piece piece : Piece.pieceList){
                if(piece != Piece.Null_Piece) piece.pieceComponent.setActive(piece.part == gameRecord.myPart && piece.isAlive());
            }

        });

        WebsiteService.getService().setGameComeEnd(State.isOver(gameRecord.listOfState.getLast()));
    }
    public static void updatePieceAndRecord(Move move, Runnable runnable){
        currentStep++;
        movePieceAndUpdatePlace(move, displayForward, 2, () -> {
            gameRecord.listOfMove.add(move);
            gameRecord.listOfPieces.add(Piece.copyCurrentPieces());
            gameRecord.listOfState.add(State.checkState(Piece.copyCurrentPieces(), gameRecord.listOfPart.getLast(), gameRecord));
            gameRecord.listOfPart.add(Part.getOpposite(gameRecord.listOfPart.getLast()));
            for(Piece piece : Piece.pieceList){
                if(piece != Piece.Null_Piece) piece.pieceComponent.setActive(piece.part == gameRecord.myPart && piece.isAlive());
            }
            runnable.run();
        });
        WebsiteService.getService().setGameComeEnd(State.isOver(gameRecord.listOfState.getLast()));
    }
    //恢复棋子原有布局并设置活性(用于恢复未结束棋局)，同时维护并更新piece.currentPlace和Piece.currentPieces
    public void reinstatePieces(GameRecord gameRecord){
        //活棋恢复上次棋盘位置
        //piece.currentPlace也要更新
        Piece[][] latestPieces = gameRecord.listOfPieces.getLast();
        for (int i = 0; i < ChessBoard.RANGE_X; i++) {
            for (int j = 0; j < ChessBoard.RANGE_Y; j++) {
                Piece piece = latestPieces[i][j];
                if(piece != Piece.Null_Piece){
                    addLivingPieceAndSetBounds(i, j, piece);
                    piece.pieceComponent.addMouseLocationMonitor(gameWindow);
                    if(gameRecord.gameMode == GameMode.playWithAI && gameRecord.listOfPart.getLast() != gameRecord.myPart){
                        piece.pieceComponent.setActive(false);
                    }else {
                        piece.pieceComponent.setActive(piece.part == gameRecord.listOfPart.getLast());
                    }
                }
            }
        }
        //死棋恢复上次墓碑位置
        if(gameRecord.listOfMove.isEmpty()) addDeadPieceAndSetBounds(gameRecord, 0);
        else addDeadPieceAndSetBounds(gameRecord, gameRecord.listOfMove.size());
        Piece.updateCurrentPieces();
    }
    //跳转到棋局的指定回合，但是不要恢复棋子的活性(用于回放)，同时维护并更新piece.currentPlace和Piece.currentPieces
    public void reinstatePieces(GameRecord gameRecord, int targetStep){
        Piece[][] targetPieces = gameRecord.listOfPieces.get(targetStep);
        for (int i = 0; i < ChessBoard.RANGE_X; i++) {
            for (int j = 0; j < ChessBoard.RANGE_Y; j++) {
                Piece piece = targetPieces[i][j];
                if(piece != Piece.Null_Piece){
                    addLivingPieceAndSetBounds(i, j, piece);
                    piece.pieceComponent.setActive(piece.part == gameRecord.listOfPart.get(targetStep));
                }
            }
        }
        addDeadPieceAndSetBounds(gameRecord, targetStep);
        Piece.updateCurrentPieces();
        gameContentPaneListener.update();
    }
    //把存活的棋子放到父窗口指定位置，同时更新piece.currentPlace
    private void addLivingPieceAndSetBounds(int i, int j, Piece piece) {
        Point point = ChessBoard.convertPlaceToPoint(Place.of(i, j));
        piece.pieceComponent.setLocation(point.x - ChessBoard.PIECE_RADIUS, point.y - ChessBoard.PIECE_RADIUS);
        if (piece.pieceComponent.getParent() != gameWindow) {
            piece.pieceComponent.setSize(new Dimension(ChessBoard.PIECE_DIAMETER,ChessBoard.PIECE_DIAMETER));
            gameWindow.add(piece.pieceComponent);
        }
        piece.currentPlace = Place.of(i, j);
    }
    //把被吃的棋子按顺序放进墓碑，同时更新piece.currentPlace
    private void addDeadPieceAndSetBounds(GameRecord gameRecord, int targetStep) {
        PieceComponent.deathRedIndex = 0;
        PieceComponent.deathBlackIndex = 0;
        if(! gameRecord.listOfMove.isEmpty()) {
            if (targetStep > 0) {
                List<Piece> listOfEatenPieces = new ArrayList<>(Move.getEatenPieces(gameRecord.listOfMove.subList(0, targetStep)));
                listOfEatenPieces.forEach(piece -> {
                    if (piece.pieceComponent.getParent() != gameWindow) {
                        piece.pieceComponent.setSize(new Dimension(ChessBoard.PIECE_DIAMETER, ChessBoard.PIECE_DIAMETER));
                        gameWindow.add(piece.pieceComponent);
                    }
                    piece.pieceComponent.goDie(false);//goDie方法就已经有更新currentPlace了
                });
            }
        }
    }
    //开启棋子移动的动画并更新棋子位置信息
    private static void movePieceAndUpdatePlace(Move move, int moveOrientation, int stepLength, Runnable onFinish){
        Piece piece = Move.getMovingPiece(move);
        if(moveOrientation == displayForward){
            Place target = move.to;
            piece.currentPlace = target;
            piece.pieceComponent.movePieceWithAnimation(piece.pieceComponent.getLocation(),
                    PieceComponent.getDisplayPiecePoint(ChessBoard.convertPlaceToPoint(target)),
                    stepLength, () -> {
                        if((GameService.gameRecord.listOfState.getLast() == State.Draw && ! Data.data.accountInfo.canMoveWhenDraw)
                            || (State.isOver(GameService.gameRecord.listOfState.getLast()) && GameService.gameRecord.listOfState.getLast() != State.Draw)) {
                            piece.pieceComponent.inActivateAllPieces();
                        } else if(piece.isAlive()){
                            piece.pieceComponent.changePiecesActivityByPart(Part.getOpposite(GameService.gameRecord.listOfPart.get(GameService.currentStep)));
                        }
                    },
                    () -> {
                        if(move.isEat){
                            move.eatenPiece.pieceComponent.goDie(true);
                            Piece.updateCurrentPieces();
                        }
                    });
        }else if(moveOrientation == displayBackward){
            Place target = move.from;
            piece.currentPlace = target;
            piece.pieceComponent.movePieceWithAnimation(
                piece.pieceComponent.getLocation(),
                PieceComponent.getDisplayPiecePoint(ChessBoard.convertPlaceToPoint(target)),
                stepLength, null, () -> {
                    if(move.isEat){
                        PieceComponent eatenPieceComponent = move.eatenPiece.pieceComponent;
                        move.eatenPiece.currentPlace = move.to;
                        Piece.updateCurrentPieces();
                        eatenPieceComponent.movePieceWithAnimation(
                                eatenPieceComponent.getLocation(),
                                PieceComponent.getDisplayPiecePoint(ChessBoard.convertPlaceToPoint(move.to)),
                                4, null, null);
                        if (move.eatenPiece.part == Part.Red) {
                            PieceComponent.deathRedIndex--;
                        } else {
                            PieceComponent.deathBlackIndex--;
                        }
                    }
                });
        }
        Piece.updateCurrentPieces();
        gameContentPaneListener.update();
        if (onFinish != null) onFinish.run();
    }
    //所有棋子之间的通信
    public static List<PieceInnerListener> listeners = new ArrayList<>();
    public interface PieceInnerListener{
        void toInActivateAll();
        void toInActivateExceptMe(Piece source);
        void toActivate(Piece source);
        void changeActivityByPart(Part part);
        void emptyColor();
        void emptyGreen();
    }
    //棋子与ContentPane的通信[单向：棋子 → ContentPane]
    public static PieceOuterListener gameContentPaneListener;
    public interface PieceOuterListener{
        void showValidPlace(Piece source);
        void showNearestValidPlace(Piece source, Point point);
        void showTargetPlace(Place place);
        void stopShowing();
        void update();
    }
    //切换自动播放/暂停自动播放
    public void autoDisplayOrPause(){
        emptyChessAndBoardColor();
        display = !display;
        if (display) display(true, displayForward);
        else {
            isAutoDisplay = false;
            synchronized(GameService.class){
                GameService.class.notifyAll();
            }
        }
    }
    //上一步（有动画）
    public void previous(){
        emptyChessAndBoardColor();
        if(currentStep > 0) {
            display(false, displayBackward);
            currentStep--;
        }
    }
    //下一步（有动画）
    public void next(){
        emptyChessAndBoardColor();
        if(currentStep < totalSteps){
            display(false, displayForward);
            currentStep++;
        }
    }
    //第一步（直接跳转）
    public void first(){
        emptyChessAndBoardColor();
        currentStep = 0;
        reinstatePieces(gameRecord, 0);
    }
    //最后一步（直接跳转）
    public void last(){
        emptyChessAndBoardColor();
        currentStep = totalSteps;
        reinstatePieces(gameRecord, totalSteps);
    }
    //跳转到指定回合
    public void turnToTargetStep(int targetStep){
        emptyChessAndBoardColor();
        if(isAutoDisplay){
            autoDisplayOrPause();
            if(targetStep >= 0 && targetStep <= totalSteps){
                currentStep = targetStep;
                reinstatePieces(gameRecord, targetStep);
            }
            autoDisplayOrPause();
        }else{
            if(targetStep >= 0 && targetStep <= totalSteps){
                currentStep = targetStep;
                reinstatePieces(gameRecord, targetStep);
            }
        }
    }
    //清空棋子和棋盘的颜色提示
    public static void emptyChessAndBoardColor(){
        gameContentPaneListener.stopShowing();
        PieceComponent.notifyEmptyColor();
    }
    //(自动)播放
    private static final int displayForward = 1;
    private static final int displayBackward = -1;
    private boolean isAutoDisplay;
    private void display(boolean auto, int displayOrientation){
        if(auto){
            isAutoDisplay = true;
            new Thread(() -> {
                while (isAutoDisplay){
                    emptyChessAndBoardColor();
                    if(displayOrientation == displayForward && currentStep < totalSteps){
                        Move move = gameRecord.listOfMove.get(currentStep);
                        currentStep ++;
                        ((DisplayPanel)gameWindow.getComponent(
                                "gameWindow.panel.displayPanel")).notifyStepChange();
                        movePieceAndUpdatePlace(move, displayForward, 2, () -> {
                            try { Thread.sleep(300); } catch (InterruptedException _) {}
                        });
                    }else if(displayOrientation == displayBackward && currentStep > 0){
                        Move prevoiusMove = gameRecord.listOfMove.get(currentStep - 1);
                        currentStep --;
                        ((DisplayPanel)gameWindow.getComponent(
                                "gameWindow.panel.displayPanel")).notifyStepChange();
                        movePieceAndUpdatePlace(prevoiusMove, displayBackward, 2, () -> {
                            try { Thread.sleep(300); } catch (InterruptedException _) {}
                        });
                    }else{
                        isAutoDisplay = false;
                        display = false;
                        ((DisplayPanel)gameWindow.getComponent(
                                "gameWindow.panel.displayPanel")).notifyStepChange();
                    }
                    synchronized (GameService.class) {
                        try {GameService.class.wait(1200);} catch (InterruptedException _) {}
                    }
                }
            }).start();
        }else{
            if(displayOrientation == displayForward){
                Move move = gameRecord.listOfMove.get(currentStep);
                movePieceAndUpdatePlace(move, displayForward, 2, null);
            }else if(displayOrientation == displayBackward){
                Move previousMove = gameRecord.listOfMove.get(currentStep - 1);
                movePieceAndUpdatePlace(previousMove, displayBackward, 2, null);
            }
        }
    }
    //悔棋
    public void regret(){
        if(gameRecord.gameMode == GameMode.playWithAI && currentStep == 1 && myPart == Part.Black) return;
        if(currentStep >= 1){
            tipLabel.setText("");
            emptyChessAndBoardColor();

            Move previousMove = gameRecord.listOfMove.get(currentStep - 1);
            Piece piece = Move.getMovingPiece(previousMove);
            Place target = previousMove.from;
            piece.currentPlace = target;

            ChessSound.playSound(SoundType.REGRET, false);
            piece.pieceComponent.movePieceWithAnimationForRegret(
                    piece.pieceComponent.getLocation(),
                    PieceComponent.getDisplayPiecePoint(ChessBoard.convertPlaceToPoint(target)),
                    2, () -> {
                        if(previousMove.isEat){
                            PieceComponent eatenPieceComponent = previousMove.eatenPiece.pieceComponent;
                            previousMove.eatenPiece.currentPlace = previousMove.to;
                            Piece.updateCurrentPieces();
                            eatenPieceComponent.movePieceWithAnimationForRegret(
                                    eatenPieceComponent.getLocation(),
                                    PieceComponent.getDisplayPiecePoint(ChessBoard.convertPlaceToPoint(previousMove.to)),
                                    4, null);
                            if (previousMove.eatenPiece.part == Part.Red) {
                                PieceComponent.deathRedIndex--;
                            } else {
                                PieceComponent.deathBlackIndex--;
                            }
                        }
                    });

            currentStep--;

            gameRecord.listOfMove.removeLast();
            gameRecord.listOfPart.removeLast();
            gameRecord.listOfState.removeLast();
            gameRecord.listOfPieces.removeLast();
            Piece.currentPieces = Piece.copyPieces(gameRecord.listOfPieces.getLast());
        }
    }
    //走子错误提示
    public void initTipLabel(JLabel label){
        tipLabel = label;
    }
    //AI走子提示
    public void AISuggestion(){
        for(Piece piece : Piece.pieceList){
            if(piece != Piece.Null_Piece) piece.pieceComponent.setActive(false);
        }
        new Thread(() -> {
            startAIThinkingUI();
            highlightAISuggestion(ParallelAlphaBeta.search(Piece.copyCurrentPieces(), gameRecord.listOfPart.getLast(),
                    8, gameRecord));
            stopAIThinkingUI();
            for(PieceInnerListener listener : GameService.listeners){
                listener.changeActivityByPart(Part.getOpposite(gameRecord.listOfPart.getLast()));
            }
        }).start();
    }

    private void startAIThinkingUI() {
        new Thread(() -> {
            aiThinking = true;
            while (true){
                if(!aiThinking) break;
                aiThinkingLabel.setText("AI思考中");
                synchronized (this) {try{this.wait(300);}catch(InterruptedException _){}}
                if(!aiThinking) break;
                aiThinkingLabel.setText("AI思考中.");
                synchronized (this) {try{this.wait(300);}catch(InterruptedException _){}}
                if(!aiThinking) break;
                aiThinkingLabel.setText("AI思考中..");
                synchronized (this) {try{this.wait(300);}catch(InterruptedException _){}}
                if(!aiThinking) break;
                aiThinkingLabel.setText("AI思考中...");
                synchronized (this) {try{this.wait(400);}catch(InterruptedException _){}}
            }
            aiThinkingLabel.setText("");
        }).start();
    }

    private void stopAIThinkingUI() {
        aiThinking = false;
        synchronized (this) {this.notifyAll();}
    }

    //根据Move高亮MovingPiece和终点
    private void highlightAISuggestion(Move move){
        Move.getMovingPiece(move).pieceComponent.changeColor(false, true);
        if(move.isEat){
            move.eatenPiece.pieceComponent.changeColor(false, true);
        }else{
            gameContentPaneListener.showTargetPlace(move.to);
        }
    }
    //高亮走子起点和走的子（以及被吃的子）
    public static void highlightMove(Move move){
        if(move.isEat){
            move.eatenPiece.pieceComponent.changeColor(false, true);
        }
        Move.getMovingPiece(move).pieceComponent.changeColor(false, true);
        gameContentPaneListener.showTargetPlace(move.from);
    }
}
