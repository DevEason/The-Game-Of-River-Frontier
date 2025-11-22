package com.chess.Game.GameRecord;

import com.chess.Game.Model.Piece;
import com.chess.Game.Model.Place;

import java.io.Serial;
import java.io.Serializable;

/**
* <p> 1. {@code Move}是对每一次走子的记录
 *<p>每一次走子都会创建新的Move对象，它们按顺序
 *<p> 存储于{@code GameRecord}里的{@code List<Move>}列表中
 *<p> 2. 多个{@code GameRecord}组成{@code List<GameRecord>}，
 *<p> {@code List<GameRecord>}与{@code AccountInfo}平级，一起存储在{@code Data}里面
 *<p> 3. 至于{@code MovePiece}则是走子的控制器，并不属于上面的数据体系
 * @author LWAN
*/
public class Move implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    Piece piece;
    Place from;
    Place to;
}
