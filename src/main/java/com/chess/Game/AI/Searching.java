package com.chess.Game.AI;

import com.chess.Game.GameRecord.GameRecord;
import com.chess.Game.GameRecord.Move;
import com.chess.Game.GameRecord.State;
import com.chess.Game.Model.Part;
import com.chess.Game.Model.Piece;

import java.util.concurrent.Callable;

public class Searching implements Callable<SearchResult>
{
    private final Piece[][] pieces;
    private final Move move;
    private final int depth;
    private final Part rootPart;
    private final GameRecord gameRecord;
    private final BlackBoard blackBoard;
    private final SearchResultTable searchResultTable;

    public Searching(Piece[][] pieces, Move move, int depth, Part rootPart, GameRecord gameRecord, BlackBoard blackBoard, SearchResultTable searchResultTable)
    {
        this.pieces = pieces;
        this.move = move;
        this.depth = depth;
        this.rootPart = rootPart;
        this.gameRecord = gameRecord;
        this.blackBoard = blackBoard;
        this.searchResultTable = searchResultTable;
    }

    /**
     * 执行搜索
     * @return 搜索结果
     */
    public SearchResult call() throws Exception
    {
        try
        {
            // 设置安全边
            int safeMargin;
            if (depth >= 6)
            {
                safeMargin = 800;
            } else
            {
                safeMargin = 1400;
            }
            // 设置初始值
            int currentBestValue = blackBoard.getBestValue();
            int alpha;
            int beta;
            if (currentBestValue <= ParallelAlphaBeta.getNegInf() + 1000)
            {
                alpha = ParallelAlphaBeta.getNegInf() + 1;
                beta = ParallelAlphaBeta.getPosInf() - 1;
            } else
            {
                alpha = currentBestValue;
                beta = alpha + safeMargin;
            }
            // 搜索
            Piece[][] nextPieces = Move.getNextPieces(pieces, move);
            GameRecord nextRecord = gameRecord.clone();
            State nextState = State.checkState(nextPieces, rootPart, nextRecord);
            nextRecord.listOfState.add(nextState);
            int value = ParallelAlphaBeta.alphaBeta(nextPieces, depth - 1, alpha, beta, Part.getOpposite(rootPart), rootPart, nextRecord, false, blackBoard, searchResultTable);
            //评估结果
            if (value >= beta)
            {
                int newAlpha = alpha;
                int newBeta = beta + safeMargin;
                value = ParallelAlphaBeta.alphaBeta(nextPieces, depth - 1, newAlpha, newBeta, Part.getOpposite(rootPart), rootPart, nextRecord, false, blackBoard, searchResultTable);
            } else if (value <= alpha)
            {
                int newAlpha = alpha - safeMargin;
                int newBeta = beta;
                value = ParallelAlphaBeta.alphaBeta(nextPieces, depth - 1, newAlpha, newBeta, Part.getOpposite(rootPart), rootPart, nextRecord, false, blackBoard, searchResultTable);
            }
            if (value > currentBestValue)
            {
                blackBoard.updateBest(value, move);
            }
            return new SearchResult(value, move);
        } catch (Exception e)
        {
            return new SearchResult(ParallelAlphaBeta.getNegInf(), move);
        }
    }
}

/**
 * 搜索结果
 */
class SearchResult
{
    public final int value;
    public final Move move;

    public SearchResult(int value, Move move)
    {
        this.value = value;
        this.move = move;
    }
}
