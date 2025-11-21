package com.chess.Game.SingleGameConfig;

/**
 * 存储于{@code GameRecord}中
 */
public enum GameMode {
    playWithMyself,
    playWithAI,
    playOnWebsite;

    @Override
    public String toString(){
        return switch (this){
            case playWithMyself -> "自娱自乐";
            case playWithAI -> "AI陪练";
            case playOnWebsite -> "联机游戏";
            default -> "中国象棋欢迎你~";
        };
    }
}
