package com.chess.Game.Audio;

import com.chess.Game.Data;

import javax.sound.sampled.*;
import java.io.File;

public class AudioLoader
{
    /**
     * 加载并播放音频文件
     * @param filePath 音频路径
     * @return void
     */
    public static void loadAndPlay(String filePath)
    {
        try
        {
            // 创建音频文件并确认文件存在
            File audioFile = new File(filePath);
            if (!audioFile.exists())
            {
                System.err.println("在" + filePath + "找不到对应音频文件");
                return;
            }
            //加载音频
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(audioFile);
            AudioFormat audioFormat = audioStream.getFormat();
            //确保使用兼容的PCM格式
            AudioFormat decodedFormat = new AudioFormat
                    (
                            AudioFormat.Encoding.PCM_SIGNED,
                            audioFormat.getSampleRate(),
                            16,
                            audioFormat.getChannels(),
                            audioFormat.getChannels() * 2,
                            audioFormat.getSampleRate(),
                            false
                    );
            AudioInputStream decodedStream = AudioSystem.getAudioInputStream(decodedFormat, audioStream);
            //创建Clip
            DataLine.Info info = new DataLine.Info(Clip.class, decodedFormat);
            Clip clip = (Clip) AudioSystem.getLine(info);
            clip.open(decodedStream);
            //播放音频
            clip.start();
            //播放完毕后自动关闭资源
            Thread cleanUpThread = new Thread
                    (() ->
                    {
                        try
                        {
                            Thread.sleep((long)(clip.getMicrosecondLength() / 1000));
                            clip.close();
                            decodedStream.close();
                            audioStream.close();
                        } catch (Exception e)
                        {
                            // 忽略异常
                        }
                    });
            cleanUpThread.setDaemon(true);
            cleanUpThread.start();
        } catch (Exception e)
        {
            System.err.println("音频播放错误：" + e.getMessage());
        }
    }

    /**
     * 关闭音频文件
     * @param filePath 音频文件路径
     * @return void
     */
    public static void closeAudio(String filePath)
    {

    }
}