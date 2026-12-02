package com.ai.resilience;

import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

/**
 * 确定性降级：模型不可用时，用"已经拿到的证据"生成一句能继续聊下去的话。
 */
@Slf4j
@Component
public class InterviewFallbackService {

  public enum Reason {
    /** 实例并发打满 */
    BUSY,
    /** 熔断打开 */
    BREAKER_OPEN,
    /** 模型调用超时 */
    TIMEOUT,
    /** 模型返回错误 */
    MODEL_ERROR,
    /** 其它未分类异常 */
    UNKNOWN
  }

  public record FallbackReply(String action, String content) {
  }

  public FallbackReply build(Reason reason, String lastWeakTopic, int turnIndex) {
    log.warn("面试进入降级 reason={} turn={} weakTopic={}", reason, turnIndex, lastWeakTopic);
    if (lastWeakTopic != null && !lastWeakTopic.isBlank()) {
      return new FallbackReply("FOLLOW_UP",
          "这题先放着。换个方向 —— " + lastWeakTopic + " 你在项目里是怎么用的？");
    }
    String hint = switch (reason) {
      case BUSY -> "现在同时面的人有点多，我这边慢半拍";
      case BREAKER_OPEN, MODEL_ERROR -> "我这边刚才断了";
      case TIMEOUT -> "我这边卡了一下";
      case UNKNOWN -> "刚才那条我没接住";
    };
    return new FallbackReply("CLARIFY",
        hint + "。你再用一两句话讲讲思路，我就着你说的这块往下问。");
  }
}
