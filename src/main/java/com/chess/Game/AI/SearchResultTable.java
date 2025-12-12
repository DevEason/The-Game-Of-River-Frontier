package com.chess.Game.AI;

import com.chess.Game.GameRecord.Move;

import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class SearchResultTable
{
    //搜索结果表大小为1048576
    private static final int TABLE_SIZE = 1 << 20;
    //锁数量为16
    private static final int LOCKS_NUM = 64;
    private final SearchResultTableEntry[] table = new SearchResultTableEntry[TABLE_SIZE];
    private final ReadWriteLock[] locks = new ReadWriteLock[LOCKS_NUM];

    //构造方法
    public SearchResultTable()
    {
        for (int i = 0; i < LOCKS_NUM; i++)
        {
            locks[i] = new ReentrantReadWriteLock();
        }
    }

    /**
     * 获取搜索结果表条目
     * @param hash 棋盘哈希值
     * @param depth 搜索深度
     * @param alpha 当前节点的alpha值
     * @param beta 当前节点的beta值
     * @return 搜索结果表条目
     */
    public SearchResultTableEntry getEntry(long hash, int depth, int alpha, int beta)
    {
        int index = (int) (hash & (TABLE_SIZE - 1));
        int lockIndex = index % LOCKS_NUM;
        locks[lockIndex].readLock().lock();
        try
        {
            SearchResultTableEntry entry = table[index];
            if (entry != null && entry.hash == hash)
            {
                if (entry.depth >= depth)
                {
                    switch (entry.type)
                    {
                        case SearchResultTableEntry.EXACT:
                        {
                            return entry;
                        }
                        case SearchResultTableEntry.LOWER:
                        {
                            if (entry.value >= beta)
                            {
                                return entry;
                            }
                            break;
                        }
                        case SearchResultTableEntry.UPPER:
                        {
                            if (entry.value <= alpha)
                            {
                                return entry;
                            }
                            break;
                        }
                    }
                }
            }
            return null;
        } finally
        {
            locks[lockIndex].readLock().unlock();
        }
    }

    /**
     * 添加搜索结果表条目
     * @param hash 棋盘哈希值
     * @param depth 搜索深度
     * @param value 估值
     * @param type 搜索结果类型
     * @param bestMove 添加条目的最佳走法
     */
    public void addEntry(long hash, int depth, int value, int type, Move bestMove)
    {
        int index = (int) (hash & (TABLE_SIZE - 1));
        int lockIndex = index % LOCKS_NUM;
        locks[lockIndex].writeLock().lock();
        try
        {
            SearchResultTableEntry existedEntry = table[index];
            if (existedEntry == null || existedEntry.depth <= depth)
            {
                table[index] = new SearchResultTableEntry(hash, depth, value, type, bestMove);
            }
        } finally
        {
            locks[lockIndex].writeLock().unlock();
        }
    }

    /**
     * 清空搜索结果表
     * @return void
     */
    public void clearTable()
    {
        for (int i = 0; i < LOCKS_NUM; i++)
        {
            locks[i].writeLock().lock();
        }
        try {
            {
                for (int i = 0; i < TABLE_SIZE; i++)
                {
                    table[i] = null;
                }
            }
        } finally
        {
            for (int i = LOCKS_NUM - 1; i >= 0; i--)
            {
                locks[i].writeLock().unlock();
            }
        }
    }
}


/**
 * 搜索结果表中的条目
 */
class SearchResultTableEntry
{
    //搜索结果类型
    public static final int EXACT = 0;
    public static final int LOWER = 1;
    public static final int UPPER = 2;
    //搜索结构相关属性
    public long hash;
    public int depth;
    public int value;
    public int type;
    public Move bestMove;

    public SearchResultTableEntry(long hash, int depth, int value, int type, Move bestMove)
    {
        this.hash = hash;
        this.depth = depth;
        this.value = value;
        this.type = type;
        this.bestMove = bestMove;
    }
}
