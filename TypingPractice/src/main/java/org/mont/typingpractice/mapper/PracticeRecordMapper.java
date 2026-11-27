package org.mont.typingpractice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.mont.typingpractice.dto.LeaderboardItem;
import org.mont.typingpractice.entity.PracticeRecord;

import java.util.List;

@Mapper
public interface PracticeRecordMapper extends BaseMapper<PracticeRecord> {
    @Select("SELECT u.id AS userId, u.nickname, u.avatar, " +
            "pr.score, pr.wpm, pr.accuracy " +
            "FROM sys_user u " +
            "JOIN practice_record pr ON pr.user_id = u.id " +
            "WHERE pr.score = ( " +
            "  SELECT MAX(score) FROM practice_record pr2 WHERE pr2.user_id = pr.user_id " +
            ") " +
            "AND NOT EXISTS ( " +
            "  SELECT 1 FROM practice_record pr3 " +
            "  WHERE pr3.user_id = pr.user_id AND pr3.score = pr.score AND pr3.id < pr.id " +
            ") " +
            "ORDER BY pr.score DESC, pr.wpm DESC " +
            "LIMIT #{limit}")
    List<LeaderboardItem> selectLeaderboard(@Param("limit") int limit);
}
