# Anti-Cheating and Exam Algorithms Design

This document details the core algorithms powering the logical backend of the system, focusing on **Analysis and Design of Algorithms (ADA)**. 

## 1. Algorithm: Optimal Question Randomization

### 1.1 Problem Statement
In an online examination environment, displaying the same sequence of questions to all students facilitates concurrent cheating (e.g., sharing "answer sequence"). The system must randomly shuffle the questions for every instance of an exam in optimal time.

### 1.2 Algorithm Selection: Fisher-Yates Shuffle
The Fisher-Yates shuffle is an algorithm used to generate a random permutation of a finite sequence. It provides an unbiased shuffle where every permutation is equally likely.

### 1.3 Pseudocode
```text
Algorithm ShuffleQuestions(Q[0...N-1])
Input: Array Q of size N containing Question Objects.
Output: Q modified in-place to a randomized permutation.

For i from N - 1 down to 1 do:
    Generate a random integer j such that 0 <= j <= i
    Swap Q[i] with Q[j]
End For
```

### 1.4 ADA Analysis
- **Time Complexity**: `O(N)`. The loop runs exactly `N-1` times, and generating a random number / swapping elements takes `O(1)` time limits. This is asymptotically optimal, as every element must be visited at least once.
- **Space Complexity**: `O(1)`. The swap occurs in-place within the existing array structure, requiring only a single temporary variable for the swap operation. No duplicate arrays are required.

---

## 2. Algorithm: Heuristic Cheating Detection

### 2.1 Problem Statement
The software must identify if a student is consulting external resources (browsers, documents) during the examination. Because the software operates in user-space, it relies on OS-level window events to deduce behavior.

### 2.2 Algorithmic Approach: Weighted Scoring System
We use a deterministic heuristic model. Various suspicious "events" are assigned weighted penalty points based on severity. If the accumulated score exceeds a maximum threshold, the state transitions to 'DISQUALIFIED'.

### 2.3 Constants and Thresholds
- `WEIGHT_FOCUS_LOST` = 15 points
- `WEIGHT_MINIMIZED` = 25 points
- `MAX_CHEATING_THRESHOLD` = 50 points

### 2.4 Pseudocode (Event Handling)
```text
Algorithm ProcessSuspiciousEvent(Event E)
Input: An OS Event E (Type: FOCUS_LOST or MINIMIZED) triggered by the UI listener.
Global State: CurrentSession (holds CheatingScore, Status)

Begin
    If E.Type == FOCUS_LOST Then
        CurrentSession.CheatingScore = CurrentSession.CheatingScore + 15
        LogEvent("Focus Lost", CurrentTimestamp)
    
    Else If E.Type == MINIMIZED Then
        CurrentSession.CheatingScore = CurrentSession.CheatingScore + 25
        LogEvent("Application Minimized", CurrentTimestamp)
    End If

    // Threshold Verification Boundary (ADA: Constant O(1) checks)
    If CurrentSession.CheatingScore >= 50 Then
        CurrentSession.Status = "DISQUALIFIED"
        TerminateExam()
        SaveResultToDatabase()
        ShowDisqualificationWarning()
    Else
        ShowWarningMessage("Suspicious activity detected. Further occurrences will lead to termination.")
    End If
End
```

### 2.5 ADA Analysis
- **Time Complexity**: `O(1)` per event. The algorithm performs a constant number of arithmetic operations and boolean comparisons upon receiving an interrupt/event from the Swing Event Dispatch Thread (EDT). Database logging operates in the background `O(1)`.
- **Space Complexity**: `O(1)`. Keeping track of the score requires a primitive integer field in the Session memory space.

### 2.6 Concurrency and Synchronization (Core Java Integration)
Because the `ProcessSuspiciousEvent` might be rapidly triggered (e.g., rapid alt-tabbing), the `CheatingScore` variable inside the `ExamSession` object must be declared `volatile` or updated within a `synchronized` block to ensure thread-safety and prevent race conditions when the values are analyzed.
