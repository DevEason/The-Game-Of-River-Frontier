package com.chess.Game.Control;

import com.chess.Game.Model.Piece;
import com.chess.Game.Model.Place;

/**
 *<p> 1. Move是一个走子控制器，提供走子的方法。
 *<p> 2. 拥有void MovePiece(Piece piece, Place from Place to)，
 *<p> 会使用{@code Role.xxx.rule.checkValidity()}判断走棋是否合法
 * @author LWAN
 */
public class MovePiece
{
    Piece piece;
    Place from;
    Place to;

    public MovePiece(){

    }
}
