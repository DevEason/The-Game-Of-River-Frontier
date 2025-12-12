package com.chess.Game.AI;

import com.chess.Game.GameRecord.Move;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;


/**
 * 用于共享搜索的数据
 */
public class BlackBoard
{
    private final AtomicInteger bestValue = new AtomicInteger(ParallelAlphaBeta.getNegInf());
    private final AtomicReference<Move> bestMove = new AtomicReference<>(Move.NULL_MOVE);

    //getter:
    public int getBestValue()
    {
        return this.bestValue.get();
    }
    public Move getBestMove()
    {
        if (this.bestMove.get() == Move.NULL_MOVE)
        {
            return Move.NULL_MOVE;
        }
        return this.bestMove.get();
    }

    /**
     * 更新最佳数据
     * @param value 估值
     * @param move 走法
     * return void
     */
    public void updateBest(int value, Move move)
    {
        while (true)
        {
            int curentBestValue = this.bestValue.get();
            if (value > curentBestValue)
            {
                if (this.bestValue.compareAndSet(curentBestValue, value))
                {
                    this.bestMove.set(move);
                    break;
                }
            } else
            {
                break;
            }
        }
    }

    /**
     * 重置全局的共享数据
     * return void
     */
    public void reset()
    {
        this.bestValue.set(ParallelAlphaBeta.getNegInf());
        this.bestMove.set(Move.NULL_MOVE);
    }
}
