package com.chess.Game.Model;
/**
 * @author LWAN
 */
public enum Part {
    Red,
    Black;

    /**
     * 返回相反的势力
     */
    public static Part getOpposite(Part part) {
        if (part == Red) {
            return Black;
        } else {
            return Red;
        }
    }
}
