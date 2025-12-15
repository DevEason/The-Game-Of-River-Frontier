package com.chess.Game.GameRecord;

/**
 * 存储于{@code GameRecord}中
 * @author LWAN
 */
public enum GameMode
{
    playWithMyself,
    playWithAI,
    playOnWebsite,
    seeHistory;

    @Override
    public String toString(){
        return switch (this){
            case playWithMyself -> "自娱自乐";
            case playWithAI -> "AI陪练";
            case playOnWebsite -> "联机游戏";
            case seeHistory -> "历史对战";
        };
    }

    public String toSimpleString(){
        return switch (this){
            case playWithMyself -> "Myself";
            case playWithAI -> "AI";
            case playOnWebsite -> "Web";
            case seeHistory -> "History";
        };
    }
}
