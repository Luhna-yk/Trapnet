package com.trapnet.detect;

import java.util.regex.Pattern;

import com.trapnet.model.Hit;

public class SqliRule extends DetectionRule {

    private static final Pattern P = Pattern.compile(
        "(?i)('\\s*(or|and)\\s+\\S+\\s*=)|(\\bor\\s+1\\s*=\\s*1)|(union\\s+(all\\s+)?select)"
      + "|(;\\s*drop\\s+table)|(sleep\\s*\\()|(--\\s*$)");

    public SqliRule() {
        this.attackType = "SQLI";
        this.severity = "HIGH";
    }

    @Override
    public boolean detect(Hit hit) {
        return P.matcher(normalize(hit.getPayload())).find();
    }
}
