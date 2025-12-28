package com.kling.core.fsrs.algorithm;

import cn.hutool.json.JSONUtil;
import lombok.Data;

@Data
public class Card {

    public static Integer NEW_STATE = 0;
    public static Integer LEARNING_STATE = 1;
    public static Integer BEFORE_REVIEW_STATE = 2;
    public static Integer REVIEW_STATE = 3;

    /**
     * 0: new, 1: learning, 2: beforeReview 3: review
     */
    public Integer learnState;

    public CustomData customData;

    public Integer good_interval;

    public Integer easy_interval;

    public Integer hard_interval;

    public Integer elapsedDays;

    private void init(){
        SpacedRepetition.run(this);
        this.learnState = LEARNING_STATE;
    }

    public Card() {
        this.learnState = NEW_STATE;
        this.customData = new CustomData();
        init();
    }

    @Override
    public String toString() {
        return JSONUtil.toJsonStr(this);
    }
}
