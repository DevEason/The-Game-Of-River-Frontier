package com.chess.Game;

import com.chess.Game.history.GameRecord;

import java.util.List;

/**
 * 棋局项目管理器，这是一个重量级管理器，
 * 负责棋局创建与初始化（创建新的GameRecord对象并直接存储到listOfGameRecord）
 * 棋局保存、棋局加载、棋局数据管理
 * 辨析：GameManager更像是棋局数据的总管理员和搬运工，
 *    而GameRecord其实就是每一盘棋的公开数据池
 *  至于Move则是记录着每一步走子的记录类，
 */
public class GameManager {
    List<GameRecord> listOfGameRecord;
}
