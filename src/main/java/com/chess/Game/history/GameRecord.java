package com.chess.Game.history;

import com.chess.Game.SingleGameConfig.AIDepth;
import com.chess.Game.SingleGameConfig.GameMode;
import com.chess.Game.SingleGameConfig.GameTimeOfTwoSides;

import java.time.LocalDateTime;
import java.util.List;
/**
 * 功能[当前棋局所有数据的统一记录]：
 * 记录当场棋局的所有琐碎信息，
 * 在棋局初始化的时候统一初始化这里的数据，
 * 在棋局进行的时候实时更新这里的数据，
 * 在退出棋局时存储到{@code GameManager}的{@code List<GameRecord>}里面
 * 在下次继续玩或者回放的时候读取这里的信息
 * 内容：
 * 包括但不限于游戏启动时间、游戏模式、双方用时、是否结束、结局、AI搜索深度、每一步走子的行为清单
 * @author LWAN
 */
public record GameRecord(
    LocalDateTime startTime,
    GameTimeOfTwoSides gameTimeOfTwoSides,
    Boolean GameOver,
    GameMode gameMode,
    Result result,
    AIDepth aiDepth,

    List<MovePiece> listOfMove
){
}
/*说明：record用于存储一组相关的数据
可以像普通类一样创建其实例，每一次new一个记录类都是一个新的对象
记录类通过构造方法来传递参数
例如：
GameRecord gameRecord = new GameRecord(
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