package io.github.partmeai.ollama;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;

/**
 * 解析示例音频中的格式或采样信息。
 * <p>所属示例为 {@code sty}。
 * <p>创建于 2023/10/07 17:31。
 *
 * <p>利用本模块的音频样例检查语音处理过程，便于确认输入参数和音频输出能对应起来。
 *
 * @author ltc
 * @since 2024-07-03
 */
public class SoundInfo {


    /**
     * 读取 WAV 头并在控制台打印数据长度、音频格式、声道和采样参数。
     *
     * @param path 文件或资源的路径
     * @throws IOException 读取或写入 I/O 数据失败时
     */
    public static void getAudioInfo(String path) throws IOException {
        File f = new File(path);
        RandomAccessFile rdf = null;
        rdf = new RandomAccessFile(f, "r");

        System.out.println("声音尺寸: " + toInt(read(rdf, 4, 4))); // 声音尺寸

        System.out.println("音频格式: " + toShort(read(rdf, 20, 2))); // 音频格式 1 = PCM

        System.out.println("声道数: " + toShort(read(rdf, 22, 2))); // 1 单声道 2 双声道

        System.out.println("采样率: " + toInt(read(rdf, 24, 4)));  // 采样率、音频采样级别 8000 = 8KHz

        System.out.println("波形的数据量: " + toInt(read(rdf, 28, 4)));  // 每秒波形的数据量

        System.out.println("采样帧: " + toShort(read(rdf, 32, 2)));  // 采样帧的大小

        System.out.println("采样位数: " + toShort(read(rdf, 34, 2)));  // 采样位数

        rdf.close();
    }

    /**
     * 工具类相关
     *
     * @param b 包含 WAV 文件头数据的缓冲区
     * @return 由输入字节计算得到的整数
     */

    public static int toInt(byte[] b) {
        return ((b[3] << 24) + (b[2] << 16) + (b[1] << 8) + (b[0] << 0));
    }

    /**
     * 按低位在前的顺序组合 WAV 头中的两个字节。
     *
     * @param b 包含 WAV 文件头数据的缓冲区
     * @return 由输入字节计算得到的短整数值
     */
    public static short toShort(byte[] b) {
        return (short) ((b[1] << 8) + (b[0] << 0));
    }

    /**
     * 读取指定资源并将其转换为当前操作需要的内容。
     *
     * @param rdf    允许定位读取位置的本地音频文件
     * @param pos    当前读取或匹配的位置
     * @param length 需要读写或检查的长度
     * @return 本次操作得到的 {@code byte[]} 结果
     * @throws IOException 读取或写入 I/O 数据失败时
     */
    public static byte[] read(RandomAccessFile rdf, int pos, int length) throws IOException {
        rdf.seek(pos);
        byte result[] = new byte[length];
        for (int i = 0; i < length; i++) {
            result[i] = rdf.readByte();
        }
        return result;
    }
}
