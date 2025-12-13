package com.chess.Game.Audio;

public enum SoundType
{
    //BGM:
    LOGIN("login.wav", 30),
    CENTRAL_HALL("central_hall.wav", 30),
    GAME_START("start.wav", 20),
    HISTORY0("history0.wav", 20),
    HISTORY1("history1.wav", 27),
    LAN("lan.wav", 30),

    //棋子操作
    PIECE_SELSECT("select.wav", 50),
    PIECE_MOVE("move.wav", 50),
    PIECE_CAPTURE1("capture1.wav", 50),
    PIECE_CAPTURE2("capture2.wav", 50),
    PIECE_CAPTURE3("capture3.wav", 50),
    PIECE_CAPTURE4("capture4.wav", 50),
    PIECE_CAPTURE5("capture5.wav",50),
    PIECE_CAPTURE6("capture6.wav", 50),
    PIECE_CAPTURE7("capture7.wav", 50),
    PIECE_CAPTURE8("capture8.wav", 50),
    PIECE_CAPTURE9("capture9.wav", 50),
    PIECE_CAPTURE10("capture10.wav", 50),
    PIECE_CAPTURE11("capture11.wav", 50),
    PIECE_CAPTURE12("capture12.wav", 50),
    PIECE_CAPTURE13("capture13.wav", 50),
    PIECE_CAPTURE14("capture14.wav", 50),
    PIECE_CAPTURE15("capture15.wav", 50),
    PIECE_CAPTURE16("capture16.wav", 50),
    PIECE_CAPTURE17("capture17.wav", 50),
    PIECE_CAPTURE18("capture18.wav", 50),
    PIECE_CAPTURE19("capture19.wav", 50),
    CHECK("check.wav", 35),

    //游戏状态
    GAME_WIN("win.wav", 30),
    GAME_LOSE("lose.wav", 30),
    GAME_DRAW("draw.wav", 30),

    //其他
    REGRET("regret.wav", 40),
    INVALID("invalid.wav", 25);

    private final String filename;
    private final int volume;

    //构造方法
    SoundType(String filename, int volume)
    {
        this.filename = filename;
        this.volume = volume;
    }

    //获取文件名
    public String getFilename()
    {
        return filename;
    }
    //获取音量
    public int getVolume()
    {
        return volume;
    }
}
