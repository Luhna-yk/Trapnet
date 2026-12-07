package com.trapnet.detect;

import com.trapnet.model.Hit;

public class ScannerRule extends DetectionRule {

    private static final String[] TOOLS = {
        "sqlmap", "nikto", "nmap", "masscan", "gobuster", "dirbuster", "hydra", "wpscan"
    };

    public ScannerRule() {
        this.attackType = "SCANNER";
        this.severity = "MEDIUM";
    }

    @Override
    public boolean detect(Hit hit) {
        String ua = hit.getUserAgent() == null ? "" : hit.getUserAgent().toLowerCase();
        for (String tool : TOOLS) {
            if (ua.contains(tool)) return true;
        }
        return false;
    }
}
