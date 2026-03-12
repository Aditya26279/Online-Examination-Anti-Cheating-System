package com.exam.algorithms;

import com.exam.models.ActivityLog;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * ADA Module: Cheating Detector Algorithm
 * Uses an O(1) heuristic weighted scoring algorithm to determine if suspicious activities exceed limits.
 */
public class CheatingDetector {
    public static final int WEIGHT_FOCUS_LOST = 15;
    public static final int WEIGHT_MINIMIZED = 25;
    public static final int MAX_CHEATING_THRESHOLD = 50;

    private int score = 0;
    private List<ActivityLog> incidentLogs = new ArrayList<>();

    /**
     * @return true if threshold exceeded and user is disqualified.
     */
    public synchronized boolean registerFocusLost() {
        score += WEIGHT_FOCUS_LOST;
        incidentLogs.add(new ActivityLog(0, 0, new Timestamp(System.currentTimeMillis()), "FOCUS_LOST", "Window Focus Lost - Weight: " + WEIGHT_FOCUS_LOST));
        return score >= MAX_CHEATING_THRESHOLD;
    }

    /**
     * @return true if threshold exceeded and user is disqualified.
     */
    public synchronized boolean registerWindowMinimized() {
        score += WEIGHT_MINIMIZED;
        incidentLogs.add(new ActivityLog(0, 0, new Timestamp(System.currentTimeMillis()), "MINIMIZED", "Window Minimized - Weight: " + WEIGHT_MINIMIZED));
        return score >= MAX_CHEATING_THRESHOLD;
    }
    
    /**
     * Logs keystroke anomalies like ALT+TAB attempts
     * @return true if threshold exceeded and user is disqualified.
     */
    public synchronized boolean registerSuspiciousKeystroke(String keyName) {
        score += 10;
        incidentLogs.add(new ActivityLog(0, 0, new Timestamp(System.currentTimeMillis()), "SUSPICIOUS_KEY", "Suspicious Keystroke Detected (" + keyName + ") - Weight: 10"));
        return score >= MAX_CHEATING_THRESHOLD;
    }

    public int getScore() {
        return score;
    }

    public List<ActivityLog> getIncidentLogs() {
        return incidentLogs;
    }
}
