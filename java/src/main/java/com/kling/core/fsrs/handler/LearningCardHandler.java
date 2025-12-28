package com.kling.core.fsrs.handler;

import com.kling.core.fsrs.algorithm.Card;
import com.kling.core.fsrs.algorithm.Rating;

import static com.kling.core.fsrs.algorithm.Card.*;

public class LearningCardHandler extends CardHandler {

    protected LearningCardHandler(Card card) {
        super(card);
    }

    public void handleState(Rating rating) {
        Card card = this.getCard();
        switch (rating) {
            case EASY:
                card.learnState = REVIEW_STATE;
            case GOOD:
                card.learnState = BEFORE_REVIEW_STATE;
                break;
            case HARD:
                break;
            case AGAIN:
                card.learnState = LEARNING_STATE;
                break;
        }

    }
}
