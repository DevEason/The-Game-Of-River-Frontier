package com.chess.Game.GameRecord;

import com.chess.Game.Data;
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
    Black_Surrender;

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
                if (!pieces1[x][y].equals(pieces2[x][y]))
                {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * 判断是否是和棋
     * @param currentPieces 棋盘棋子情况
     * @param gameRecord 当前棋局记录
     * return 是否是和棋
     */
    public static boolean isDraw(Piece[][] currentPieces, GameRecord gameRecord)
    {
        GameRecord previousGameRecord = gameRecord.clone();
        if (bothAgreeToDraw)
        {
            return true;
        }
        List<Piece[][]> listOfPieces = previousGameRecord.listOfPieces;
        List<Part> listOfPart = previousGameRecord.listOfPart;
        if (listOfPart.isEmpty())
        {
            return false;
        }
        Part currentPart = Part.getOpposite(listOfPart.getLast());
        List<State> listOfState = previousGameRecord.listOfState;
        int samePiecesCount = 0;
        for (int i = 0; i < listOfPieces.size() - 1; i++)
        {
            Piece[][] selectedPieces = listOfPieces.get(i);
            Part selectedPart = listOfPart.get(i);
            if (isSame(selectedPieces, currentPieces) && selectedPart.equals(currentPart))
            {
                samePiecesCount++;
            }
            if (samePiecesCount == 3)
            {
                return true;
            }
        }
        //无进攻子
        if (!hasAttackPiece(currentPieces))
        {
            return true;
        }
        //单马或单炮
        if (getRestPieces(currentPieces).size() == 3)
        {
            List<Piece> restPieces = getRestPieces(currentPieces);
            for (Piece piece : restPieces)
            {
                if (piece.role.equals(Role.Horse) || piece.role.equals(Role.Cannon))
                {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 判断当前棋局状态
     * @param currentPieces 棋盘棋子情况
     * @param previousPart 上一次落子的方
     * @param gameRecord 当前棋局记录
     * @return 当前棋局状态
     */
    public static State checkState(Piece[][] currentPieces, Part previousPart, GameRecord gameRecord)
    {
        List<Piece[][]> allPossibleNextPieces = getAllPossibleNextPieces(currentPieces, previousPart);

//        Part currentPart = Part.getOpposite(previousPart); // 当前要走棋的一方
//        Place bossPlace = getBossPlace(currentPieces, currentPart); //将帅位置
//        //注意：findAllValidPlace 必须已排除送将
//        // 检查当前是否被将军（将/帅是否被敌方攻击）
//        boolean inCheck = !isSafe(currentPieces, Part.getOpposite(currentPart), bossPlace);
//        boolean hasLegalMove = !allPossibleNextPieces.isEmpty();
//
//        if (inCheck) {
//            if (!hasLegalMove) {
//                // 被将军且无合法走法 → 将死
//                return (currentPart == Part.Red) ? Red_Be_Checkmate : Black_Be_Checkmate;
//            } else {
//                // 被将军但有合法走法 → 被将军
//                return (currentPart == Part.Red) ? Red_Be_Checked : Black_Be_Checked;
//            }
//        } else {
//            if (!hasLegalMove) {
//                // 未被将军但无任何合法走法 → 困毙
//                return (currentPart == Part.Red) ? Red_Be_Stalemate : Black_Be_Stalemate;
//            } else {
//                // 正常对局
//                return (currentPart == Part.Red) ? Red_To_Continue : Black_To_Continue;
//            }
//        }
        //和棋
        if (isDraw(currentPieces, gameRecord))
        {
            return Draw;
        }
        //红方走一步之后
        if (previousPart == Part.Red)
        {
            //黑方是否被将军
            Place currentblackBossPlace = getBossPlace(currentPieces, Part.Black);
            if (!isSafe(currentPieces, Part.Red, currentblackBossPlace))
            {
                //黑方是否被将死
                for (int i = 0; i < allPossibleNextPieces.size(); i++)
                {
                    Piece[][] nextPieces = allPossibleNextPieces.get(i);
                    Place nextBlackBossPlace = getBossPlace(nextPieces, Part.Black);
                    if (isSafe(nextPieces, Part.Red, nextBlackBossPlace))
                    {
                        if (gameRecord.Black_Be_CheckedNumber == 2)
                        {
                            return Draw;
                        } else
                        {
                            gameRecord.Black_Be_CheckedNumber++;
                            return Black_Be_Checked;
                        }
                    }
                }
                return Black_Be_Checkmate;
            } else
            {
                gameRecord.Black_Be_CheckedNumber = 0;
                //黑方是否被困毙
                for (int i = 0; i < allPossibleNextPieces.size(); i++)
                {
                    Piece[][] nextPieces = allPossibleNextPieces.get(i);
                    Place nextBlackBossPlace = getBossPlace(nextPieces, Part.Black);
                    if (isSafe(nextPieces, Part.Red, nextBlackBossPlace))
                    {
                        return Black_To_Continue;
                    }
                }
                return Black_Be_Stalemate;
            }
        }
        //黑方走一步之后
        else
        {
            //红方是否被将军
            Place currentRedBossPlace = getBossPlace(currentPieces, Part.Red);
            if (!isSafe(currentPieces, Part.Black, currentRedBossPlace))
            {
                //红方是否被将死
                for (int i = 0; i < allPossibleNextPieces.size(); i++)
                {
                    Piece[][] nextPieces = allPossibleNextPieces.get(i);
                    Place nextRedBossPlace = getBossPlace(nextPieces, Part.Red);
                    if (isSafe(nextPieces, Part.Black, nextRedBossPlace))
                    {
                        if (gameRecord.Red_Be_CheckedNumber == 2)
                        {
                            return Draw;
                        } else
                        {
                            gameRecord.Red_Be_CheckedNumber++;
                            return Red_Be_Checked;
                        }
                    }
                }
                return Red_Be_Checkmate;
            } else
            {
                gameRecord.Red_Be_CheckedNumber = 0;
                //黑方是否被困毙
                for (int i = 0; i < allPossibleNextPieces.size(); i++)
                {
                    Piece[][] nextPieces = allPossibleNextPieces.get(i);
                    Place nextRedBossPlace = getBossPlace(nextPieces, Part.Red);
                    if (isSafe(nextPieces, Part.Black, nextRedBossPlace))
                    {
                        return Red_To_Continue;
                    }
                }
                return Red_Be_Stalemate;
            }
        }
    }

    /**
     * 根据传入的State枚举类型判断游戏是否已结束
     * @param state 游戏状态
     * @return 游戏是否已结束
     */
    public static boolean isOver(State state){
        return state == Red_Be_Checkmate || state == Black_Be_Checkmate ||
               state == Red_Be_Stalemate || state == Black_Be_Stalemate ||
               state == Draw || state == Red_Surrender || state == Black_Surrender;
    }

    public static boolean isWin(Part part, State state){
        return switch (part) {
            case Red -> state == Black_Be_Checkmate || state == Black_Be_Stalemate ||
                    state == Black_Surrender;
            case Black -> state == Red_Be_Checkmate || state == Red_Be_Stalemate ||
                    state == Red_Surrender;
        };
    }
}
