package io.github.partmeai.ollama;

import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.exec.CommandLine;
import org.apache.commons.exec.DefaultExecutor;
import org.apache.commons.exec.ExecuteException;
import org.apache.commons.exec.ExecuteResultHandler;

import java.io.IOException;
import java.util.Objects;

/**
 * 提供语音合成示例使用的文本处理方法。
 *
 * <p>把待朗读文本与音色、速度等选项交给 Edge TTS，供语音示例发起合成或读取生成结果。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-07-03
 */
@Slf4j
public class TTSUtils {

    /**
     * 提交后台任务的执行器。
     */
    protected static DefaultExecutor executor = new DefaultExecutor();
    /**
     * 未单独设置时使用的默认值，表示接收语音处理结果的回调。
     */
    protected static ExecuteResultHandler DEFAULT_RESULT_HANDLER = new ExecuteResultHandler() {
        /**
         * 接收并处理语音任务成功回调。
         *
         * @param exitValue 子进程的退出码
         */
        @Override
        public void onProcessComplete(int exitValue) {
            System.out.println("音频转换成功!");
        }

        /**
         * 接收并处理语音任务失败回调。
         *
         * @param e 当前捕获的异常
         */
        @Override
        public void onProcessFailed(ExecuteException e) {
            System.out.println("音频转换失败!");
        }
    };

    /**
     * 运行本类提供的命令行演示。
     *
     * @param args 传给应用入口的命令行参数
     * @throws Exception 当前操作无法按所需条件完成时
     */
    public static void main(String[] args) throws Exception {

        TTSUtils.edgeTts("你好，有什么可以帮助你的吗", "zh-CN-XiaoyiNeural", "+50%", "E://t1.mp3", new ExecuteResultHandler() {
            /**
             * 接收并处理语音任务成功回调。
             *
             * @param exitValue 子进程的退出码
             */
            @Override
            public void onProcessComplete(int exitValue) {
                System.out.println("音频转换成功!");
                AudioPlayer.playMP3("E://t1.mp3");
            }

            /**
             * 接收并处理语音任务失败回调。
             *
             * @param e 当前捕获的异常
             */
            @Override
            public void onProcessFailed(ExecuteException e) {
                System.out.println("音频转换失败!");
            }
        });

    }

    /**
     * 使用 Edge TTS 合成文本对应的语音。
     *
     * @param text   待处理的文本内容
     * @param voice  语音合成使用的音色
     * @param output 生成或转换后的输出
     * @throws IOException 读取或写入 I/O 数据失败时
     */
    public static void edgeTts(String text, String voice, String output) throws IOException {
        edgeTts(text, voice, null, null, null, output, null);
    }

    /**
     * 使用 Edge TTS 合成文本对应的语音。
     *
     * @param text   待处理的文本内容
     * @param voice  语音合成使用的音色
     * @param volume 播放或合成的音量设置
     * @param output 生成或转换后的输出
     * @throws IOException 读取或写入 I/O 数据失败时
     */
    public static void edgeTts(String text, String voice, String volume, String output) throws IOException {
        edgeTts(text, voice, null, volume, null, output, null);
    }

    /**
     * 使用 Edge TTS 合成文本对应的语音。
     *
     * @param text   待处理的文本内容
     * @param voice  语音合成使用的音色
     * @param rate   语音速率设置
     * @param volume 播放或合成的音量设置
     * @param output 生成或转换后的输出
     * @throws IOException 读取或写入 I/O 数据失败时
     */
    public static void edgeTts(String text, String voice, String rate, String volume, String output) throws IOException {
        edgeTts(text, voice, rate, volume, null, output, null);
    }

    /**
     * 使用 Edge TTS 合成文本对应的语音。
     *
     * @param text          待处理的文本内容
     * @param voice         语音合成使用的音色
     * @param output        生成或转换后的输出
     * @param resultHandler 接收语音处理结果的回调
     * @throws IOException 读取或写入 I/O 数据失败时
     */
    public static void edgeTts(String text, String voice, String output, ExecuteResultHandler resultHandler) throws IOException {
        edgeTts(text, voice, null, null, null, output, resultHandler);
    }

    /**
     * 使用 Edge TTS 合成文本对应的语音。
     *
     * @param text          待处理的文本内容
     * @param voice         语音合成使用的音色
     * @param volume        播放或合成的音量设置
     * @param output        生成或转换后的输出
     * @param resultHandler 接收语音处理结果的回调
     * @throws IOException 读取或写入 I/O 数据失败时
     */
    public static void edgeTts(String text, String voice, String volume, String output, ExecuteResultHandler resultHandler) throws IOException {
        edgeTts(text, voice, null, volume, null, output, resultHandler);
    }

    /**
     * 使用 Edge TTS 合成文本对应的语音。
     *
     * @param text          待处理的文本内容
     * @param voice         语音合成使用的音色
     * @param rate          语音速率设置
     * @param volume        播放或合成的音量设置
     * @param output        生成或转换后的输出
     * @param resultHandler 接收语音处理结果的回调
     * @throws IOException 读取或写入 I/O 数据失败时
     */
    public static void edgeTts(String text, String voice, String rate, String volume, String output, ExecuteResultHandler resultHandler) throws IOException {
        edgeTts(text, voice, rate, volume, null, output, resultHandler);
    }

    /**
     * 简单的调用
     *
     * @param text          需要转换的文本
     * @param voice         语音合成使用的音色
     * @param rate          语速 , eg: 50%
     * @param volume        语速 , eg: 50%
     * @param pitch         频率 , eg: -50Hz
     * @param resultHandler 回调
     * @param output        输出文件，一般是MP3文件
     * @throws IOException 读取或写入 I/O 数据失败时
     */
    public static void edgeTts(String text, String voice, String rate, String volume, String pitch, String output, ExecuteResultHandler resultHandler) throws IOException {
        /*
        usage: edge-tts [-h] [-t TEXT] [-f FILE] [-v VOICE] [-l] [--rate RATE]
                [--volume VOLUME] [--pitch PITCH]
                [--words-in-cue WORDS_IN_CUE] [--write-media WRITE_MEDIA]
                [--write-subtitles WRITE_SUBTITLES] [--proxy PROXY]
         */
        CommandLine cmdLine = new CommandLine("edge-tts");
        // 使用 --voice 参数指定选择的语音
        cmdLine.addArgument("--voice");
        cmdLine.addArgument(voice);
        // 使用 --rate 参数指定语速
        if (StrUtil.isNotBlank(rate)) {
            cmdLine.addArgument("--rate");
            cmdLine.addArgument(rate);
        }
        // 使用 --volume 参数指定音量
        if (StrUtil.isNotBlank(volume)) {
            cmdLine.addArgument("--volume");
            cmdLine.addArgument(String.format("\"%s\"", volume));
        }
        // 使用 --pitch 参数指定频率
        if (StrUtil.isNotBlank(pitch)) {
            cmdLine.addArgument("--pitch");
            cmdLine.addArgument(volume);
        }
        // 使用 --text 参数指定需要转换的文本
        cmdLine.addArgument("--text");
        cmdLine.addArgument(text);
        // 使用 --write-media 参数指定输出文件
        cmdLine.addArgument("--write-media");
        cmdLine.addArgument(output);
        System.out.println(cmdLine.getExecutable() + " " + String.join(" ", cmdLine.getArguments()));
        // 执行命令
        if (Objects.nonNull(resultHandler)) {
            executor.execute(cmdLine, resultHandler);
        } else {
            executor.execute(cmdLine, DEFAULT_RESULT_HANDLER);
        }

    }
}
