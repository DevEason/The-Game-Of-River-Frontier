package com.chess.Game.Audio;

public enum SoundType
{
    //棋子操作
    PIECE_SELSECT("select.wav"),
    PIECE_MOVE("move.wav"),
    PIECE_CAPTURE("capture.mp3"),
    CHECK("check.wav"),

    //游戏状态
    GAME_START("start.wav"),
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
