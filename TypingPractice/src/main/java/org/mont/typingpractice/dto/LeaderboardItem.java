package org.mont.typingpractice.dto;

import lombok.Data;

@Data
public class LeaderboardItem {
    private Long userId;
    private String nickname;
    private String avatar;
    private Integer score;
    private Integer wpm;
    private Integer accuracy;
}