package com.cameronesposito.attentify.models;

public class FocusSession {
    public String presetName;
    public long startedAtEpochMs;
    public long durationMs;
    public FocusSession(String presetName, long startedAtEpochMs, long durationMs) {
        this.presetName = presetName;
        this.startedAtEpochMs = startedAtEpochMs;
        this.durationMs = durationMs;
    }
}