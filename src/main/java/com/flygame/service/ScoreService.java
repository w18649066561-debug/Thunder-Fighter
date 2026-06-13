package com.flygame.service;

import com.flygame.domain.ScoreBoardEntry;
import com.flygame.domain.ScoreRecord;
import com.flygame.domain.UserAccount;
import com.flygame.mapper.ScoreRecordMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ScoreService {
    private final ScoreRecordMapper scoreRecordMapper;

    public ScoreService(ScoreRecordMapper scoreRecordMapper) {
        this.scoreRecordMapper = scoreRecordMapper;
    }

    @Transactional
    public void saveScore(UserAccount user, int score, int level, int playedSeconds) {
        if (user == null || user.getId() == null || score <= 0) {
            return;
        }
        ScoreRecord record = new ScoreRecord();
        record.setUserId(user.getId());
        record.setScore(score);
        record.setLevel(Math.max(level, 1));
        record.setPlayedSeconds(Math.max(playedSeconds, 0));
        scoreRecordMapper.insert(record);
    }

    public int bestScore(UserAccount user) {
        if (user == null || user.getId() == null) {
            return 0;
        }
        Integer best = scoreRecordMapper.findBestScoreByUserId(user.getId());
        return best == null ? 0 : best;
    }

    public List<ScoreBoardEntry> topScores(int limit) {
        return scoreRecordMapper.findTopScores(Math.max(1, Math.min(limit, 50)));
    }
}
