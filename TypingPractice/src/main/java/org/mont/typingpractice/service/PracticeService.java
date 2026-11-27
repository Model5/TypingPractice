package org.mont.typingpractice.service;

import org.mont.typingpractice.common.Result;
import org.mont.typingpractice.dto.LeaderboardItem;
import org.mont.typingpractice.dto.SavePracticeDTO;
import org.mont.typingpractice.entity.PracticeRecord;

import java.util.List;

public interface PracticeService {
    Result<Void> save(Long userId, SavePracticeDTO dto);

    Result<List<PracticeRecord>> history(Long userId);

    Result<PracticeRecord> best(Long userId);

    Result<List<LeaderboardItem>> leaderboard(int limit);

    Result<Void> clearHistory(Long userId);
}