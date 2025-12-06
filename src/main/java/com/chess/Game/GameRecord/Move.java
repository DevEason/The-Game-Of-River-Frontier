package com.chess.Game.GameRecord;

import com.chess.Game.Model.Piece;
import com.chess.Game.Model.Place;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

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

    public static Move NULL_MOVE = new Move(Piece.Null_Pieces,Place.NULL_PLACE,Place.NULL_PLACE);

    public Piece[][] currentPieces;
    public Place from;
    public Place to;
    public boolean isEat;
    public Piece eatenPiece = Piece.Null_Piece;

    //构造方法：
    public Move(Piece[][] pieces, Place from, Place to)
    {
        this.currentPieces = pieces;
        this.from = from;
        this.to = to;
        if(from.x != Place.NULL_PLACE.x && from.y != Place.NULL_PLACE.y &&
                to.x != Place.NULL_PLACE.x && to.y != Place.NULL_PLACE.y){
            this.isEat = (pieces[to.x][to.y] != Piece.Null_Piece);
        }
        if(isEat){
            this.eatenPiece = currentPieces[to.x][to.y];
        }
    }

    @Override
    public String toString()
    {
        if(from.x >= 0 && from.y >= 0){
            if(isEat){
                return currentPieces[from.x][from.y].name() + ": " + from + " -> " + to + "  eat " + eatenPiece.name();
            }else{
                return currentPieces[from.x][from.y].name() + ": " + from + " -> " + to;
            }
        }
        return null;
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
        Piece[][] nextPieces = Piece.copyPieces(currentPieces);
        Piece piece = move.currentPieces[move.from.x][move.from.y];
        Place from = move.from;
        Place to = move.to;
        nextPieces[to.x][to.y] = piece;
        nextPieces[from.x][from.y] = Piece.Null_Piece;
        return nextPieces;
    }

    /**
     * 根据Move列表，得到按先后顺序排列的被吃子列表
     * @param listOfMove 走子列表
     * @return 被吃子列表 (有序)
     */
    public static List<Piece> getEatenPieces(List<Move> listOfMove){
        //如果所有元素都不满足filter的条件，就会返回一个空的List
        return listOfMove.stream().filter(move -> move.isEat).map(move -> move.eatenPiece).toList();
    }
    /**
     * 得到当前走的是哪个子
     */
    public static Piece getMovingPiece(Move move){
        return move.currentPieces[move.from.x][move.from.y];
    }

}