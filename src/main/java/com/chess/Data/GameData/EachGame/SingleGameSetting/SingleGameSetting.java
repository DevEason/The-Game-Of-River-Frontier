package com.chess.Data.GameData.EachGame.SingleGameSetting;

/**
 * 单局游戏设置，每一局游戏都有独立的配置
 * @param gameMode
 * @param canRegret
 * @param AI_SearchDepth
 */
public record SingleGameSetting(GameMode gameMode, Boolean canRegret, int AI_SearchDepth) {

}
