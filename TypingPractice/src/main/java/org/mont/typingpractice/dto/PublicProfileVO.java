package org.mont.typingpractice.dto;

import lombok.Data;
import org.mont.typingpractice.entity.PracticeRecord;

import java.util.List;

@Data
public class PublicProfileVO {
    private Long id;
    private String nickname;
    private String avatar;
    private Integer bestScore;
    private Integer bestWpm;
    private Integer bestAccuracy;
    private Long totalCount;
    private List<PracticeRecord> recentRecords;
}
