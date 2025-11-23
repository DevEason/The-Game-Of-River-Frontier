package com.chess.UI.service;

import com.chess.Game.Model.Piece;

public class GameService extends AbstractService{
    public boolean isOver = true;
    public boolean isStop = true;
    public boolean display = false;
    public static int currentStep = 1;

    //初始化棋子位置
    public void initChessLocation(){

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
