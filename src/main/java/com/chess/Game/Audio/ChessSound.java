package com.chess.Game.Audio;

import com.chess.Game.Data;
import com.chess.Game.GameRecord.State;
import com.chess.Game.Model.Part;

import java.io.File;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ChessSound
{
    //单例实例：全局应该只有一个音频播放实例
    private static final ChessSound instance = new ChessSound();//要改为调节的音量
    private static final String soundDirectory = "src/main/resources/Sound/";
    private static boolean enabled = true;

    private static ExecutorService soundExecutor;

    private ChessSound()
    {
        //创建线程
        soundExecutor = Executors.newFixedThreadPool(1);
        //检查音效目录是否存在
        File soundDir = new File(soundDirectory);
        if (!soundDir.exists() || !soundDir.isDirectory())
        {
            System.err.println("找不到" + soundDir + "目录");
            enabled = false;
        }
    }

    /**
     * 播放指定类型的音频
     * @param type 音频类型
     * @param loop 是否循环播放
     * @return void
     */
    public static void playSound(SoundType type, boolean loop)
    {
        if (!enabled)
        {
            return;
        }
        soundExecutor.submit
                (() ->
                {
                    String filePath = soundDirectory + type.getFilename();
                    AudioLoader.loadAndPlay(filePath, loop);
                });
    }

    /**
     * 播放吃子音效
     * @return void
     */
    public static void playCaptureSound()
    {
        Random rand = new Random();
        int index = rand.nextInt(19) + 1;

        switch (index)
        {
            case 1: playSound(SoundType.PIECE_CAPTURE1, false);
            break;
            case 2: playSound(SoundType.PIECE_CAPTURE2, false);
            break;
            case 3: playSound(SoundType.PIECE_CAPTURE3, false);
            break;
            case 4: playSound(SoundType.PIECE_CAPTURE4, false);
            break;
            case 5: playSound(SoundType.PIECE_CAPTURE5, false);
            break;
            case 6: playSound(SoundType.PIECE_CAPTURE6, false);
            break;
            case 7: playSound(SoundType.PIECE_CAPTURE7, false);
            break;
            case 8: playSound(SoundType.PIECE_CAPTURE8, false);
            break;
            case 9: playSound(SoundType.PIECE_CAPTURE9, false);
            break;
            case 10: playSound(SoundType.PIECE_CAPTURE10, false);
            break;
            case 11: playSound(SoundType.PIECE_CAPTURE11, false);
            break;
            case 12: playSound(SoundType.PIECE_CAPTURE12, false);
            break;
            case 13: playSound(SoundType.PIECE_CAPTURE13, false);
            break;
            case 14: playSound(SoundType.PIECE_CAPTURE14, false);
            break;
            case 15: playSound(SoundType.PIECE_CAPTURE15, false);
            break;
            case 16: playSound(SoundType.PIECE_CAPTURE16, false);
            break;
            case 17: playSound(SoundType.PIECE_CAPTURE17, false);
            break;
            case 18: playSound(SoundType.PIECE_CAPTURE18, false);
            break;
            case 19: playSound(SoundType.PIECE_CAPTURE19, false);
            break;
        }
    }

    /**
     * 播放游戏状态音效
     * @param state 状态
     * @param part 本方
     * @return void
     */
    public static void playStateSound(State state, Part part)
    {
        switch (state)
        {
            case Red_Be_Checked:
            case Black_Be_Checked:
            {
                playSound(SoundType.CHECK, false);
                break;
            }
            case Red_Be_Checkmate:
            {
                if (part == Part.Red)
                {
                    playSound(SoundType.GAME_LOSE, true);
                } else
                {
                    playSound(SoundType.GAME_WIN, true);
                }
                break;
            }
            case Black_Be_Checkmate:
            {
                if (part == Part.Black)
                {
                    playSound(SoundType.GAME_LOSE, true);
                } else
                {
                    playSound(SoundType.GAME_WIN, true);
                }
                break;
            }
            case Red_Be_Stalemate:
            case Black_Be_Stalemate:
            case Draw:
            {
                playSound(SoundType.GAME_DRAW, false);
                break;
            }
            default:
                break;
        }
    }

    /**
     * 播放历史音效
     * @return void
     */
    public static void playHistorySound()
    {
        switch (Data.AccountInfo.historySoundIndex)
        {
            case 0:
                playSound(SoundType.HISTORY0, true);
                break;
            case 1:
                playSound(SoundType.HISTORY1, true);
                break;
        }
    }

    /**
     * 停止指定类型的音频
     * @param type 音频类型
     * @return void
     */
    public static void stopSound(SoundType type)
    {
        if (!enabled)
        {
            return;
        }
        soundExecutor.submit
                (() ->
                {
                    String filePath = soundDirectory + type.getFilename();
                    AudioLoader.closeAudio(filePath);
                });
    }

    /**
     * 停止状态音频
     * @return void
     */
    public static void stopStateSound()
    {
        stopSound(SoundType.CHECK);
        stopSound(SoundType.GAME_WIN);
        stopSound(SoundType.GAME_LOSE);
        stopSound(SoundType.GAME_DRAW);
    }

    /**
     * 停止历史音频
     * @return void
     */
    public static void stopHistorySound()
    {
        stopSound(SoundType.HISTORY0);
        stopSound(SoundType.HISTORY1);
    }
}
