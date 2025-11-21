package com.chess.Game.history;

import com.chess.Game.model.Piece;
import com.chess.Game.model.Place;
/**
* {@code Move}纯纯简单的记录类，它不会被单独使用，每次创建对象时都不会有名字，
 * 而是直接按照每一回合棋子移动的顺序
 * 以此在{@code GameRecord}里执行{@code listOfMove.add(new Move(Piece.xxx))}
 * @author Eason
*/
public record Move(Piece piece, Place from, Place to) {
}
