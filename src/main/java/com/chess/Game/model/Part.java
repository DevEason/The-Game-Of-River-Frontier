package com.chess.Game.model;
/**
 * @author LWAN
 */
public enum Part {
    RED,

    BLACK;

    /**
     * 返回相反的势力
     */
    public static Part getOpposite(Part part) {
        if (part == RED) {
            return BLACK;
        } else {
            return RED;
        }
    }
}
