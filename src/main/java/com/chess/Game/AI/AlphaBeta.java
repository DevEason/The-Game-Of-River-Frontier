package com.chess.Game.AI;

import com.chess.Game.GameRecord.GameRecord;
import com.chess.Game.GameRecord.Move;
import com.chess.Game.GameRecord.State;
import com.chess.Game.Model.Part;
import com.chess.Game.Model.Piece;
import com.chess.Game.Model.Place;
import com.chess.Game.Model.Role;

import java.util.ArrayList;
import java.util.List;
/**
 * @author LWAN
 */
public class AlphaBeta
{
    private static final int POS_INF = 1_000_000;
    private static final int NEG_INF = -POS_INF;

    /**
     * @param pieces 棋盘
     * @param part 当前方
     * @param depth 搜索深度
     * @return 最佳走法
     */
    public static Move search(Piece[][] pieces, Part part, int depth, GameRecord gameRecord)
    {
        Part previousPart = Part.getOpposite(part);
        int alpha = NEG_INF;
        int beta = POS_INF;
        Move best = Move.NULL_MOVE;
        List<Move> moves = generateMoves(pieces, part);
        for (Move m : moves) {
            Piece[][] next = Move.getNextPieces(pieces, m);
            int score = alphaBeta(next, depth - 1, alpha, beta, Part.getOpposite(part), part, gameRecord);
            if (score > alpha) {
                alpha = score;
                best = m;
            }
        }
        return best;
    }

    /**
     * @param pieces 棋盘
     * @param depth 搜索深度
     * @param alpha 剪枝阈值
     * @param beta 剪枝阈值
     * @param currentPart 当前方
     * @param previousPart 前方
     * @return 估值
     */
    private static int alphaBeta(Piece[][] pieces, int depth, int alpha, int beta, Part currentPart, Part previousPart, GameRecord gameRecord)
    {
        State state = State.checkState(pieces, previousPart, gameRecord);
        if (depth == 0 || State.isOver(state))
        {
            return evaluate(pieces, currentPart, state);
        }
        List<Move> moves = generateMoves(pieces, currentPart);
        if (moves.isEmpty())
        {
            // 无子可走
            return evaluate(pieces, currentPart, state);
        }
        boolean maximizing = true; // 始终以当前 currentPart 视角最大化
        if (maximizing)
        {
            int value = NEG_INF;
            for (Move m : moves)
            {
                Piece[][] next = Move.getNextPieces(pieces, m);
                int child = alphaBeta(next, depth - 1, alpha, beta, Part.getOpposite(currentPart), currentPart, gameRecord);
                value = Math.max(value, child);
                alpha = Math.max(alpha, value);
                if (alpha >= beta) break;
            }
            return value;
        } else
        {
            int value = POS_INF;
            for (Move m : moves)
            {
                Piece[][] next = Move.getNextPieces(pieces, m);
                int child = alphaBeta(next, depth - 1, alpha, beta, Part.getOpposite(currentPart), currentPart, gameRecord);
                value = Math.min(value, child);
                beta = Math.min(beta, value);
                if (alpha >= beta) break;
            }
            return value;
        }
    }

    /**
     * @param pieces 棋盘
     * @param part 当前方
     * @return 所有可走棋
     */
    private static List<Move> generateMoves(Piece[][] pieces, Part part)
    {
        List<Move> result = new ArrayList<>();
        for (int x = 0; x < pieces.length; x++)
        {
            for (int y = 0; y < pieces[x].length; y++)
            {
                Piece p = pieces[x][y];
                if (p.part == part)
                {
                    List<Place> toList = p.role.rule.findAllValidPlace(pieces, part, Place.of(x, y));
                    for (Place to : toList)
                    {
                        result.add(new Move(pieces, Place.of(x, y), to));
                    }
                }
            }
        }
        return result;
    }

    /**
     * @param pieces 棋盘
     * @param activePart 当前方
     * @param state 状态
     * @return 估值
     */
    private static int evaluate(Piece[][] pieces, Part activePart, State state)
    {
        // 终局极值
        switch (state)
        {
            case Red_Be_Checkmate:
                if (activePart == Part.Red) return NEG_INF;
                if (activePart == Part.Black) return POS_INF;
                break;
            case Black_Be_Checkmate:
                if (activePart == Part.Black) return NEG_INF;
                if (activePart == Part.Red) return POS_INF;
                break;
            case Red_Be_Stalemate:
                if (activePart == Part.Red) return NEG_INF / 10;
                if (activePart == Part.Black) return POS_INF / 10;
                break;
            case Black_Be_Stalemate:
                if (activePart == Part.Black) return NEG_INF / 10;
                if (activePart == Part.Red) return POS_INF / 10;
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
                Piece pc = pieces[x][y];
                if (pc == Piece.Null_Piece)
                {
                    continue;
                }
                Role role = pc.role;
            }
        }
        // 简单加权：被将军的小惩罚 / 将军对方的小奖励
        if (state == State.Red_Be_Checked && activePart == Part.Red) score -= 50;
        if (state == State.Black_Be_Checked && activePart == Part.Black) score -= 50;
        if (state == State.Red_Be_Checked && activePart == Part.Black) score += 50;
        if (state == State.Black_Be_Checked && activePart == Part.Red) score += 50;
        return score;
    }
}
