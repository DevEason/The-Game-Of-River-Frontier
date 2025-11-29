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
public class ChessBoard implements Cloneable {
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
     * 棋子半径
     */
    public static final int PIECE_RADIUS = PIECE_DIAMETER / 2;
    /**
     * 棋子绘图直径
     */
    public static final int displayedDiameter = ChessBoard.PIECE_DIAMETER - 8;
    /**
     * Place(0,0)对应的x
     */
    public static final int X_ORIGIN = 296;
    /**
     * Place(0,0)对应的y
     */
    public static final int Y_ORIGIN = 42;
    /**
     * Place(8,9)对应的x
     */
    public static final int X_FINAL = 1480;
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
     * 空Point
     */
    public static final Point NULL_POINT = new Point(-10,-10);
    /**
     * 红方墓碑位置（左上）
     */
    public static final Point[] redTomb = new Point[16];
    static{
        int initialX = 0; int initialY = 0;
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 5; j++) {
                redTomb[i * 5 + j] = new Point(initialX + (displayedDiameter + 4) * i, initialY + (displayedDiameter + 4) * j);
            }
        }
        redTomb[15] = new Point(1100, initialY + (int)((displayedDiameter + 4) * 4.5));
    }
    /**
     * 黑方墓碑位置（左下）
     */
    public static final Point[] blackTomb = new Point[16];
    static{
        int initialX = 0; int initialY = 716;
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 5; j++) {
                blackTomb[i * 5 + j] = new Point(initialX + (displayedDiameter + 4) * i, initialY - (displayedDiameter + 4) * j);
            }
        }
        blackTomb[15] = new Point(1100, initialY - (int)((displayedDiameter + 4) * 4.5));
    }
    /**
     * 根据所属Place位置得到棋子中心相应坐标
     */
    public static Point convertPlaceToPoint(Place place) {
        if(place == null || place.x == Place.NULL_PLACE.x) return NULL_POINT;
        return new Point(X_ORIGIN + place.x * GRID_WIDTH,
                Y_ORIGIN + place.y * GRID_HEIGHT);
    }

    /**
     * 根据Point找到Place
     */
    public static Place convertPointToPlace(Point point){
        Point gridPoint = getNearestGridPoint(point);
        if(gridPoint.x == NULL_POINT.x) return Place.NULL_PLACE;
        return Place.of((point.x - X_ORIGIN) / GRID_WIDTH, (point.y - Y_ORIGIN) / GRID_HEIGHT);
    }

    /**
     * 根据指定的点找到最近的格点
     */
    public static Point getNearestGridPoint(Point point) {
        int x = X_ORIGIN + (point.x - X_ORIGIN) / GRID_WIDTH * GRID_WIDTH;
        int y = Y_ORIGIN + (point.y - Y_ORIGIN) / GRID_HEIGHT * GRID_HEIGHT;
        int leftInterval = (point.x - X_ORIGIN) % GRID_WIDTH;
        int rightInterval = GRID_WIDTH - leftInterval;
        int upInterval = (point.y - Y_ORIGIN) % GRID_HEIGHT;
        int downInterval = GRID_HEIGHT - upInterval;

        if(leftInterval > rightInterval)    x += GRID_WIDTH;
        if(upInterval > downInterval)       y += GRID_HEIGHT;

        if(x < X_ORIGIN || x > X_FINAL || y < Y_ORIGIN || y > Y_FINAL) return NULL_POINT;

        return new Point(x,y);
    }
}
