package com.chess.Game.history;

import com.chess.Game.SingleGameConfig.GameConfig;
import com.chess.Game.SingleGameConfig.GameMode;
import com.chess.Config.Skin;

import java.time.LocalDateTime;
import java.util.List;
/**
 * @author LWAN
 */
public record GameRecord(
    Result result,
    Boolean GameOver,
    List<Move> ListOfMove,
    LocalDateTime startTime,
    Skin skin,
    GameMode gameMode,
    GameConfig gameConfig
){
}
