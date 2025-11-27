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
public class Move implements Serializable
{
    @Serial
    private static final long serialVersionUID = 1L;

    Piece[][] currentpieces;
    Place from;
    Place to;
    boolean isEat;

    //构造方法：
    public Move(Piece[][] pieces, Place from, Place to)
    {
        this.currentpieces = pieces;
        this.from = from;
        this.to = to;
        if (pieces[to.x][to.y] != null)
        {
            this.isEat = true;
        } else
        {
            this.isEat = false;
        }
    }

    @Override
    public String toString()
    {
        return currentpieces[from.x][from.y].name() + " " + from + " " + to;
    }

    /**
     * 执行走子操作
     * @param currentPieces 当前棋盘
     * @param from 走子起始位置
     * @param to 走子目标位置
     */
    public static void MovePiece(Piece[][] currentPieces, Place from, Place to)
    {

    }

    /**
     * 获得move之后的下一个棋盘情况
     * @param currentPieces 当前棋盘
     * @param move 走子
     * @return nextPieces
     */
    public static Piece[][] getNextPieces(Piece[][] currentPieces, Move move)
    {
        Piece[][] nextPieces = new Piece[9][10];
        Piece piece = move.currentpieces[move.from.x][move.from.y];
        Place from = move.from;
        Place to = move.to;
        nextPieces = currentPieces;
        nextPieces[to.x][to.y] = piece;
        nextPieces[from.x][from.y] = null;
        return nextPieces;
    }

}