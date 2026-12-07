package com.trapnet.detect;

import java.sql.SQLException;

import com.trapnet.dao.HitDAO;
import com.trapnet.model.Hit;

public class BruteForceRule extends DetectionRule {

    private static final int THRESHOLD = 4;      // earlier POSTs in the window
    private static final int WINDOW_SECONDS = 60;
    private final HitDAO hitDAO;

    public BruteForceRule(HitDAO hitDAO) {
        this.hitDAO = hitDAO;
        this.attackType = "BRUTE_FORCE";
        this.severity = "MEDIUM";
    }

    @Override
    public boolean detect(Hit hit) {
        if (!"POST".equals(hit.getMethod())) return false;
        try {
            return hitDAO.countRecentPosts(hit.getIp(), hit.getDecoyId(), WINDOW_SECONDS) >= THRESHOLD;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}