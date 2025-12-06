package com.chess.Game.Model;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author Eason
 */
public class Place implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;


    public static final Place NULL_PLACE = new Place(-1, -1);
    /**
     * 对应棋盘坐标对象池
     */
    private static final Place[][] placePool;

    static {
        // 初始化即开始建立棋盘上所有的位置坐标对象
        placePool = new Place[ChessBoard.RANGE_X][ChessBoard.RANGE_Y];
        for (int x = 0; x < ChessBoard.RANGE_X; x++) {
            for (int y = 0; y < ChessBoard.RANGE_Y; y++) {
                placePool[x][y] = new Place(x, y);
            }
        }
    }

    public final int x;
    public final int y;

    private Place(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * @param x 棋盘x坐标(从0-9)
     * @param y 棋盘y坐标(从0-10)
     * @return 对应棋盘坐标对象
     */
    public static Place of(int x, int y) {
        if (x < 0 || x >= ChessBoard.RANGE_X || y < 0 || y >= ChessBoard.RANGE_Y) {
            return NULL_PLACE;
        }
        return placePool[x][y];
    }

    @Override
    public String toString() {
        return "(" + x + "," + y + ")";
    }

    public static Place copyPlace(Place place){
        return new Place(place.x, place.y);
    }

    @Override
    public boolean equals(Object place){
        if(place instanceof Place){
            return this.x == ((Place) place).x && this.y == ((Place) place).y;
        }else{
            return false;
        }
    }

}
