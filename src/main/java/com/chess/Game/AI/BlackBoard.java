package com.chess.Game.AI;

import com.chess.Game.GameRecord.Move;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;


/**
 * 用于共享搜索的数据
 */
public class BlackBoard
{
    private volatile int bestValue = ParallelAlphaBeta.getNegInf();
    private volatile Move bestMove = Move.NULL_MOVE;

    //getter:
    public int getBestValue()
    {
        return this.bestValue;
    }
    public Move getBestMove()
    {
        return this.bestMove;
    }

    /**
     * 更新最佳数据
     * @param value 估值
     * @param move 走法
     * return void
     */
    public void updateBest(int value, Move move)
    {
        if (value > bestValue)
        {
            synchronized (this)
            {
                if (value > bestValue)
                {
                    bestValue = value;
                    bestMove = move;
                }
            }

        }
    }

    /**
     * 重置全局的共享数据
     * return void
     */
    public void reset()
    {
        bestValue = ParallelAlphaBeta.getNegInf();
        bestMove = Move.NULL_MOVE;
    }
}
