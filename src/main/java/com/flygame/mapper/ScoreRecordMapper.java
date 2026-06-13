package com.flygame.mapper;

import com.flygame.domain.ScoreBoardEntry;
import com.flygame.domain.ScoreRecord;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface ScoreRecordMapper {
    @Insert("INSERT INTO scores (user_id, score, level, played_seconds) " +
            "VALUES (#{userId}, #{score}, #{level}, #{playedSeconds})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ScoreRecord record);

    @Select("SELECT COALESCE(MAX(score), 0) FROM scores WHERE user_id = #{userId}")
    Integer findBestScoreByUserId(@Param("userId") Long userId);

    @Select("SELECT u.username, u.display_name, s.score, s.level, s.played_seconds, s.created_at " +
            "FROM scores s INNER JOIN users u ON u.id = s.user_id " +
            "ORDER BY s.score DESC, s.created_at ASC LIMIT #{limit}")
    List<ScoreBoardEntry> findTopScores(@Param("limit") int limit);
}
