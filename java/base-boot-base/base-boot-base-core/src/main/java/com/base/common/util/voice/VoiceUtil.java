package com.base.common.util.voice;

import com.base.common.util.UUIDGenerator;
import com.jacob.activeX.ActiveXComponent;
import com.jacob.com.Dispatch;
import com.jacob.com.Variant;
import lombok.extern.slf4j.Slf4j;

/**
 * 语音播报工具类（Windows 文字转语音 TTS）
 * 依赖：Jacob 组件，仅支持 Windows 系统
 *
 * @author base-boot
 */
@Slf4j
public class VoiceUtil {

    /**
     * 文字转语音并播放，同时生成 MP3 音频文件
     *
     * @param text 要朗读的文本
     */
    public static void textToSpeech(String text) {
        ActiveXComponent ax = null;
        Dispatch spVoice = null;
        Dispatch spFileStream = null;
        Dispatch spAudioFormat = null;

        try {
            // 1. 初始化语音播报对象
            ax = new ActiveXComponent("Sapi.SpVoice");
            spVoice = ax.getObject();
            // 音量 0-100
            ax.setProperty("Volume", new Variant(100));
            // 朗读速度 -10 ~ +10
            ax.setProperty("Rate", new Variant(-2));
            // 朗读文本
            Dispatch.call(spVoice, "Speak", new Variant(text));

            // 2. 初始化音频输出流（生成语音文件）
            ax = new ActiveXComponent("Sapi.SpFileStream");
            spFileStream = ax.getObject();

            ax = new ActiveXComponent("Sapi.SpAudioFormat");
            spAudioFormat = ax.getObject();

            // 设置音频格式
            Dispatch.put(spAudioFormat, "Type", new Variant(22));
            Dispatch.putRef(spFileStream, "Format", spAudioFormat);

            // 生成随机文件名
            String filename = UUIDGenerator.generate();
            String filePath = "./" + filename + ".mp3";

            // 打开文件输出流
            Dispatch.call(spFileStream, "Open", new Variant(filePath), new Variant(3), new Variant(true));

            // 将语音输出到文件
            Dispatch.putRef(spVoice, "AudioOutputStream", spFileStream);
            Dispatch.put(spVoice, "Volume", new Variant(100));
            Dispatch.put(spVoice, "Rate", new Variant(-2));
            Dispatch.call(spVoice, "Speak", new Variant(text));

            log.info("语音文件生成成功：{}", filePath);

        } catch (Exception e) {
            log.error("语音播报/生成失败", e);
        } finally {
            // 安全释放资源
            try {
                if (spAudioFormat != null) spAudioFormat.safeRelease();
                if (spFileStream != null) spFileStream.safeRelease();
                if (spVoice != null) spVoice.safeRelease();
                if (ax != null) ax.safeRelease();
            } catch (Exception e) {
                log.error("语音资源释放失败", e);
            }
        }
    }
}