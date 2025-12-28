package com.kling.core.fsrs;

import com.kling.core.fsrs.algorithm.Card;
import com.kling.core.fsrs.algorithm.Rating;
import com.kling.core.fsrs.algorithm.SpacedRepetition;
import com.kling.core.fsrs.handler.CardHandler;


public class Processor {

    public static void choose(Card card, Rating rating){
        CardHandler cardHandler = CardHandler.invoke(card);
        cardHandler.handle(rating);
        SpacedRepetition.run(card);
    }

}
