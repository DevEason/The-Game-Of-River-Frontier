package com.chess.Game.GameRecord;

import java.io.Serial;
import java.io.Serializable;
import java.time.Duration;
/**
 * 存储于{@code GameRecord}中
 * @author LWAN
 */
public class GameTimeOfTwoSides implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    static Duration gameTimeOfRed;
    static Duration gameTimeOfBlack;

}
