package com.chess.Game.SingleGameConfig;

public enum GameMode {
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
            default -> "中国象棋欢迎你~";
        };
    }
}
