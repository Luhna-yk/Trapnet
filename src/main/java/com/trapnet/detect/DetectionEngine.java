package com.trapnet.detect;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

import com.trapnet.dao.HitDAO;
import com.trapnet.dao.RuleDAO;
import com.trapnet.model.Hit;
import com.trapnet.model.Rule;

public class DetectionEngine {

    private final List<DetectionRule> builtIn = new ArrayList<>();
    private final RuleDAO ruleDAO = new RuleDAO();

    public DetectionEngine(HitDAO hitDAO) {
        builtIn.add(new SqliRule());
        builtIn.add(new XssRule());
        builtIn.add(new ScannerRule());
        builtIn.add(new BruteForceRule(hitDAO));
    }

    public void classify(Hit hit) {
        List<DetectionRule> all = new ArrayList<>(builtIn);

        // rules the admin manages in the database are loaded fresh on every hit
        try {
            for (Rule r : ruleDAO.listEnabled()) {
                try {
                    all.add(new RegexRule(Pattern.compile(r.getPattern()),
                            r.getTarget(), r.getAttackType(), r.getSeverity()));
                } catch (PatternSyntaxException e) {
                    // skip a broken rule instead of failing the request
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        DetectionRule best = null;
        for (DetectionRule rule : all) {
            if (rule.detect(hit) && (best == null || rank(rule) > rank(best))) {
                best = rule;
            }
        }
        if (best != null) {
            hit.setAttackType(best.getAttackType());
            hit.setSeverity(best.getSeverity());
        }
    }

    private int rank(DetectionRule r) {
        switch (r.getSeverity()) {
            case "HIGH":   return 3;
            case "MEDIUM": return 2;
            default:       return 1;
        }
    }
}