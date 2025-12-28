package com.kling.core.fsrs.handler;

import com.kling.core.fsrs.algorithm.Card;
import com.kling.core.fsrs.algorithm.Rating;

import static com.kling.core.fsrs.algorithm.Card.LEARNING_STATE;
import static com.kling.core.fsrs.algorithm.Card.REVIEW_STATE;

public class ReviewCardHandler extends CardHandler {
    protected ReviewCardHandler(Card card) {
        super(card);
    }

    @Override
    protected void handleState(Rating rating) {
        Card card = this.getCard();
        switch ( rating) {
            case EASY:
            case GOOD:
                card.learnState = REVIEW_STATE;
                break;
            case HARD:
                break;
            case AGAIN:
                this.getCard().learnState = LEARNING_STATE;
                break;
        }
    }
}
