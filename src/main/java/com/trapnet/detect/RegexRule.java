package com.trapnet.detect;

import java.util.regex.Pattern;

import com.trapnet.model.Hit;

public class RegexRule extends DetectionRule {

    private final Pattern pattern;
    private final String target;

    public RegexRule(Pattern pattern, String target, String attackType, String severity) {
        this.pattern = pattern;
        this.target = target;
        this.attackType = attackType;
        this.severity = severity;
    }

    @Override
    public boolean detect(Hit hit) {
        String text;
        switch (target) {
            case "USER_AGENT":
                text = hit.getUserAgent() == null ? "" : hit.getUserAgent();
                break;
            case "PATH":
                text = normalize(hit.getPath());
                break;
            default:
                text = normalize(hit.getPayload());
        }
        return pattern.matcher(text).find();
    }
}