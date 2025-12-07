package com.chess.Game.AI;

import com.chess.Game.GameRecord.GameRecord;
import com.chess.Game.GameRecord.Move;
import com.chess.Game.GameRecord.State;
import com.chess.Game.Model.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static com.chess.Game.GameRecord.State.getRestPieces;

/**
 * @author LWAN
 */
public class AlphaBeta
{
    private static final int POS_INF = 1_000_000;
    private static final int NEG_INF = -POS_INF;

    /**
     * 得到最佳走法
     * @param pieces 棋盘
     * @param currentpart 当前方
     * @param depth 搜索深度
     * @return 最佳走法
     */
    public static Move search(Piece[][] pieces, Part currentpart, int depth, GameRecord gameRecord)
    {
        Part rootPart = currentpart;
        int alpha = NEG_INF;
        int beta = POS_INF;
        Move best = Move.NULL_MOVE;
        List<Move> allNextMoves = getAllNextMoves(pieces, currentpart);
        if (depth > 2)
        {
            allNextMoves = sortMoves(allNextMoves, pieces, rootPart, gameRecord);
        }
        for (Move move : allNextMoves)
        {
            Piece[][] nextPieces = Move.getNextPieces(pieces, move);
            int value = alphaBeta(nextPieces, depth - 1, alpha, beta, Part.getOpposite(currentpart), rootPart, gameRecord, false);
            if (value > alpha)
            {
                alpha = value;
                best = move;
            }
        }
        return best;
    }

    /**
     * 获得每种走法相对于根方的估值（算法核心）
     * @param pieces 棋盘
     * @param depth 搜索深度
     * @param alpha 剪枝阈值
     * @param beta 剪枝阈值
     * @param currentPart 当前走棋方方
     * @param rootPart 根方
     * @param gameRecord 历史记录
     * @param maximizing 当前是否应该计算最大值
     * @return 估值
     */
    private static int alphaBeta(Piece[][] pieces, int depth, int alpha, int beta, Part currentPart, Part rootPart, GameRecord gameRecord, boolean maximizing)
    {
        Part previousPart = Part.getOpposite(currentPart);
        State state = State.checkState(pieces, previousPart, gameRecord);
        //判断是否是搜索边界
        if (depth == 0 || State.isOver(state))
        {
            return evaluate(pieces, rootPart, state);
        }
        List<Move> allNextMoves = getAllNextMoves(pieces, currentPart);
        // 始终以当前 currentPart 视角最大化
        if (maximizing)
        {
            int value = NEG_INF;
            for (Move move : allNextMoves)
            {
                Piece[][] nextPieces = Move.getNextPieces(pieces, move);
                int child = alphaBeta(nextPieces, depth - 1, alpha, beta, Part.getOpposite(currentPart), rootPart, gameRecord, false);
                value = Math.max(value, child);
                alpha = Math.max(alpha, value);
                if (alpha >= beta) break;
            }
            return value;
        } else
        {
            int value = POS_INF;
            for (Move move : allNextMoves)
            {
                Piece[][] nextPieces = Move.getNextPieces(pieces, move);
                int child = alphaBeta(nextPieces, depth - 1, alpha, beta, Part.getOpposite(currentPart), rootPart, gameRecord, true);
                value = Math.min(value, child);
                beta = Math.min(beta, value);
                if (alpha >= beta) break;
            }
            return value;
        }
    }

    /**
     * 获得所有可走棋
     * @param pieces 棋盘
     * @param currentpart 当前方
     * @return 所有可走棋
     */
    private static List<Move> getAllNextMoves(Piece[][] pieces, Part currentpart)
    {
        List<Move> result = new ArrayList<>();
        for (int x = 0; x < pieces.length; x++)
        {
            for (int y = 0; y < pieces[x].length; y++)
            {
                Piece selectedPiece = pieces[x][y];
                if (selectedPiece.name != null && selectedPiece.part == currentpart)
                {
                    List<Place> allValidPlace = selectedPiece.role.rule.findAllValidPlace(pieces, currentpart, Place.of(x, y));
                    for (Place to : allValidPlace)
                    {
                        result.add(new Move(pieces, Place.of(x, y), to));
                    }
                }
            }
        }
        return result;
    }

    /**
     * 对所有可能的走法进行初步排序，以提升剪枝效率
     * @param moves 所有可能的走法
     * @param pieces 棋盘
     * @param rootPart 根方
     * @param gameRecord 历史记录
     * @return 排序后的走法列表
     */
    private static List<Move> sortMoves(List<Move> moves, Piece[][] pieces, Part rootPart, GameRecord gameRecord)
    {
        moves.sort
                (new Comparator<Move>()
                {
                    public int compare(Move move1, Move move2)
                    {
                        Piece[][] nextPieces1 = Move.getNextPieces(pieces, move1);
                        State state1 = State.checkState(nextPieces1, rootPart, gameRecord);
                        Piece[][] nextPieces2 = Move.getNextPieces(pieces, move2);
                        State state2 = State.checkState(nextPieces2, rootPart, gameRecord);
                        int value1 = evaluate(nextPieces1, rootPart, state1);
                        int value2 = evaluate(nextPieces2, rootPart, state2);
                        if (value1 > value2)
                        {
                            return -1;
                        }
                        if (value1 < value2)
                        {
                            return 1;
                        }
                        return 0;
                    }
                });
        return moves;
    }

    /**
     * 获得我方的净得分
     * @param pieces 棋盘
     * @param rootPart 我方
     * @param state 状态
     * @return 我方净得分
     */
    private static int evaluate(Piece[][] pieces, Part rootPart, State state)
    {
        // 判断是否是终局
        switch (state)
        {
            case Red_Be_Checkmate:
                if (rootPart == Part.Red)
                {
                    return NEG_INF;
                }
                if (rootPart == Part.Black)
                {
                    return POS_INF;
                }
                break;
            case Black_Be_Checkmate:
                if (rootPart == Part.Black)
                {
                    return NEG_INF;
                }
                if (rootPart == Part.Red)
                {
                    return POS_INF;
                }
                break;
            case Red_Be_Stalemate:
                if (rootPart == Part.Red)
                {
                    return NEG_INF / 10;
                }
                if (rootPart == Part.Black)
                {
                    return POS_INF / 10;
                }
                break;
            case Black_Be_Stalemate:
                if (rootPart == Part.Black)
                {
                    return NEG_INF / 10;
                }
                if (rootPart == Part.Red)
                {
                    return POS_INF / 10;
                }
                break;
            case Draw:
                return 0;
            default:
                // 继续局面，正常估值
                break;
        }
        int score = 0;
        for (int x = 0; x < pieces.length; x++)
        {
            for (int y = 0; y < pieces[x].length; y++)
            {
                Piece selectedPiece = pieces[x][y];
                if (selectedPiece == Piece.Null_Piece)
                {
                    continue;
                }
                Role role = selectedPiece.role;
                int value = selectedPiece.value.getValue(Place.of(x, y));
                if (selectedPiece.part == rootPart)
                {
                    score += value;
                } else
                {
                    score -= value;
                }
            }
        }
        // 简单加权：被将军的小惩罚 / 将军对方的小奖励
        if (state == State.Red_Be_Checked && rootPart == Part.Red)
        {
            score -= 50;
        }
        if (state == State.Black_Be_Checked && rootPart == Part.Black)
        {
            score -= 50;
        }
        if (state == State.Red_Be_Checked && rootPart == Part.Black)
        {
            score += 50;
        }
        if (state == State.Black_Be_Checked && rootPart == Part.Red)
        {
            score += 50;
        }
        return score;
    }

    /**
     * 自动设置搜索深度
     * @param pieces 棋盘
     * @return 搜索深度
     */
    private static int autoSetDepth(Piece[][] pieces)
    {
        int piecesNum = getRestPieces(pieces).size();
        if (piecesNum > 20)
        {
            return 2;
        } else if (piecesNum <= 4)
        {
            return 8;
        } else if (piecesNum <= 8)
        {
            return 6;
        }
        return 4;
    }
}
