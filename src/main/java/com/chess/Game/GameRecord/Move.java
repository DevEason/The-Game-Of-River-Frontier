package com.chess.Game.GameRecord;

import com.chess.Game.Model.Piece;
import com.chess.Game.Model.Place;

import java.io.Serial;
import java.io.Serializable;

/**
 * <p> 1. {@code Move}是一个走子控制器，提供走子的方法,同时记录每一次走子
 * <p> 2. 拥有void MovePiece(Piece piece, Place from Place to)，
 * <p> 会使用{@code Role.xxx.rule.checkValidity()}判断走棋是否合法
 *<p> 3. 每一次走子都会创建新的Move对象，它们按顺序
 *<p> 存储于{@code GameRecord}里的{@code List<Move>}列表中
 *<p> 4. 多个{@code GameRecord}组成{@code List<GameRecord>}，
 *<p> {@code List<GameRecord>}与{@code AccountInfo}平级，一起存储在{@code Data}里面
 * @author LWAN
*/
public class Move implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    Piece piece;
    Place from;
    Place to;
}
