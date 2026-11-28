package com.chess.Game;

import com.chess.Game.GameRecord.GameMode;
import com.chess.Game.GameRecord.GameRecord;
import com.chess.Game.GameRecord.State;
import com.chess.Game.Model.Part;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 1. 当前用户所有数据都存储在Data,
 *<p> 一个用户有且仅有一个Data对象，它是唯一存储在本地的文件
 *<p> 2. {@code Data}有且仅有{@code Info}[账户与全局设置]和
 *<p> {@code List<GameRecord>}[所有棋局的记录]
 *<p> 3. {@code Data}由DataManager来实现保存和加载
 * @author LWAN
 */
public class Data implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /*
    data对象是当前用户的所有数据
    data对象设为公开且静态以后，可以在任何地方通过Data.data进行读写
    Data类内部设置了许多静态内部类，可以把归属于Data的各个类都写到这里面，
    使逻辑更清晰
    直接Data.data.listOfGameRecord读写listOfGameRecord
    直接Data.Data.accountInfo读写accountInfo
    */
    public static Data data = new Data();

    //所有棋局记录
    public List<GameRecord> listOfGameRecord = new ArrayList<>();
    //账户&全局设置
    public AccountInfo accountInfo = new AccountInfo();


    /**<pre>
    *AccountInfo原来可以直接设置为Data的静态内部类
    *使用静态内部类，表示：
    *这个类逻辑上「从属于」外部类（归类管理、API 整理）,
    *但在运行时，它不依赖外部类实例。
    *在 AccountInfo 声明为 public static class AccountInfo 的情况下，
    *它在语义上归属于 Data，但行为上更像是一个普通的顶级类，只是被放进了 Data 这个命名空间里而已。
    *同理，AccountInfo内部的所有属性也都能设置为AccountInfo的静态内部类
    *所以通过套娃，AccountInfo软件包所有内容就直接被合并到了Data类里面，可以删去这个软件包了，非常完美！
    */
    public static class AccountInfo implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        public User user = new User();
        public Skin skin = Skin.Photo; //枚举类已经包含对象，不用也无法创建对象
        public LAN lan = new LAN();

        public boolean saveUnstartedGame = true;
        public boolean canMoveWhenDraw = true;

        public int defaultAIDepth = 4;
        public int buttonAlpha = 130;
        public int sliderAlpha = 200;

        public int defaultVolume = 30;
        public static int historySoundIndex;

        public int winAI = 0;
        public int drawAI = 0;
        public int loseAI = 0;
        public int notOverAI = 0;
        public int winOnline = 0;
        public int drawOnline = 0;
        public int loseOnline = 0;
        public double level;

        /**
         * 游戏皮肤
         */
        public enum Skin {
            Wooden_Background,
            Grid_Background,
            Classic,
            Photo
        }

        /**
         * Local Area Network局域网配置
         */
        public static class LAN implements Serializable {
            @Serial
            private static final long serialVersionUID = 1L;

            public String opponentIP = "";
        }

        public static class User implements Serializable {
            @Serial
            private static final long serialVersionUID = 1L;

            public String userName;
            // 保留字段名以读取旧存档。新版保存时此字段为空。
            private String password;
            private PasswordHash passwordHash;
            public int level = 0;  //(已弃用)

            public boolean matchesPassword(String input) {
                if (input == null) return false;
                return passwordHash != null ? passwordHash.matches(input) : input.equals(password);
            }

            boolean hasHashedPassword() {
                return passwordHash != null && password == null;
            }

            public User withPassword(String newPassword) {
                User updated = new User();
                updated.userName = userName;
                updated.level = level;
                updated.passwordHash = PasswordHash.create(newPassword);
                return updated;
            }
        }
    }

    public static int getGameNum(GameMode gameMode){
        int num = 0;
        List<GameRecord> list = data.listOfGameRecord;
        if(list.isEmpty()) return 0;
        for(GameRecord gameRecord : list){
            if(gameRecord.gameMode == gameMode) num ++;
        }
        return num;
    }

    public static void updateChessLevel(){
        double result = 0;
        for(GameRecord gameRecord : data.listOfGameRecord){
            if(gameRecord.myPart != null){
                if (gameRecord.gameMode == GameMode.playWithAI &&
                        State.isWin(gameRecord.myPart, gameRecord.listOfState.getLast())) {
                    result += gameRecord.aiDepth * 0.2;
                } else if (gameRecord.gameMode == GameMode.playOnWebsite &&
                        State.isWin(gameRecord.myPart, gameRecord.listOfState.getLast())) {
                    result += gameRecord.webOpponentLevel * 0.5 + 0.5;
                }
            }
        }
        data.accountInfo.level = result;
    }

    public static void updateGameResult(){
        int winOnline = 0, loseOnline = 0, drawOnline = 0;
        int winAI = 0, loseAI = 0, drawAI = 0, notOverAI = 0;
        for(GameRecord gameRecord : data.listOfGameRecord){
            Part myPart = gameRecord.myPart;
            State lastState = gameRecord.listOfState.getLast();
            boolean isWin = false, isOver = State.isOver(lastState);
            if(myPart != null) isWin = State.isWin(myPart, lastState);
            if(gameRecord.gameMode == GameMode.playOnWebsite){
                winOnline += isOver && isWin ? 1 : 0;
                loseOnline += isOver && !isWin && lastState != State.Draw ? 1 : 0;
                drawOnline += lastState == State.Draw ? 1 : 0;
            }else if(gameRecord.gameMode == GameMode.playWithAI){
                winAI += isOver && isWin ? 1 : 0;
                loseAI += isOver && !isWin && lastState != State.Draw ? 1 : 0;
                drawAI += lastState == State.Draw ? 1 : 0;
                notOverAI += isOver ? 0 : 1;
            }
        }
        data.accountInfo.winOnline = winOnline;
        data.accountInfo.loseOnline = loseOnline;
        data.accountInfo.drawOnline = drawOnline;
        data.accountInfo.winAI = winAI;
        data.accountInfo.loseAI = loseAI;
        data.accountInfo.drawAI = drawAI;
        data.accountInfo.notOverAI = notOverAI;
    }
}
