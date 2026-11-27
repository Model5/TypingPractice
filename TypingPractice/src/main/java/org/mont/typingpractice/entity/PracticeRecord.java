package org.mont.typingpractice.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("practice_record")
public class PracticeRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Integer wpm;
    private Integer accuracy;
    private Integer duration;
    private Integer totalChars;
    private Integer wrongChars;
    private LocalDateTime createTime;
    private Integer score;
}