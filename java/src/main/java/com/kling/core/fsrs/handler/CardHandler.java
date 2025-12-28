package com.kling.core.fsrs.handler;

import com.kling.core.fsrs.algorithm.Card;
import com.kling.core.fsrs.algorithm.CustomData;
import com.kling.core.fsrs.algorithm.Rating;
import lombok.Getter;

import static com.kling.core.fsrs.algorithm.Card.*;

public abstract class CardHandler {

    /**
     * 0: new, 1: learning, 2: beforeReview 3: review
     */



    @Getter
    private Card card;


    protected CardHandler(Card card) {
        this.card = card;
    }

    public static CardHandler invoke(Card card) {

        Integer learnState = card.learnState;
        if (learnState == NEW_STATE) {
            return new NewCardHandler(card);
        } else if (learnState == LEARNING_STATE) {
            return new LearningCardHandler(card);
        } else if (learnState == BEFORE_REVIEW_STATE) {
            return new ReviewCardHandler(card);
        } else if (learnState == REVIEW_STATE) {
            return new ReviewCardHandler(card);
        }
        throw new UnsupportedOperationException("非法参数");
    }

    public void handle(Rating rating) {
        this.handleParam(rating);
        this.handleState(rating);
    }

    private void handleParam(Rating rating) {
        CustomData customData = card.customData;
        switch (rating) {
            case EASY:
                customData.again.d = customData.easy.d;
                customData.again.s = customData.easy.s;
                break;
            case GOOD:
                customData.again.d = customData.good.d;
                customData.again.s = customData.good.s;
                break;
            case HARD:
                customData.again.d = customData.hard.d;
                customData.again.s = customData.hard.s;
                break;
            case AGAIN:
                break;

        }
    }


    protected abstract void handleState(Rating rating);

}
