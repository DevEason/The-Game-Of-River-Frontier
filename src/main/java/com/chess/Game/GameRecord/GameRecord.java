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
    public String webOpponentName;
    public double webOpponentLevel;
    public Part myPart;
    public int gameID;
    public LocalDateTime startTime;
    public GameTimeOfTwoSides gameTimeOfTwoSides;
    public GameMode gameMode;
    public int aiDepth;
    public int displayStep = -1;

    public List<Move> listOfMove;
    public List<Piece[][]> listOfPieces;
    public List<Part> listOfPart;
    public List<State> listOfState;
    public int Red_Be_CheckedNumber;
    public int Black_Be_CheckedNumber;

    public GameRecord()
    {
        this.listOfState = new ArrayList<>();
        this.listOfPieces = new ArrayList<>();
        this.listOfPart = new ArrayList<>();
        this.listOfMove = new ArrayList<>();
        this.Red_Be_CheckedNumber = 0;
        this.Black_Be_CheckedNumber = 0;
    }

    public GameRecord(String gameName, int gameID, LocalDateTime startTime, GameTimeOfTwoSides gameTimeOfTwoSides, GameMode gameMode, int aiDepth) {
        this.gameName = gameName;
        this.gameID = gameID;
        this.startTime = startTime;
        this.gameTimeOfTwoSides = gameTimeOfTwoSides;
        this.gameMode = gameMode;
        this.aiDepth = aiDepth;

        this.listOfMove = new ArrayList<>();
        this.listOfPieces = new ArrayList<>();
        this.listOfPart = new ArrayList<>();
        this.listOfState = new ArrayList<>();
        this.Red_Be_CheckedNumber = 0;
        this.Black_Be_CheckedNumber = 0;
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
        listOfPieces.add(Move.getNextPieces(currentPieces, move));
    }

    @Override
    public String toString(){
        GameRecord gameRecord = Data.data.listOfGameRecord.get(GameService.currentGameIndex);
        return String.format(
                """
                ===
                currentGameName: %s
                currentGameID: %d
                totalGameNumbers: %d
                startTime: %s
                GameMode: %s
                aiDepth: %d
                listOfMove: %s
                listOfPart: %s
                listOfState: %s\s
                """,
                //"listOfPieces: \n%s\n",
                gameRecord.gameName,
                gameRecord.gameID,
                Data.data.listOfGameRecord.size(),
                gameRecord.startTime.toLocalDate() + " " +
                        gameRecord.startTime.toLocalTime().withNano(0).toString(),
                gameRecord.gameMode,
                gameRecord.aiDepth,
                gameRecord.listOfMove,
                gameRecord.listOfPart,
                gameRecord.listOfState
                //gameRecord.listOfPieces == null ? "[]" : listOfPiecesToString(gameRecord.listOfPieces)
                );
    }

    public static String listOfPiecesToString(List<Piece[][]> pieces) {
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

    public static String PiecesToString(Piece[][] pieces){
        StringBuilder sb = new StringBuilder();
        for (Piece[] row : pieces) {
            for (Piece piece : row) {
                sb.append(String.format("%-16s", piece == Piece.Null_Piece ? "____" : piece.name()));
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    /**
     * 克隆一个GameRecord
     * @return 克隆后的GameRecord
     */
    public GameRecord clone()
    {
        GameRecord clone = new GameRecord(gameName, gameID, startTime, gameTimeOfTwoSides, gameMode, aiDepth);
        clone.listOfMove = new ArrayList<>(listOfMove);
        clone.listOfPart = new ArrayList<>(listOfPart);
        clone.listOfState = new ArrayList<>(listOfState);
        clone.listOfPieces = new ArrayList<>(listOfPieces);
        clone.Red_Be_CheckedNumber = Red_Be_CheckedNumber;
        clone.Black_Be_CheckedNumber = Black_Be_CheckedNumber;
        clone.displayStep = displayStep;
        return clone;
    }

}