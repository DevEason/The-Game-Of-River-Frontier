package com.chess.Game.Model;

import java.util.List;
/**
 * 只是接口，具体实现在{@code Role}
 * @author LWAN
 */
public interface Rule {
    /**
     * 检查 part 方在 piece棋盘上 由 from 至 to 的走棋是否符合规则
     * <p>
     * 前提步骤
     * 1. from != to
     * 2. from, to坐标都在棋盘之内
     * <p>
     * 检查
     * 1. 范围是否符合规则, 将, 士, 相是否在规定的区域内
     * 2. 是否有阻碍, 阻象眼或蹩马腿等
     * 3. 终点是否为空位或者是对方的棋子
     * 4. 路径是否符合规则, 车, 炮 走直线, 马走日等
     *
     * @param pieces 棋盘
     * @param part   当前走棋方
     * @param from   初始位置
     * @param to     走棋后位置
     * @return 当前走棋是否符合规则
     */
    boolean checkValidity(Piece[][] pieces, Part part, Place from, Place to);
    /**
     * 收集选中棋子的可走范围
     * @param pieces 棋盘棋子情况
     * @param part 当前棋手势力方
     * @param from 当前棋子在棋盘坐标位置
     * @return 当前棋子可走范围集合
     */
    List<Place> rangeCollect(Piece[][] pieces, Part part, Place from);

    /**
     * @param pieces 棋盘棋子情况
     * @param part   当前棋手势力方
     * @param place  当前棋子在棋盘坐标位置
     * @return 当前棋子所有的可走位置集合
     * 用于可走位置的高亮提示，以及为AlphaBeta提供搜索范围
     */
    List<Place> findAllValidPlace(Piece[][] pieces, Part part, Place place);

    /**
     * 对走子操作进行预先检查
     * @param pieces 棋盘棋子情况
     * @param part 当前棋手势力方
     * @param from 当前棋子在棋盘坐标位置
     * @param to 目的地位置
     * @return 走子操作是否合法
     */
    default boolean basicPreCheck(Piece[][] pieces, Part part, Place from, Place to)
    {

        if (from.x == -1 || from.y == -1 || to.x == -1 || to.y == -1)
        {
            return false;
        } else if (pieces[from.x][from.y] == null || pieces[from.x][from.y].part != part)
        {
            return false;
        } else if (from.x == to.x && from.y == to.y)
        {
            return false;
        }
        return true;
    }

    /**
     * 判断目的地位置的性质
     * @param pieces 棋盘棋子情况
     * @param part 当前棋手势力方
     * @param from 当前棋子在棋盘坐标位置
     * @param to 目的地位置
     * @return 目的地位置的性质
     */
    default int getDestinationNature(Piece[][] pieces, Part part, Place from, Place to)
    {
        if (pieces[to.x][to.y] == null)
        {
            return 0;
        } else if (pieces[to.x][to.y].part == part)
        {
            return 1;
        } else
        {
            return -1;
        }
    }



}
