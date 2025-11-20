package com.chess.Data.GameData.EachGame.SingleGameSetting;

public enum GameMode {
    playWithMyself,
    playWithAI,
    playOnWebsite;

    @Override
    public String toString(){
        return switch (this){
            case GameMode.playWithMyself -> "自娱自乐";
            case GameMode.playWithAI -> "AI陪练";
            case GameMode.playOnWebsite -> "联机游戏";
            default -> "中国象棋欢迎你~";
        };
    }
}
