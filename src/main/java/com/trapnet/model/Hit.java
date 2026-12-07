package com.trapnet.model;

import java.sql.Timestamp;

public class Hit {
    private long id;
    private int decoyId;
    private String ip;
    private String userAgent;
    private String method;
    private String path;
    private String payload;
    private String attackType = "UNCLASSIFIED";
    private String severity = "LOW";
    private Timestamp hitTime;
    private String decoyLabel;
	public String getDecoyLabel() {
		return decoyLabel;
	}
	public void setDecoyLabel(String decoyLabel) {
		this.decoyLabel = decoyLabel;
	}
	public long getId() {
		return id;
	}
	public void setId(long id) {
		this.id = id;
	}
	public int getDecoyId() {
		return decoyId;
	}
	public void setDecoyId(int decoyId) {
		this.decoyId = decoyId;
	}
	public String getIp() {
		return ip;
	}
	public void setIp(String ip) {
		this.ip = ip;
	}
	public String getUserAgent() {
		return userAgent;
	}
	public void setUserAgent(String userAgent) {
		this.userAgent = userAgent;
	}
	public String getMethod() {
		return method;
	}
	public void setMethod(String method) {
		this.method = method;
	}
	public String getPath() {
		return path;
	}
	public void setPath(String path) {
		this.path = path;
	}
	public String getPayload() {
		return payload;
	}
	public void setPayload(String payload) {
		this.payload = payload;
	}
	public String getAttackType() {
		return attackType;
	}
	public void setAttackType(String attackType) {
		this.attackType = attackType;
	}
	public String getSeverity() {
		return severity;
	}
	public void setSeverity(String severity) {
		this.severity = severity;
	}
	public Timestamp getHitTime() {
		return hitTime;
	}
	public void setHitTime(Timestamp hitTime) {
		this.hitTime = hitTime;
	}
}