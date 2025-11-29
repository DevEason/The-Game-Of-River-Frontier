package com.chess.UI.service;

import com.chess.Game.Data;
import com.chess.Game.GameRecord.*;
import com.chess.Game.Model.Part;
import com.chess.Game.Model.Piece;

import java.awt.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class GameService extends AbstractService{
    public boolean isOver = true;
    public boolean isStop = true;
    public boolean display = false;
    public static int currentStep = 1;
    public static int currentGameIndex;

    //棋子初始化方法
    public void initPieces(Consumer<Piece> consumer){
        Piece.initPieces();
        for(Piece piece : Piece.pieceList){
            if(piece != Piece.Null_Piece) consumer.accept(piece);
        }
    }
    //新建棋局
    public void createNewGame(GameMode gameMode, int AIDepth){
        Data.data.listOfGameRecord.add(new GameRecord(
                gameMode.toString() + Data.getGameNum(gameMode),
                Data.data.listOfGameRecord.size(),
                LocalDateTime.now(),
                new GameTimeOfTwoSides(),
                gameMode, AIDepth));
        currentGameIndex = Data.data.listOfGameRecord.size() - 1;
        GameRecord gameRecord = Data.data.listOfGameRecord.getLast();
        gameRecord.listOfState.add(State.Red_To_Continue);
        gameRecord.listOfPart.add(Part.Red);
        gameRecord.listOfNewPieces.add(Piece.copyCurrentPieces());
        gameRecord.listOfMove.add(Move.NULL_MOVE);
    }

    //所有棋子之间的通信
    public static List<PieceInnerListener> listeners = new ArrayList<>();
    public interface PieceInnerListener{
        void toInActivate(Piece source);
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
        void stopShowing();
    }

    //下面这些全都是关于棋局回放的方法
    public void displayOrPause(){
        display = !display;
        if (display) display();
        else pause();
    }
    public void display(){
        System.out.println("开始自动播放");
        //开始自动播放
    }
    public void pause(){
        System.out.println("暂停播放");
        //暂停播放
    }
    public void previous(){
        if(currentStep > 1) currentStep--;
        else System.out.println("当前已经是第一步");
    }
    public void next(){
        currentStep++;
    }
    public void first(){
        currentStep = 1;
    }
    public void last(){

    }

}
