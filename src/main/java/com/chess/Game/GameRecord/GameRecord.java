package com.chess.Game.GameRecord;

import com.chess.Game.Data;
import com.chess.Game.Model.Part;
import com.chess.Game.Model.Piece;
import com.chess.UI.service.GameService;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
/**
 * 1. {@code GameRecord}是当前棋局所有数据的统一记录，
 * <p> 记录当场棋局的所有琐碎信息
 * <p> 2.{@code GameRecord}在创建棋局时会被new出来，
 * <p>存储到{@code Data}里的{@code List<GameRecord>}中
 * <p>3. {@code List<GameRecode>}与{@code AccountInfo}平级，
 * <p> 二者共同存储在{@code Data}里
 * <p>4. {@code GameRecord}内容：
 * <p>包括但不限于游戏启动时间、游戏模式、双方用时、是否结束、结局、AI搜索深度、走子行为清单
 * @author LWAN
 */
public class GameRecord implements Serializable
{
    @Serial
    private static final long serialVersionUID = 1L;

    public String gameName;
    public int gameID;
    public LocalDateTime startTime;
    public GameTimeOfTwoSides gameTimeOfTwoSides;
    public GameMode gameMode;
    public int aiDepth;

    public List<Move> listOfMove;
    public List<Piece[][]> listOfNewPieces;
    public List<Part> listOfPart;
    public List<State> listOfState;

    public GameRecord(String gameName, int gameID, LocalDateTime startTime, GameTimeOfTwoSides gameTimeOfTwoSides, GameMode gameMode, int aiDepth) {
        this.gameName = gameName;
        this.gameID = gameID;
        this.startTime = startTime;
        this.gameTimeOfTwoSides = gameTimeOfTwoSides;
        this.gameMode = gameMode;
        this.aiDepth = aiDepth;

        this.listOfMove = new ArrayList<>();
        this.listOfNewPieces = new ArrayList<>();
        this.listOfPart = new ArrayList<>();
        this.listOfState = new ArrayList<>();
    }

    //功能较小，可以弃用
    /**
     * 添加一次走子行为
     * @param currentPieces
     * @param move
     */
    public void addMove(Piece[][] currentPieces, Move move)
    {
        listOfMove.add(move);
        listOfNewPieces.add(Move.getNextPieces(currentPieces, move));
    }

    /**
     * 判断
     */


    @Override
    public String toString(){
        GameRecord gameRecord = Data.data.listOfGameRecord.get(GameService.currentGameIndex);
        return String.format(
                "currentGameName: %s\n" +
                "currentGameID: %d\n" +
                "totalGameNumbers: %d\n" +
                "startTime: %s\n" +
                "GameMode: %s\n" +
                "aiDepth: %d\n" +
                "listOfMove: %s\n" +
                "listOfPart: %s\n" +
                "listOfState: %s \n" +
                "listOfNewPieces: \n%s\n",
                gameRecord.gameName,
                gameRecord.gameID,
                Data.data.listOfGameRecord.size(),
                gameRecord.startTime,
                gameRecord.gameMode,
                gameRecord.aiDepth,
                gameRecord.listOfMove,
                gameRecord.listOfPart,
                gameRecord.listOfState,
                gameRecord.listOfNewPieces == null ? "[]" : listOfNewPiecesToString(gameRecord.listOfNewPieces)
                );
    }

    public String listOfNewPiecesToString(List<Piece[][]> pieces) {
        StringBuilder sb = new StringBuilder();
        int index = 0;
        for (Piece[][] board : pieces) {
            sb.append("Step ").append(index++).append(":\n");
            for (Piece[] row : board) {
                for (Piece piece : row) {
                    sb.append(String.format("%-16s", piece == Piece.Null_Piece ? "____" : piece.name()));
                }
                sb.append("\n");
            }
            sb.append("\n");
        }
        return sb.toString();
    }

}