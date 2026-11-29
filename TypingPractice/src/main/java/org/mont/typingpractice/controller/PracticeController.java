package org.mont.typingpractice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.mont.typingpractice.common.Result;
import org.mont.typingpractice.dto.LeaderboardItem;
import org.mont.typingpractice.dto.SavePracticeDTO;
import org.mont.typingpractice.entity.PracticeRecord;
import org.mont.typingpractice.service.PracticeService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@Tag(name = "练习成绩", description = "保存成绩、历史记录、最佳成绩、排行榜、清除记录，全部需要 token")
@SecurityRequirement(name = "Bearer")
@RestController
@RequestMapping("/api/practice")
public class PracticeController {

    @Resource
    private PracticeService practiceService;

    @Operation(summary = "保存练习成绩", description = "练习结束后提交 WPM、准确率、用时。后端自动计算综合分 score = round(wpm * accuracy / 100)")
    @PostMapping("/result")
    public Result<Void> save(@RequestBody SavePracticeDTO dto, Authentication authentication) {
        Long userId = (Long) authentication.getDetails();
        log.info("用户 id={} 保存练习成绩", userId);
        return practiceService.save(userId, dto);
    }

    @Operation(summary = "历史记录", description = "返回当前用户最近 20 条练习记录，按时间倒序")
    @GetMapping("/history")
    public Result<List<PracticeRecord>> history(Authentication authentication) {
        Long userId = (Long) authentication.getDetails();
        log.info("用户 id={} 查询历史记录", userId);
        return practiceService.history(userId);
    }

    @Operation(summary = "最佳成绩", description = "返回当前用户综合分最高的一条记录")
    @GetMapping("/best")
    public Result<PracticeRecord> best(Authentication authentication) {
        Long userId = (Long) authentication.getDetails();
        log.info("用户 id={} 查询最佳成绩", userId);
        return practiceService.best(userId);
    }

    @Operation(summary = "排行榜", description = "返回综合分 TOP 50，每个用户只取最高分那条记录，按 score 降序、wpm 降序")
    @GetMapping("/leaderboard")
    public Result<List<LeaderboardItem>> leaderboard() {
        log.info("查询排行榜");
        return practiceService.leaderboard(50);
    }

    @Operation(summary = "清除练习记录", description = "删除当前用户的所有练习记录，不可恢复。不影响关卡解锁进度（存前端 localStorage）")
    @DeleteMapping("/clear")
    public Result<Void> clearHistory(Authentication authentication) {
        Long userId = (Long) authentication.getDetails();
        log.info("用户 id={} 清除练习记录", userId);
        return practiceService.clearHistory(userId);
    }
}