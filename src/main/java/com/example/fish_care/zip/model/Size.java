package com.example.fish_care.zip.model;

public enum Size {
    SMALL (3),
    MEDIUM (7),
    LARGE (12);

    private final int maxFishNum;

    Size(int maxFishNum) {
        this.maxFishNum = maxFishNum;
    }

    public int  getMaxFishNum() { return maxFishNum; }
}
