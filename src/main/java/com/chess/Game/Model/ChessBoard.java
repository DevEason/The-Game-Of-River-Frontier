package com.chess.Game.Model;

import java.awt.*;

/**
 * @author Eason
 */
//棋盘二维数组
//Boss位置属性；
//初始化方法；
//棋子访问方法；
//走子执行方法；
//状态检查方法；
//克隆方法；
public class ChessBoard implements Cloneable{
    /**
     * 棋盘X轴范围
     */
    public static final int RANGE_X = 9;
    /**
     * 棋盘Y轴范围
     */
    public static final int RANGE_Y = 10;
    /**
     * 棋盘尺寸
     */
    public static final Dimension boardRect = new Dimension(1055, 1073);
    /**
     * 棋子直径
     */
    public static final int PIECE_DIAMETER = 84;
    /**
     * Place(0,0)对应的x
     */
    public static final int X_ORIGIN = 246;
    /**
     * Place(0,0)对应的y
     */
    public static final int Y_ORIGIN = 42;
    /**
     * Place(8,9)对应的x
     */
    public static final int X_FINAL = 1430;
    /**
     * Place(8,9)对应的y
     */
    public static final int Y_FINAL = 1140;
    /**
     * 网格宽
     */
    public static final int GRID_WIDTH = 89;
    /**
     * 网格高
     */
    public static final int GRID_HEIGHT = 79;
    /**
     *
     */
    public static Piece[][] currentSituation;

    /**
     * 根据所属Place位置得到棋子相应坐标
     */
    public static Point convertPlaceToPoint(int x, int y) {
        return new Point(X_ORIGIN + x * GRID_WIDTH - PIECE_DIAMETER / 2,
                Y_ORIGIN + y * GRID_HEIGHT - PIECE_DIAMETER / 2);
    }

    public static Point convertPlaceToPoint(Place place) {
        return new Point(X_ORIGIN + place.x * GRID_WIDTH - PIECE_DIAMETER / 2,
                Y_ORIGIN + place.y * GRID_HEIGHT - PIECE_DIAMETER / 2);
    }

    /**
     * 根据指定位置的点找到所属Place位置
     */
    public static Place convertLocationToPlace(Point point) {
        final int x = (point.x - X_ORIGIN) / GRID_WIDTH;
        final int y = (point.y - Y_ORIGIN) / GRID_HEIGHT;
        if (x >= ChessBoard.RANGE_X || y >= ChessBoard.RANGE_Y) {
            return null;
        }
        return Place.of(x, y);
    }
}
