package com.chess.Game.Audio;

import javax.sound.sampled.*;
import java.io.File;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class AudioLoader
{
    private static final Map<String, Clip> clipMap = new ConcurrentHashMap<> ();
    /**
     * 加载并播放音频文件
     * @param filePath 音频路径
     * @param loop 是否循环播放
     * @param volume 音量
     * @return void
     */
    public static void loadAndPlay(String filePath, boolean loop, int volume)
    {
        try
        {
            // 创建音频文件并确认文件存在
            File audioFile = new File(filePath);
            if (!audioFile.exists())
            {
                System.err.println("在" + filePath + "找不到对应音频文件");
                return;
            } else
            {
                System.out.println("正在加载音频文件...");
            }
            Clip existingClip = clipMap.get(filePath);
            if (existingClip != null)
            {
                try
                {
                    existingClip.stop();
                    existingClip.close();
                } catch (Exception ignored){}
                clipMap.remove(filePath);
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
            //设置音量
            FloatControl volumeControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            if (volume == 0)
            {
                volumeControl.setValue(0);
            } else
            {
                float dB = 20f * (float) Math.log10(volume / 100.0f);
                volumeControl.setValue(dB);
            }
            clipMap.put(filePath, clip);
            if (loop)
            {
                //循环播放
                clip.loop(Clip.LOOP_CONTINUOUSLY);
                System.out.println("音频正在循环播放...");
            } else
            {
                //播放一次且播放完毕后自动关闭资源
                clip.start();
                System.out.println("音频播放成功！");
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
                        finally
                        {
                            clipMap.remove(filePath);
                        }
                    });
                cleanUpThread.setDaemon(true);
                cleanUpThread.start();
            }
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
        try
        {
            Clip clip = clipMap.get(filePath);
            if (clip != null)
            {
                clip.stop();
                clip.close();
                clipMap.remove(filePath);
                System.out.println("音频文件已关闭：" + filePath);
            } else
            {
                System.err.println("没有找到正在播放的音乐：" + filePath);
            }
        } catch (Exception e)
        {
            System.err.println("关闭音频文件错误：" + e.getMessage());
        }
    }
}