package com.chess.Game.Audio;

import com.chess.Game.GameRecord.State;
import com.chess.Game.Model.Part;

import java.io.File;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ChessSound
{
    //单例实例：全局应该只有一个音频播放实例
    private static ChessSound instance = new ChessSound();
    private static final String soundDirectory = "src/main/resources/Sound/";
    private static boolean enabled = true;
    private static ExecutorService soundExecutor;

    private ChessSound()
    {
        //创建2个线程
        soundExecutor = Executors.newFixedThreadPool(2);
        //检查音效目录是否存在
        File soundDir = new File(soundDirectory);
        if (!soundDir.exists() || !soundDir.isDirectory())
        {
            System.err.println("找不到" + soundDir + "目录");
            enabled = false;
        }
    }

    /**
     * 获取单例实例
     */
    public static ChessSound getInstance()
    {
//        if (instance == null)
//        {
//            synchronized (ChessSound.class)
//            {
//                if (instance == null)
//                {
//                    instance = new ChessSound();
//                }
//            }
//        }
        return instance;
    }

    /**
     * 播放指定类型的音频
     * @param type 音频类型
     * @return void
     */
    public static void playSound(SoundType type)
    {
        if (!enabled)
        {
            return;
        }
        soundExecutor.submit
                (() ->
                {
                    String filePath = soundDirectory + type.getFilename();
                    AudioLoader.loadAndPlay(filePath);
                });
    }

    /**
     * 播放游戏状态音效
     * @param state 状态
     * @param part 本方
     * @return void
     */
    public void playStateSound(State state, Part part)
    {
        switch (state)
        {
            case Red_Be_Checked:
            case Black_Be_Checked:
            {
                playSound(SoundType.CHECK);
                break;
            }
            case Red_Be_Checkmate:
            {
                if (part == Part.Red)
                {
                    playSound(SoundType.GAME_LOSE);
                } else
                {
                    playSound(SoundType.GAME_WIN);
                }
                break;
            }
            case Black_Be_Checkmate:
            {
                if (part == Part.Black)
                {
                    playSound(SoundType.GAME_LOSE);
                } else
                {
                    playSound(SoundType.GAME_WIN);
                }
                break;
            }
            case Red_Be_Stalemate:
            case Black_Be_Stalemate:
            case Draw:
            {
                playSound(SoundType.GAME_DRAW);
                break;
            }
            default:
                break;
        }
    }
}
