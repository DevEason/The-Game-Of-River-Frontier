package com.chess.Game.Model;

import com.chess.Game.GameRecord.Move;
import com.chess.Game.GameRecord.State;

import java.util.ArrayList;
import java.util.List;

import static com.chess.Game.Model.Place.NULL_PLACE;

/**
 * 只是接口，具体实现在{@code Role}
 * @author LWAN
 */
public interface Rule
{
    public static final int NULL = 0;
    public static final int MYPART = 1;
    public static final int ENEMYPART = -1;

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
     * @param place 当前棋子在棋盘坐标位置
     * @return 当前棋子可走范围集合
     */
    List<Place> rangeCollect(Piece[][] pieces, Part part, Place place);

    /**
     * 判断是否会造成将帅照面
     * @param pieces 棋盘棋子情况
     * @param part 当前棋手势力方
     * @param from 当前棋子在棋盘坐标位置
     * @param to 走棋后位置
     * @return 是否会造成将帅照面
     */
    default boolean willCauseBossFaceBoss(Piece[][] pieces, Part part, Place from, Place to){
        Piece[][] nextPieces = Move.getNextPieces(pieces, new Move(pieces, from, to));
        Place myBossPlace = State.getBossPlace(nextPieces, part);
        Place enemyBossPlace = State.getBossPlace(nextPieces, Part.getOpposite(part));
        return myBossPlace.x == enemyBossPlace.x && !hasBlock(nextPieces, myBossPlace, enemyBossPlace);
    }

    /**
     * 对走子操作进行预先检查
     * @param pieces 棋盘棋子情况
     * @param part 当前棋手势力方
     * @param from 当前棋子在棋盘坐标位置
     * @param to 走棋后位置
     * @return 走子操作是否合法
     */
    default boolean basicPreCheck(Piece[][] pieces, Part part, Place from, Place to)
    {
        if (from == NULL_PLACE || to == NULL_PLACE)
        {
            return false;
        } else if (pieces[from.x][from.y] == Piece.Null_Piece || pieces[from.x][from.y].part != part)
        {
            return false;
        } else if (from.x == to.x && from.y == to.y)
        {
            return false;
        } else if (getPlaceNature(pieces, part, to) == MYPART)
        {
            return false;
        } else if (!isNextMoveInRange(pieces, part, from,to))
        {
            return false;
        }
        return true;
    }

    /**
     * 判断某一位置棋子的性质
     * @param pieces 棋盘棋子情况
     * @param part 当前棋手势力方
     * @param place 走棋后位置
     * @return 目的地位置的性质
     */
    default int getPlaceNature(Piece[][] pieces, Part part, Place place)
    {
        if (pieces[place.x][place.y] == Piece.Null_Piece)
        {
            return NULL;
        } else if (pieces[place.x][place.y].part == part)
        {
            return MYPART;
        } else
        {
            return ENEMYPART;
        }
    }

    /**
     * 判断下一步走子是否在规定范围内
     * @param pieces 棋盘棋子情况
     * @param part 当前棋手势力方
     * @param from 当前棋子在棋盘坐标位置
     * @param to 走棋后位置
     * @return 下一步走子是否在规定范围内
     */
    default boolean isNextMoveInRange(Piece[][] pieces, Part part, Place from, Place to)
    {
        return rangeCollect(pieces, part, from).contains(to);
    }

    /**
     * 判断两个棋子中间是否有阻碍
     * @param pieces 棋盘棋子情况
     * @param first 第一个棋子的位置
     * @param second 第二个棋子的位置
     * @return 是否有阻碍
     */
    default boolean hasBlock(Piece[][] pieces, Place first, Place second)
    {
        //同一位置
        if (first.x == second.x && first.y == second.y)
        {
            return false;
        }
        //同一列
        if (first.x == second.x && first.y != second.y)
        {
            for (int y = Math.min(first.y, second.y) + 1; y < Math.max(first.y, second.y); y++)
            {
                if (pieces[first.x][y] != Piece.Null_Piece)
                {
                    return true;
                }
            }
            return false;
        }
        //同一行
        if (first.x != second.x && first.y == second.y)
        {
            for (int x = Math.min(first.x, second.x) + 1; x < Math.max(first.x, second.x); x++)
            {
                if (pieces[x][first.y] != Piece.Null_Piece)
                {
                    return true;
                }
            }
            return false;
        }
        //不是同一行也不是同一列
        return true;
    }

    /**
     * 获取当前棋子所有的可走位置集合
     * @param pieces 棋盘棋子情况
     * @param part 当前棋手势力方
     * @param from  当前棋子在棋盘坐标位置
     * @return 当前棋子所有的可走位置集合
     * 用于可走位置的高亮提示，以及为AlphaBeta提供搜索范围
     */
    default public List<Place> findAllValidPlace(Piece[][] pieces, Part part, Place from)
    {
        List<Place> result = new ArrayList<>();
        List<Place> range = rangeCollect(pieces, part, from);
        for (int i = 0; i < range.size(); i++)
        {
            Place to = range.get(i);
            if (checkValidity(pieces, part, from, to))
            {
                result.add(to);
            }
        }
        return result;
    }

    /**
     * 报告选子不合法原因
     * @param pieces 棋盘棋子情况
     * @param part 当前棋手势力方
     * @param from  当前棋子在棋盘坐标位置
     * @return 不合法原因
     */
    default public String reportFromMistake(Piece[][] pieces, Part part, Place from)
    {
        if (from.equals(NULL_PLACE))
        {
            return "同志，你出界了";
        } else if (pieces[from.x][from.y].name == null)
        {
            return "擦亮你的眼睛!";
        } else if (pieces[from.x][from.y].part != part)
        {
            return "动你自己的棋!";
        }
        return null;
    }

    /**
     * 报告落子不合法原因
     * @param pieces 棋盘棋子情况
     * @param part 当前棋手势力方
     * @param from 走棋前位置
     * @param to 落子坐标位置
     * @return 不合法原因
     */
    default public String reportToMistake(Piece[][] pieces, Part part, Place from, Place to)
    {
        if (to.equals(NULL_PLACE))
        {
            return "同志，你出界了";
        } else if (from.equals(to))
        {
            return "不能原地踏步哟";
        } else if (getPlaceNature(pieces, part, to) == MYPART)
        {
            return "喜欢自己吃自己吗？";
        } else if (!isNextMoveInRange(pieces, part, from,to))
        {
            return "好好看自己能走的范围";
        } else if (willCauseBossFaceBoss(pieces, part, from, to))
        {
            return "这样会导致将帅照面哦";
        } else
        {
            Piece selectedPiece = pieces[from.x][from.y];
            return selectedPiece.name + "不能这么走哦";
        }
    }
}
