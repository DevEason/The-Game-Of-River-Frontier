package com.chess.Data.GameData.EachGame.Time;

import java.time.LocalDateTime;

public record GameTime(LocalDateTime startTime,
                       LocalDateTime RED_Duration,
                       LocalDateTime BLACK_Duration) {
}