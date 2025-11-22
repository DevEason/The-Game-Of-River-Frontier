package com.chess.Game.history;

import com.chess.Game.SingleGameConfig.AIDepth;
import com.chess.Game.SingleGameConfig.GameMode;
import com.chess.Game.SingleGameConfig.GameTimeOfTwoSides;
import com.chess.Game.control.MovePiece;

import java.time.LocalDateTime;
import java.util.List;
/**
 * 1. {@code GameRecord}是当前棋局所有数据的统一记录，
 * <p> 记录当场棋局的所有琐碎信息
 * <p> 2.{@code GameRecord}在创建棋局时会被new出来，
 * <p>存储到{@code Data}里的{@code List<GameRecord>}中
 * <p>3. {@code List<GameRecode>}与{@code AccountInfo}平级，
 * <p> 二者共同存储在{@code Data}里
 * <p>4. {@code GameRecord}内容：
 * <p>包括但不限于游戏启动时间、游戏模式、双方用时、是否结束、结局、AI搜索深度、走子行为清单
 * @author LWAN
 */
public record GameRecord(
    LocalDateTime startTime,
    GameTimeOfTwoSides gameTimeOfTwoSides,
    Boolean GameOver,
    GameMode gameMode,
    Result result,
    AIDepth aiDepth,

    List<Move> listOfMove
){
}
/*说明：record用于存储一组相关的数据
可以像普通类一样创建其实例，每一次new一个记录类都是一个新的对象
记录类通过构造方法来传递参数
例如：
data gameRecord = new data(
    LocalDateTime.now(),
    new GameTimeOfTwoSides(),
    false,
    GameMode.playWithAI,
    Result.DRAW,
    new AIDepth(3),
    new ArrayList<>()
);

创建后，可以在外部通过record的方法直接访问gameRecord的各字段，
例如：gameRecord.startTime()
数据类适合用来封装和传递数据
封装集中了公共数据，写代码时直接读取和修改公共数据

 */