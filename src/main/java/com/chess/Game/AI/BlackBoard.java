package com.chess.Game.AI;

import com.chess.Game.GameRecord.Move;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/**
 * <b>Discrption: </b>用于共享搜索的数据
 * <p>
 * <br>顾名思义，一块大家都能看到的黑板，黑板上有最佳数据
 * </p>
 * <p>
 * <br>在搜索中，多个线程会将自己分支最好的数据与已有最好数据进行对比
 * <br>如果本分支的数据比BlackBoard上的数据好，就更改共享数据为最好的数据，因此需要使用原子类进行数据操作
 * <br>用这种方式，可以及时进行多核优化（多线程的计算）时，依然可以利用α-β剪枝算法的剪枝功能提高效率
 * <br>且可以保证数据一致性，不会出现数据不一致的情况
 * </p>
 * <p>
 * <b>Created at:</b> 2025/12/5
 * </p>
 * @author LWAN
 */

public class BlackBoard
{
    // 原子数据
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
     * @return void
     */
    public void updateBest(int value, Move move)
    {
        // 循环更新数据
        while (true)
        {
            // 已有数据
            int curentBestValue = this.bestValue.get();
            // 如果新数据比已有数据好
            if (value > curentBestValue)
            {
                // 若相同则说明有别的线程抢先更新了数据，需再次确认新数据是否比已有数据好
                if (this.bestValue.compareAndSet(curentBestValue, value))
                {
                    this.bestMove.set(move);
                    break;
                }
            }
            // 已有数据比新数据好
            else
            {
                break;
            }
        }
    }

    /**
     * 重置全局的共享数据
     * @return void
     */
    public void reset()
    {
        this.bestValue.set(ParallelAlphaBeta.getNegInf());
        this.bestMove.set(Move.NULL_MOVE);
    }
}