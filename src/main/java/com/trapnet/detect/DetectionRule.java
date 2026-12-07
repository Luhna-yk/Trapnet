package com.trapnet.detect;

import java.net.URLDecoder;

import com.trapnet.model.Hit;

public abstract class DetectionRule {

    protected String attackType;
    protected String severity;

    public String getAttackType() { return attackType; }
    public String getSeverity() { return severity; }

    // every rule must decide for itself whether a hit matches
    public abstract boolean detect(Hit hit);

    // attackers URL-encode payloads (%27 = '), so decode before matching
    protected String normalize(String s) {
        if (s == null) return "";
        try {
            return URLDecoder.decode(s, "UTF-8");
        } catch (Exception e) {
            return s;   // malformed encoding: match against the raw text
        }
    }
}