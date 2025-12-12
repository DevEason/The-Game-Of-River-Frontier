package com.chess.Game.Audio;

public enum SoundType
{
    //BGM:
    LOGIN("login.wav"),
    CENTRAL_HALL("central_hall.wav"),
    GAME_START("start.wav"),
    HISTORY("history.wav"),
    LAN("lan.wav"),

    //棋子操作
    PIECE_SELSECT("select.wav"),
    PIECE_MOVE("move.wav"),
    PIECE_CAPTURE1("capture1.wav"),
    PIECE_CAPTURE2("capture2.wav"),
    PIECE_CAPTURE3("capture3.wav"),
    PIECE_CAPTURE4("capture4.wav"),
    PIECE_CAPTURE5("capture5.wav"),
    PIECE_CAPTURE6("capture6.wav"),
    PIECE_CAPTURE7("capture7.wav"),
    PIECE_CAPTURE8("capture8.wav"),
    PIECE_CAPTURE9("capture9.wav"),
    PIECE_CAPTURE10("capture10.wav"),
    PIECE_CAPTURE11("capture11.wav"),
    PIECE_CAPTURE12("capture12.wav"),
    PIECE_CAPTURE13("capture13.wav"),
    PIECE_CAPTURE14("capture14.wav"),
    PIECE_CAPTURE15("capture15.wav"),
    PIECE_CAPTURE16("capture16.wav"),
    PIECE_CAPTURE17("capture17.wav"),
    PIECE_CAPTURE18("capture18.wav"),
    PIECE_CAPTURE19("capture19.wav"),
    CHECK("check.wav"),

    //游戏状态
    GAME_WIN("win.wav"),
    GAME_LOSE("lose.wav"),
    GAME_DRAW("draw.wav"),

    //其他
    REGRET("regret.wav"),
    INVALID("invalid.wav");

    private final String filename;

    //构造方法
    SoundType(String filename)
    {
        this.filename = filename;
    }

    //获取文件名
    public String getFilename()
    {
        return filename;
    }
}
