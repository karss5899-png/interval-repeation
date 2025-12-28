package com.kling.core.fsrs.handler;

import com.kling.core.fsrs.algorithm.Card;
import com.kling.core.fsrs.algorithm.Rating;

import static com.kling.core.fsrs.algorithm.Card.LEARNING_STATE;
import static com.kling.core.fsrs.algorithm.Card.REVIEW_STATE;

public class BeforeReviewCardHandler extends CardHandler {

    protected BeforeReviewCardHandler(Card card) {
        super(card);
    }

    public void handleState(Rating rating) {
        Card card = this.getCard();
        switch (rating) {
            case EASY:
            case GOOD:
                card.learnState = REVIEW_STATE;
                break;
            case HARD:
                break;
            case AGAIN:
                card.learnState = LEARNING_STATE;
                break;
        }

    }
}
