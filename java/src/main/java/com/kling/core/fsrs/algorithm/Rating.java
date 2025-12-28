package com.kling.core.fsrs.algorithm;

public enum Rating {
    AGAIN(1),
    HARD(2),
    GOOD(3),
    EASY(4);

    public final int val;

    Rating(int value) {
        this.val = value;
    }
}