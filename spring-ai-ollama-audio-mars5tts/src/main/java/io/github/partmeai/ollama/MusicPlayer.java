package io.github.partmeai.ollama;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;

/**
 * 提供在本机播放音频文件的示例。
 *
 * <p>从本地音频文件读取并播放内容，测试入口可直接运行以观察合成结果的播放效果。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-06-28
 */
public class MusicPlayer {

    /**
     * 运行本类提供的命令行演示。
     *
     * @param args 传给应用入口的命令行参数
     */
    public static void main(String[] args) {
        playMusic("path_to_your_music_file.wav");
    }

    /**
     * 播放指定音乐文件。
     *
     * @param stream 是否要求上游以流式响应返回
     */
    public static void playMusic(InputStream stream) {
        try (Clip clip = AudioSystem.getClip()) {
            try (AudioInputStream inputStream = AudioSystem.getAudioInputStream(stream)) {
                clip.open(inputStream);
                clip.start();
                // 等待音乐播放完成
                while (clip.isRunning()) {
                    Thread.sleep(100);
                }
                // 释放资源
                clip.close();
            }
        } catch (IOException | InterruptedException | LineUnavailableException | UnsupportedAudioFileException e) {
            e.printStackTrace();
        }
    }

    /**
     * 播放指定音乐文件。
     *
     * @param url 请求或资源的访问地址
     */
    public static void playMusic(URL url) {
        try (Clip clip = AudioSystem.getClip()) {
            try (AudioInputStream inputStream = AudioSystem.getAudioInputStream(url)) {
                clip.open(inputStream);
                clip.start();
                // 等待音乐播放完成
                while (clip.isRunning()) {
                    Thread.sleep(100);
                }

                // 释放资源
                clip.close();
            }
        } catch (IOException | InterruptedException | LineUnavailableException | UnsupportedAudioFileException e) {
            e.printStackTrace();
        }
    }

    /**
     * 播放指定音乐文件。
     *
     * @param musicFilePath 需要播放的音频文件路径
     */
    public static void playMusic(String musicFilePath) {
        try (Clip clip = AudioSystem.getClip()) {
            try (AudioInputStream inputStream = AudioSystem.getAudioInputStream(new File(musicFilePath))) {
                clip.open(inputStream);
                clip.start();
                // 等待音乐播放完成
                while (clip.isRunning()) {
                    Thread.sleep(100);
                }

                // 释放资源
                clip.close();
            }
        } catch (IOException | InterruptedException | LineUnavailableException | UnsupportedAudioFileException e) {
            e.printStackTrace();
        }
    }

}
