package io.github.partmeai.ollama.util;


import javazoom.jl.decoder.JavaLayerException;
import javazoom.jl.player.Player;

import javax.sound.sampled.*;
import java.io.BufferedInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * 把合成结果交给本地音频设备播放。
 *
 * <p>利用本模块的音频样例检查语音处理过程，便于确认输入参数和音频输出能对应起来。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-07-03
 */
public class AudioPlayer {

    /**
     * 读取并播放指定的 MP3 音频。
     *
     * @param fileName 文件名称
     */
    public static void playMP3(String fileName) {
        try (FileInputStream fis = new FileInputStream(fileName)) {
            Player player = new Player(fis);
            player.play();
            System.out.println("Playing " + fileName);
        } catch (IOException | JavaLayerException e) {
            System.out.println("Error playing " + fileName + ": " + e.getMessage());
        }
    }

    /**
     * 读取并播放指定的 MP3 音频。
     *
     * @param stream 是否要求上游以流式响应返回
     */
    public static void playMP3(InputStream stream) {
        try (InputStream fis = stream) {
            Player player = new Player(fis);
            player.play();
        } catch (IOException | JavaLayerException e) {
            System.out.println("Error ：" + e.getMessage());
        }
    }


    /**
     * 读取并播放指定的 WAV 音频。
     *
     * @param wavStream 待读取的 WAV 音频流
     */
    public static void playWav(InputStream wavStream) {
        try {
            Clip clip = AudioSystem.getClip();
            AudioFormat format = clip.getFormat();
            DataLine.Info info = new DataLine.Info(Clip.class, format);
            // Wrap the InputStream in a BufferedInputStream
            try (BufferedInputStream bufferedStream = new BufferedInputStream(wavStream);
                 AudioInputStream ais = AudioSystem.getAudioInputStream(bufferedStream)) {

                bufferedStream.mark(wavStream.available());

                clip = (Clip) AudioSystem.getLine(info);
                clip.open(ais);

                clip.start();
                Thread.sleep(clip.getMicrosecondLength() / 1808);
                clip.drain();
                clip.stop();
            } finally {
                clip.close();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
