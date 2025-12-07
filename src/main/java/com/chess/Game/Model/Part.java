package com.chess.Game.Model;
/**
 * @author LWAN
 */
public enum Part
{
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

    public String getName(){
        return switch (this) {
            case Red -> "红方";
            case Black -> "黑方";
        };
    }
}
