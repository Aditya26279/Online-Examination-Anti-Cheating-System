package com.exam.models;

import java.sql.Timestamp;

public class ActivityLog {
    private int logId;
    private int resultId;
    private Timestamp eventTimestamp;
    private String eventType;
    private String description;

    public ActivityLog(int logId, int resultId, Timestamp eventTimestamp, String eventType, String description) {
        this.logId = logId;
        this.resultId = resultId;
        this.eventTimestamp = eventTimestamp;
        this.eventType = eventType;
        this.description = description;
    }

    public int getLogId() { return logId; }
    public void setLogId(int logId) { this.logId = logId; }

    public int getResultId() { return resultId; }
    public void setResultId(int resultId) { this.resultId = resultId; }

    public Timestamp getEventTimestamp() { return eventTimestamp; }
    public void setEventTimestamp(Timestamp eventTimestamp) { this.eventTimestamp = eventTimestamp; }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
