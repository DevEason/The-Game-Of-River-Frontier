package com.chess.Game.AI;

import com.chess.Game.GameRecord.GameRecord;
import com.chess.Game.GameRecord.Move;
import com.chess.Game.GameRecord.State;
import com.chess.Game.Model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static com.chess.Game.GameRecord.State.getRestPieces;

/**
 * <b>Discription:</b>多核优化后的α-β剪枝算法（核心）
 * <p>
 * <br> AI核心算法：Min-Max算法，采用α-β剪枝算法和多核优化以提升搜索效率
 * <br> MIN-MAX算法：根据depth进行梯度搜索，遍历所有可能的走法，得到每种走法的估值，返回估值最高的走法
 * <br> α-β剪枝算法：剪枝算法，在搜索过程中，如果某节点的估值比已有数据好，则剪枝，不再搜索该节点下的所有子节点
 * <br> 多核优化：根据具体电脑的配置，进行并行搜索以提升效率（有条件）
 * <br> warning：并行搜索的实现本质是和α-β剪枝算法相冲突的，因此创建了blackboard类以存储共享数据
 * </p>
 * <br> 组成：包括最主要search方法，及search调用的对于不同情况的进行的搜索模式的方法
 * </p>
 * <p>
 * <b>Created in:</b>2025/12/7
 * </p>
 * @author LWAN
 */
public class ParallelAlphaBeta
{
    //参数
    private static final int POS_INF = 20_000_000;
    private static final int NEG_INF = -POS_INF;
    private static final int WARMUP_MOVES = 1;
    private static final int TIME_OUT = 15;
    //配置线程
    private static final int THREADS_NUM = Runtime.getRuntime().availableProcessors();
    private static final ExecutorService executor = Executors.newFixedThreadPool(THREADS_NUM);
    //配置共享数据
    private static final BlackBoard blackBoard = new BlackBoard();
    private static final SearchResultTable searchResultTable = new SearchResultTable();

    public static int getPosInf()
    {
        return POS_INF;
    }
    public static int getNegInf()
    {
        return NEG_INF;
    }

    /**
     * 并行搜索得到最佳走法
     * @param pieces 棋盘
     * @param currentPart 当前方
     * @param depth 搜索深度
     * @param gameRecord 棋局记录
     * @return 最佳走法
     */
    public static Move search(Piece[][] pieces, Part currentPart, int depth, GameRecord gameRecord)
    {
        //根据棋盘情况自动设置搜索深度
        depth = autoSetDepth(pieces, depth);
        // 构造根节点所有走法
        List<Move> rootMoves = new ArrayList<>();
        for (int x = 0; x < pieces.length; x++)
        {
            for (int y = 0; y < pieces[x].length; y++)
            {
                Piece piece = pieces[x][y];
                if (piece != Piece.Null_Piece && piece.part == currentPart)
                {
                    Piece selectedPiece = piece;
                    List<Place> validPlaces = selectedPiece.role.rule.findAllValidPlace(pieces, currentPart, Place.of(x, y));
                    for (Place to : validPlaces)
                    {
                        rootMoves.add(new Move(pieces, Place.of(x, y), to));
                    }
                }
            }
        }
        //无路可走
        if (rootMoves.isEmpty())
        {
            return Move.NULL_MOVE;
        }
        // 将blackBoard和searchResultTable重置
        blackBoard.reset();
        searchResultTable.clearTable();
        // 先按启发式排序：将第一步估值高的走法放在前面，提高后续剪枝的概率
        sortMoves(rootMoves, pieces, currentPart);
        // 热身搜索：得到最初的nb步的最佳值以便于后续共享
        Move warmUpBest = warmUpSearch(pieces, rootMoves, depth, currentPart, gameRecord);
        // 根据走法数和配置选择顺序或并行（并行仅在根节点）
        Move bestMove = Move.NULL_MOVE;
        int remaining = rootMoves.size() - Math.min(WARMUP_MOVES, rootMoves.size());
        if (remaining == 0)
        {
            bestMove = blackBoard.getBestMove();
            if (bestMove == null || bestMove == Move.NULL_MOVE)
            {
                return rootMoves.get(0);
            }
            return bestMove;
        }
        // 若剩余走法很少或者电脑只有一个处理器则顺序搜索，否则根节点并行搜索
        if (remaining < 4 || Runtime.getRuntime().availableProcessors() <= 1)
        {
            bestMove = sequentialSearch(pieces, rootMoves, depth, currentPart, gameRecord);
        }
        else
        {
            bestMove = parallelSearch(pieces, rootMoves, depth, currentPart, gameRecord);
        }
        if (bestMove == null || bestMove == Move.NULL_MOVE)
        {
            return rootMoves.get(0);
        }
        return bestMove;
    }

    /**
     * 热身搜索
     * @param pieces 棋盘
     * @param moves 所有走法
     * @param depth 搜索深度
     * @param rootPart 根方
     * @param gameRecord 历史记录
     * @return 热身搜索的最佳走法
     */
    private static Move warmUpSearch(Piece[][] pieces, List<Move> moves, int depth, Part rootPart, GameRecord gameRecord)
    {
        //初始化参数
        int bestValue = NEG_INF;
        Move bestMove = Move.NULL_MOVE;
        int searchNum = Math.min(WARMUP_MOVES, moves.size());
        //对热身走法进行估值
        for (int i = 0; i < searchNum; i++)
        {
            Move move = moves.get(i);
            Piece[][] nextPieces = Move.getNextPieces(pieces, move);
            GameRecord nextRecord = gameRecord.clone();
            nextRecord.recordPosition(nextPieces, rootPart);
            int value = alphaBeta(nextPieces, depth - 1, NEG_INF, POS_INF, Part.getOpposite(rootPart), rootPart, nextRecord, blackBoard, searchResultTable);
            if (value > bestValue)
            {
                bestValue = value;
                bestMove = move;
            }
        }
        //上传至共享数据
        blackBoard.updateBest(bestValue, bestMove);
        return bestMove;
    }

    /**
     * 顺序搜索剩余走法
     * @param pieces 棋盘
     * @param moves 所有走法
     * @param depth 搜索深度
     * @param rootPart 根方
     * @param gameRecord 历史记录
     * @return 顺序搜索最佳走法
     */
    private static Move sequentialSearch(Piece[][] pieces, List<Move> moves, int depth, Part rootPart, GameRecord gameRecord)
    {
        //初始化参数
        int start = Math.min(WARMUP_MOVES, moves.size());
        int bestValue = blackBoard.getBestValue();
        Move bestMove = blackBoard.getBestMove();
        //顺序对剩余走法估值
        for (int i = start; i < moves.size(); i++)
        {
            Move move = moves.get(i);
            Piece[][] nextPieces = Move.getNextPieces(pieces, move);
            GameRecord nextRecord = gameRecord.clone();
            nextRecord.recordPosition(nextPieces, rootPart);
            int value = alphaBeta(nextPieces, depth - 1, bestValue, POS_INF, Part.getOpposite(rootPart), rootPart, nextRecord, blackBoard, searchResultTable);
            if (value > bestValue)
            {
                bestValue = value;
                bestMove = move;
                blackBoard.updateBest(bestValue, bestMove);
            }
        }
        if (bestMove == null)
        {
            return Move.NULL_MOVE;
        }
        return bestMove;
    }

    /**
     * 并行搜索
     * @param pieces 棋盘
     * @param moves 所有走法
     * @param depth 搜索深度
     * @param rootPart 根方
     * @param gameRecord 历史记录
     * @return 并行搜索的最佳走法
     */
    private static Move parallelSearch(Piece[][] pieces, List<Move> moves, int depth, Part rootPart, GameRecord gameRecord)
    {
        //初始化参数
        List<Searching> tasks = new ArrayList<>();
        int start = Math.min(WARMUP_MOVES, moves.size());
        int remaimingMoves = moves.size() - start;
        if (remaimingMoves < 4)
        {
            return sequentialSearch(pieces, moves, depth, rootPart, gameRecord);
        }
        //创建所有搜索任务
        for (int i = start; i < moves.size(); i++)
        {
            Move selectedMove = moves.get(i);
            tasks.add(new Searching(pieces, selectedMove, depth, rootPart, gameRecord, blackBoard, searchResultTable));
        }
        //启动所有任务给不同线程
        List<Future<SearchResult>> futures = new ArrayList<>();
        for (Searching task : tasks)
        {
            futures.add(executor.submit(task));
        }
        int bestValue = blackBoard.getBestValue();
        Move bestMove = blackBoard.getBestMove();
        //等待所有任务完成
        for (Future<SearchResult> future : futures)
        {
            try
            {
                //等待15秒获得结果（超出15秒则取消任务）
                SearchResult result = future.get(TIME_OUT, TimeUnit.SECONDS);
                if (result.value > bestValue)
                {
                    bestValue = result.value;
                    bestMove = result.move;
                }
            } catch (TimeoutException e)
            {
                future.cancel(true);
                System.err.println("搜索超时");
                e.printStackTrace();
            } catch (Exception e)
            {
                //忽略异常
            }
        }
        return bestMove;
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
     * @return 估值
     */
    public static int alphaBeta(Piece[][] pieces, int depth, int alpha, int beta, Part currentPart, Part rootPart, GameRecord gameRecord, BlackBoard blackBoard, SearchResultTable searchResultTable)
    {
        return alphaBeta(pieces, depth, alpha, beta, currentPart, rootPart, gameRecord, blackBoard, searchResultTable, 0L);
    }

    private static int alphaBeta(Piece[][] pieces, int depth, int alpha, int beta, Part currentPart, Part rootPart, GameRecord gameRecord, BlackBoard blackBoard, SearchResultTable searchResultTable, long historyHash)
    {
        boolean maximizing = (currentPart == rootPart);
        State state = gameRecord.listOfState.getLast();
        //判断是否是搜索边界
        if (depth == 0 || State.isOver(state))
        {
            return evaluate(pieces, rootPart, state);
        }
        // 重复局面依赖走子历史，搜索表不能仅以当前棋盘作为键。
        long hash = Long.rotateLeft(historyHash, 17) ^ getHash(pieces, currentPart);
        SearchResultTableEntry entry = searchResultTable.getEntry(hash, depth, alpha, beta);
        if (entry != null)
        {
            return entry.value;
        }
        //获得所有可走棋
        List<Move> allNextMoves = getAllNextMoves(pieces, currentPart);
        // 始终以当前 currentPart 视角最大化
        if (currentPart == rootPart)
        {
            int globalBestValue = blackBoard.getBestValue();
            if (globalBestValue > alpha)
            {
                alpha = globalBestValue;
            }
        }

        int bestValue;
        Move bestMove = Move.NULL_MOVE;

        int alpha0 = alpha;
        int beta0 = beta;

        //判断是进行最大值搜索还是最小值搜索
        if (maximizing)
        {
            bestValue = NEG_INF;
            for (Move move : allNextMoves)
            {
                Piece[][] nextPieces = Move.getNextPieces(pieces, move);
                GameRecord nextRecord = gameRecord.clone();
                nextRecord.recordPosition(nextPieces, currentPart);
                int childValue = alphaBeta(nextPieces, depth - 1, alpha, beta, Part.getOpposite(currentPart), rootPart, nextRecord, blackBoard, searchResultTable, hash);
                if (childValue > bestValue)
                {
                    bestValue = childValue;
                    bestMove = move;
                }
                if (childValue > alpha)
                {
                    alpha = childValue;
                }
                if (alpha >= beta) break;
            }
        } else
        {
            bestValue = POS_INF;
            for (Move move : allNextMoves)
            {
                Piece[][] nextPieces = Move.getNextPieces(pieces, move);
                GameRecord nextRecord = gameRecord.clone();
                nextRecord.recordPosition(nextPieces, currentPart);
                int childValue = alphaBeta(nextPieces, depth - 1, alpha, beta, Part.getOpposite(currentPart), rootPart, nextRecord, blackBoard, searchResultTable, hash);
                if (childValue < bestValue)
                {
                    bestValue = childValue;
                    bestMove = move;
                }
                if (childValue < beta)
                {
                    beta = childValue;
                }
                if (alpha >= beta) break;
            }
        }
        //确认搜索结果的类型
        int type;
        //如果搜索结果小于alpha0则说明是上界，如果搜索结果大于beta则说明是下界
        if (bestValue <= alpha0)
        {
            type = SearchResultTableEntry.UPPER;
        } else if (bestValue >= beta0)
        {
            type = SearchResultTableEntry.LOWER;
        } else
        {
            type = SearchResultTableEntry.EXACT;
        }

        searchResultTable.addEntry(hash, depth, bestValue, type, bestMove);
        return bestValue;
    }

    /**
     * 计算哈希值
     * @param pieces 棋盘
     * @currentpart 当前方
     * @return 哈希值
     */
    private static long getHash(Piece[][] pieces, Part currentpart)
    {
        long result = 17;
        for (int x = 0; x < pieces.length; x++)
        {
            for (int y = 0; y < pieces[x].length; y++)
            {
                Piece selectedPiece = pieces[x][y];
                if (selectedPiece.name != null)
                {
                    int pieceCode = selectedPiece.role.ordinal() * 2 + selectedPiece.part.ordinal();
                    int positionCode = x * pieces[x].length + y;
                    result = result * 31 + pieceCode * 100 + positionCode;
                }
            }
        }
        result = result * 31 + currentpart.ordinal();
        return result;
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
     * @return 排序后的走法列表
     */
    private static List<Move> sortMoves(List<Move> moves, Piece[][] pieces, Part rootPart)
    {
        moves.sort
                (
                        (move1, move2) ->
                        {
                            int score1 = scoreMove(pieces, move1, rootPart);
                            int score2 = scoreMove(pieces, move2, rootPart);
                            return Integer.compare(score2, score1);
                        }
                );
        return moves;
    }

    /**
     *
     */
    private static int scoreMove(Piece[][] pieces, Move move, Part rootPart)
    {
        int score = 0;
        //命中优先
        Piece[][] nextPieces = Move.getNextPieces(pieces, move);
        long hash = getHash(nextPieces, Part.getOpposite(rootPart));
        SearchResultTableEntry entry = searchResultTable.getEntry(hash, 0, NEG_INF, POS_INF);
        if (entry != null && entry.bestMove.equals(move))
        {
            score += 300;
        }
        //吃子优先
        Piece capturedPiece = pieces[move.to.x][move.to.y];
        if (capturedPiece != Piece.Null_Piece)
        {
            score += 200 + capturedPiece.value.getValue(move.to) / 10;
        }
        //将军优先
        State state = State.checkState(nextPieces, rootPart, new GameRecord());
        if ((state == State.Red_Be_Checkmate && rootPart == Part.Red)||
            (state == State.Black_Be_Checkmate && rootPart == Part.Black))
        {
            score += 100;
        }
        return score;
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
            case Red_Loses_By_Perpetual_Check:
                if (rootPart == Part.Red)
                {
                    return NEG_INF + 1;
                }
                if (rootPart == Part.Black)
                {
                    return POS_INF - 1;
                }
                break;
            case Black_Be_Checkmate:
            case Black_Loses_By_Perpetual_Check:
                if (rootPart == Part.Black)
                {
                    return NEG_INF + 1;
                }
                if (rootPart == Part.Red)
                {
                    return POS_INF - 1;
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
    private static int autoSetDepth(Piece[][] pieces, int  depth)
    {
        int piecesNum = getRestPieces(pieces).size();
        if (piecesNum > 20)
        {
            if (depth >= 2)
            {
                return 2;
            } else
            {
                return depth;
            }
        } else if (piecesNum <= 4)
        {
            return depth = depth + 2;
        } else if (piecesNum <= 8)
        {
            return depth = depth + 1;
        } else if (depth > 3)
        {
            return 3;
        }
        return depth;
    }

    /**
     * 关闭线程池
     * return void
     */
    public static void shutdown()
    {
        executor.shutdown();
        try
        {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS))
            {
                executor.shutdownNow();
            }
        } catch (InterruptedException e)
        {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    static
    {
        Runtime.getRuntime().addShutdownHook(new Thread(ParallelAlphaBeta::shutdown));
    }
}
