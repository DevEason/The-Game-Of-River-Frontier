package com.chess.Game.history;

import com.chess.Game.model.Piece;
import com.chess.Game.model.Place;
/**
* {@code Move}是对每一步走子的记录
 * 每一步走子都会创建新的Move对象，它们按顺序
 * 存储于{@code GameRecord}里的{@code listOfMove}列表中
 * @author Eason
*/
public record Move(Piece piece, Place from, Place to) {
}
