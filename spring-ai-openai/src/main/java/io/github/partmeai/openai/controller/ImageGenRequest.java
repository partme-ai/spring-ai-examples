package io.github.partmeai.openai.controller;

/**
 * 承载生成图像时使用的提示和选项。
 *
 * <p>将用户提示与图像生成选项封装为一个对象，供控制器或测试构造一次生成调用。
 *
 * @param prompt 用于指导模型处理本次输入的提示
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-04-06
 */
public record ImageGenRequest(String prompt) {
}
