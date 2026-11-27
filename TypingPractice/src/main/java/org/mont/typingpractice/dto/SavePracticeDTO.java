package org.mont.typingpractice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "保存练习成绩请求")
public class SavePracticeDTO {
    @Schema(description = "每分钟字数", example = "60")
    private Integer wpm;

    @Schema(description = "准确率 0~100", example = "98")
    private Integer accuracy;

    @Schema(description = "用时秒数", example = "30")
    private Integer duration;

    @Schema(description = "文本总字符数", example = "120")
    private Integer totalChars;

    @Schema(description = "打错字符数", example = "2")
    private Integer wrongChars;
}