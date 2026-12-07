package com.trapnet.detect;

import java.util.regex.Pattern;

import com.trapnet.model.Hit;

public class XssRule extends DetectionRule {

    private static final Pattern P = Pattern.compile(
        "(?i)(<\\s*script)|(javascript:)|(onerror\\s*=)|(onload\\s*=)|(<\\s*svg)|(<\\s*img[^>]*src)");

    public XssRule() {
        this.attackType = "XSS";
        this.severity = "HIGH";
    }

    @Override
    public boolean detect(Hit hit) {
        return P.matcher(normalize(hit.getPayload())).find();
    }
}