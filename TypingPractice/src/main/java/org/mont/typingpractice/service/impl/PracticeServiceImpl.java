package org.mont.typingpractice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.mont.typingpractice.common.Result;
import org.mont.typingpractice.dto.LeaderboardItem;
import org.mont.typingpractice.dto.SavePracticeDTO;
import org.mont.typingpractice.entity.PracticeRecord;
import org.mont.typingpractice.mapper.PracticeRecordMapper;
import org.mont.typingpractice.service.PracticeService;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class PracticeServiceImpl implements PracticeService {

    @Resource
    private PracticeRecordMapper recordMapper;

    @Override
    public Result<Void> save(Long userId, SavePracticeDTO dto) {
        if (userId == null) {
            return Result.fail("用户未登录");
        }
        if (dto.getWpm() == null || dto.getWpm() < 0) {
            log.warn("用户 id={} 的 WPM 不合法", userId);
            return Result.fail("WPM 不合法");
        }
        if (dto.getAccuracy() == null || dto.getAccuracy() < 0 || dto.getAccuracy() > 100) {
            log.warn("用户 id={} 的准确率不合法", userId);
            return Result.fail("准确率不合法");
        }

        int score = (int) Math.round((double) dto.getWpm() / 10 * dto.getAccuracy() / 100.0);

        PracticeRecord record = new PracticeRecord();
        record.setUserId(userId);
        record.setWpm(dto.getWpm());
        record.setAccuracy(dto.getAccuracy());
        record.setDuration(dto.getDuration());
        record.setTotalChars(dto.getTotalChars());
        record.setWrongChars(dto.getWrongChars());
        record.setScore(score);

        log.info("保存成绩 userId={}, wpm={}, accuracy={}, duration={}, totalChars={}, wrongChars={}, score={}",
                userId, record.getWpm(), record.getAccuracy(), record.getDuration(),
                record.getTotalChars(), record.getWrongChars(), record.getScore());

        recordMapper.insert(record);
        log.info("成绩已保存, 记录 id={}", record.getId());

        return Result.ok("保存成功", null);
    }

    @Override
    public Result<List<PracticeRecord>> history(Long userId) { //获取历史
        List<PracticeRecord> list = recordMapper.selectList(
                new LambdaQueryWrapper<PracticeRecord>()
                        .eq(PracticeRecord::getUserId, userId)
                        .orderByDesc(PracticeRecord::getCreateTime)
                        .last("LIMIT 20"));

        return Result.ok(list);
    }

    @Override
    public Result<PracticeRecord> best(Long userId) { //获取最佳成绩
        PracticeRecord best = recordMapper.selectOne(
                new LambdaQueryWrapper<PracticeRecord>()
                        .eq(PracticeRecord::getUserId, userId)
                        .orderByDesc(PracticeRecord::getWpm)
                        .last("LIMIT 1"));

        return Result.ok(best);
    }

    @Override
    public Result<List<LeaderboardItem>> leaderboard(int limit) { //获取排行榜
        return Result.ok(recordMapper.selectLeaderboard(limit));
    }

    @Override
    public Result<Void> clearHistory(Long userId) {
        int rows = recordMapper.delete(
                new LambdaQueryWrapper<PracticeRecord>()
                        .eq(PracticeRecord::getUserId, userId));
        return Result.ok("已清除 " + rows + " 条记录", null);
    }
}