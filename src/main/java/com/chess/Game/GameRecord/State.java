package com.chess.Game.GameRecord;

import com.chess.Game.Model.Part;
import com.chess.Game.Model.Piece;
import com.chess.Game.Model.Place;
import com.chess.Game.Model.Role;

import java.util.ArrayList;
import java.util.List;

import static com.chess.Game.GameRecord.Move.getNextPieces;

/**
 * {@code Result}枚举类合并到了{@code State}里面
 * 查看历史记录的时候，只需访问{@code State}就可以了
 * 存储于{@code GameRecord}中
 * @author LWAN
 */
public enum State
{
    Red_Be_Checked,     //被将军
    Red_Be_Checkmate,   //被将死
    Red_Be_Stalemate,   //困毙
    Red_To_Continue,    //可正常走子
    Black_Be_Checked,
    Black_Be_Checkmate,
    Black_Be_Stalemate,
    Black_To_Continue,
    Draw,               //平局
    Red_Surrender,      //投降
    Black_Surrender,
    Red_Loses_By_Perpetual_Check,
    Black_Loses_By_Perpetual_Check;

    public static boolean bothAgreeToDraw;

    @Override
    public String toString(){
        return switch (this){
            case Red_Be_Checked -> "红方被将军";
            case Red_Be_Checkmate -> "红方被将死";
            case Red_Be_Stalemate -> "红方被困毙";
            case Red_To_Continue -> "红方落子";
            case Black_Be_Checked -> "黑方被将军";
            case Black_Be_Checkmate -> "黑方被将死";
            case Black_Be_Stalemate -> "黑方被困毙";
            case Black_To_Continue -> "黑方落子";
            case Draw -> "平局";
            case Red_Surrender -> "红方投降";
            case Black_Surrender -> "黑方投降";
            case Red_Loses_By_Perpetual_Check -> "红方长将负";
            case Black_Loses_By_Perpetual_Check -> "黑方长将负";
        };
    }

    /**
     * 得到将帅的位置
     * @param pieces 棋盘棋子情况
     * @param part 将帅势力方
     * @return 将帅位置
     */
    public static Place getBossPlace(Piece[][] pieces, Part part)
    {
        for (int x = 0; x < pieces.length; x++)
        {
            for (int y = 0; y < pieces[x].length; y++)
            {
                if (pieces[x][y].part == part && pieces[x][y].role == Role.Boss)
                {
                    return Place.of(x, y);
                }
            }
        }
        return Place.NULL_PLACE;
    }

    /**
     * 判断某位置是否安全
     * @param pieces 棋盘棋子情况
     * @param enemyPart 敌方棋手势力方
     * @param place 目位置
     * @return 是否安全
     */
    public static boolean isSafe(Piece[][] pieces, Part enemyPart, Place place)
    {
        for (int x = 0; x < pieces.length; x++)
        {
            for (int y = 0; y < pieces[x].length; y++)
            {
                if (pieces[x][y].part == enemyPart)
                {
                    Piece ennmypiece = pieces[x][y];
                    if (ennmypiece.role.rule.checkValidity(pieces, enemyPart, Place.of(x, y), place))
                    {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    /**
     * 获取下一步棋局所有可能的状态
     * @param currentPieces 当前棋盘情况
     * @param previousPart 上一次落子方
     * @return 下一步棋局所有可能状态的集合
     */
    public static List<Piece[][]> getAllPossibleNextPieces(Piece[][] currentPieces, Part previousPart)
    {
        List<Piece[][]> result = new ArrayList<>();
        Part nextPart = Part.getOpposite(previousPart);
        for (int x = 0; x < currentPieces.length; x++)
        {
            for (int y = 0; y < currentPieces[x].length; y++)
            {
                if (currentPieces[x][y].part == nextPart)
                {
                    Piece selectedPiece = currentPieces[x][y];
                    List<Place> validPlace = selectedPiece.role.rule.findAllValidPlace(currentPieces, nextPart, Place.of(x, y));
                    for (int i = 0; i < validPlace.size(); i++)
                    {
                        Move move = new Move(currentPieces, Place.of(x, y), validPlace.get(i));
                        Piece[][] pieces = getNextPieces(currentPieces, move);
                        result.add(pieces);
                    }
                }
            }
        }
        return result;
    }

    /**
     * 获取剩余的棋子
     * @param pieces 当前棋盘
     * @return 剩余的棋子列表
     */
    public static List<Piece> getRestPieces(Piece[][] pieces)
    {
        List<Piece> restPieces = new ArrayList<>();
        for (int x = 0; x < pieces.length; x++)
        {
            for (int y = 0; y < pieces[x].length; y++)
            {
                if (pieces[x][y] != Piece.Null_Piece)
                {
                    restPieces.add(pieces[x][y]);
                }
            }
        }
        return restPieces;
    }

    /**
     * 判断某一方是否有进攻棋子
     * @param currentPieces 棋盘棋子情况
     * return 是否有进攻棋子
     */
    public static boolean hasAttackPiece(Piece[][] currentPieces)
    {
        List<Piece> restPieces = getRestPieces(currentPieces);
        for (Piece piece : restPieces)
        {
            if (piece.role.equals(Role.Soldier) || piece.role.equals(Role.Horse)
                || piece.role.equals(Role.Car) || piece.role.equals(Role.Cannon))
            {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断两个棋盘是否一样
     * @param pieces1 棋盘1
     * @param pieces2 棋盘2
     * @return 是否一样
     */
    public static boolean isSame(Piece[][] pieces1, Piece[][] pieces2)
    {
        for (int x = 0; x < pieces1.length; x++)
        {
            for (int y = 0; y < pieces1[x].length; y++)
            {
                Piece first = pieces1[x][y];
                Piece second = pieces2[x][y];
                if (first.part != second.part || first.role != second.role)
                {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * 当前局面计入出现次数。只有棋盘和轮到的一方均相同，才算重复。
     * 单方在两段循环中每步都将军时判该方负，其余三次重复判和。
     */
    private static State repetitionResult(Piece[][] pieces, Part nextPart, State currentState, GameRecord history)
    {
        int matches = 1;
        for (int step = history.listOfPieces.size() - 1; step >= 0; step--)
        {
            if (history.listOfPart.get(step) != nextPart || !isSame(history.listOfPieces.get(step), pieces))
            {
                continue;
            }
            if (++matches == 3)
            {
                boolean redAlwaysChecks = true;
                boolean blackAlwaysChecks = true;
                // 从第一次出现之后的走子开始，包含刚完成的这一步。
                for (int i = step + 1; i <= history.listOfState.size(); i++)
                {
                    boolean current = i == history.listOfState.size();
                    Part sideToMove = current ? nextPart : history.listOfPart.get(i);
                    State state = current ? currentState : history.listOfState.get(i);
                    if (sideToMove == Part.Black) redAlwaysChecks &= state == Black_Be_Checked;
                    else blackAlwaysChecks &= state == Red_Be_Checked;
                }
                if (redAlwaysChecks && !blackAlwaysChecks) return Red_Loses_By_Perpetual_Check;
                if (blackAlwaysChecks && !redAlwaysChecks) return Black_Loses_By_Perpetual_Check;
                return Draw;
            }
        }
        return currentState;
    }

    /**
     * 根据新局面判断胜负。history 中只包含这一步之前的局面。
     */
    public static State checkState(Piece[][] currentPieces, Part previousPart, GameRecord history)
    {
        Part nextPart = Part.getOpposite(previousPart);
        Place bossPlace = getBossPlace(currentPieces, nextPart);
        if (bossPlace == Place.NULL_PLACE)
        {
            return nextPart == Part.Red ? Red_Be_Checkmate : Black_Be_Checkmate;
        }
        boolean checked = !isSafe(currentPieces, previousPart, bossPlace);
        boolean hasLegalMove = getAllPossibleNextPieces(currentPieces, previousPart).stream()
                .anyMatch(next -> isSafe(next, previousPart, getBossPlace(next, nextPart)));
        if (!hasLegalMove)
        {
            if (checked) return nextPart == Part.Red ? Red_Be_Checkmate : Black_Be_Checkmate;
            return nextPart == Part.Red ? Red_Be_Stalemate : Black_Be_Stalemate;
        }
        if (bothAgreeToDraw || !hasAttackPiece(currentPieces)) return Draw;

        State currentState = checked
                ? (nextPart == Part.Red ? Red_Be_Checked : Black_Be_Checked)
                : (nextPart == Part.Red ? Red_To_Continue : Black_To_Continue);
        return repetitionResult(currentPieces, nextPart, currentState, history);
    }

    /**
     * 根据传入的State枚举类型判断游戏是否已结束
     * @param state 游戏状态
     * @return 游戏是否已结束
     */
    public static boolean isOver(State state){
        return state == Red_Be_Checkmate || state == Black_Be_Checkmate ||
               state == Red_Be_Stalemate || state == Black_Be_Stalemate ||
               state == Draw || state == Red_Surrender || state == Black_Surrender ||
               state == Red_Loses_By_Perpetual_Check || state == Black_Loses_By_Perpetual_Check;
    }

    public static boolean isWin(Part part, State state){
        return switch (part) {
            case Red -> state == Black_Be_Checkmate || state == Black_Be_Stalemate ||
                    state == Black_Surrender || state == Black_Loses_By_Perpetual_Check;
            case Black -> state == Red_Be_Checkmate || state == Red_Be_Stalemate ||
                    state == Red_Surrender || state == Red_Loses_By_Perpetual_Check;
        };
    }
}
