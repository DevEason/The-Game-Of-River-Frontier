package com.chess.Game.Audio;

import javax.sound.sampled.*;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class AudioLoader
{
    private static final Map<String, Clip> clipMap = new ConcurrentHashMap<> ();
    private static final String SOUND_DIRECTORY = "/Sound/";


    /**
     * 预加载所有音频文件
     * @return void
     */
    public static void preloadAudio()
    {
        for (SoundType type : SoundType.values())
        {
            String filePath = SOUND_DIRECTORY + type.getFilename();
            int volume = type.getVolume();
            try
            {
                InputStream audioFile = AudioLoader.class.getResourceAsStream(filePath);
                if (audioFile == null)
                {
                    System.err.println("在" + filePath + "找不到对应音频文件");
                    continue;
                }
                //确保上次已经全部释放
                Clip oldClip = clipMap.get(filePath);
                if (oldClip != null)
                {
                    oldClip.stop();
                    oldClip.close();
                    clipMap.remove(filePath);
                }

                try (BufferedInputStream bis = new BufferedInputStream(audioFile);
                     AudioInputStream audioStream = AudioSystem.getAudioInputStream(bis)) {

                    AudioFormat src = audioStream.getFormat();
                    AudioFormat decoded = new AudioFormat(
                            AudioFormat.Encoding.PCM_SIGNED,
                            src.getSampleRate(),
                            16,
                            src.getChannels(),
                            src.getChannels() * 2,
                            src.getSampleRate(),
                            false
                    );
                    try (AudioInputStream decodedStream = AudioSystem.getAudioInputStream(decoded, audioStream)) {
                        DataLine.Info info = new DataLine.Info(Clip.class, decoded);
                        Clip clip = (Clip) AudioSystem.getLine(info);
                        clip.open(decodedStream);
                        setVolume(clip, volume);
                        clipMap.put(filePath, clip);
                        System.out.println("预加载音频：" + filePath);
                    }
                }
            }
            catch (Exception e)
            {
                System.err.println("加载音频文件时出错：" + filePath);
            }
        }
    }

    /**
     * 设置音频音量
     * @param clip 要设置的音频
     * @param volume 音量
     * @return void
     */
    public static void setVolume(Clip clip, int volume)
    {
        if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN))
        {
            FloatControl volumeControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            float minVolume = volumeControl.getMinimum();
            float maxVolume = volumeControl.getMaximum();
            if (volume <= 0)
            {
                volumeControl.setValue(minVolume);
            } else if (volume >= 100)
            {
                volumeControl.setValue(maxVolume);
            } else
            {
                float dB = 20f * (float) Math.log10(Math.max(0.0001f, volume / 100.0f));
                dB = Math.max(minVolume, Math.min(maxVolume, dB));
                volumeControl.setValue(dB);
            }
        }
    }

    /**
     * 加载并播放音频文件
     * @param filePath 音频路径
     * @param loop 是否循环播放
     * @return void
     */
    public static void loadAndPlay(String filePath, boolean loop)
    {
        try
        {
            Clip clip = clipMap.get(filePath);
            //检查是否预加载
            if (clip == null)
            {
                System.err.println("音频未预加载：" + filePath);
                return;
            }
            //从头开始
            clip.stop();
            clip.setFramePosition(0);
            if (loop)
            {
                clip.loop(Clip.LOOP_CONTINUOUSLY);
                System.out.println("音频文件已循环播放...");
            } else
            {
                clip.start();
                System.out.println("音频文件已成功播放！");
            }
        }
        catch (Exception e)
        {
            System.err.println("音频播放出错：" + e.getMessage());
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
                System.out.println("音频文件已关闭：" + filePath);
            }
        } catch (Exception e)
        {
            System.err.println("关闭音频文件错误：" + e.getMessage());
        }
    }

    /**
     * 释放所有音频文件
     * @return void
     */
    public static void releaseAllAudio()
    {
        for (Clip clip : clipMap.values())
        {
            clip.stop();
            clip.close();
            System.out.println("音频文件已释放：" + clip);
        }
        clipMap.clear();
        System.out.println("所有音频文件已释放！");
    }
}