package com.kling.core.fsrs.algorithm;

import java.util.HashMap;
import java.util.Map;


public class SpacedRepetition
{


    private final static Map<String, Object> deckParams = new HashMap<String, Object>() {
        {
            // FSRS4Anki 的默认参数用于全局
            this.put("deckName", "global config for FSRS4Anki");
            // 权重参数数组
            this.put("w", new double[]{
                    0.212, 1.2931, 2.3065, 8.2956, 6.4133, 0.8334, 3.0194,
                    0.001, 1.8722, 0.1666, 0.796, 1.4835, 0.0614, 0.2629,
                    1.6483, 0.6014, 1.8729, 0.5425, 0.0912, 0.0658, 0.1542
            });
            // 用户的全局自定义参数
            this.put("requestRetention", 0.9); // 推荐设置：0.75 ~ 0.95
            this.put("maximumInterval", 36500);
        }
    };
    private final static double[] w = (double[]) deckParams.get("w");
    private final static Double requestRetention = (double) deckParams.get("requestRetention");
    private final static int maximumInterval = (int) deckParams.get("maximumInterval");
    private final static Double DECAY = -w[20];
    private final static Double FACTOR = Math.pow(0.9, (1 / DECAY)) - 1;


    public static void run(Card card) {
        CustomData customData = card.getCustomData();
        if (isNew(card)) {
            init_states(card);
            int good_interval = next_interval(customData.good.s);
            // easy的间隔天数至少要比good多一天
            int easy_interval = Math.max(next_interval(customData.easy.s), good_interval + 1);
            card.good_interval = good_interval;
            card.easy_interval = easy_interval;
        } else if (is_learning(card)) {
            double last_d = customData.again.d;
            double last_s = customData.again.s;
            customData.again.d = next_difficulty(last_d, Rating.AGAIN);
            customData.again.s = next_short_term_stability(last_s, Rating.AGAIN);
            customData.hard.d = next_difficulty(last_d, Rating.HARD);
            customData.hard.s = next_short_term_stability(last_s, Rating.HARD);
            customData.good.d = next_difficulty(last_d, Rating.GOOD);
            customData.good.s = next_short_term_stability(last_s, Rating.GOOD);
            customData.easy.d = next_difficulty(last_d, Rating.EASY);
            customData.easy.s = next_short_term_stability(last_s, Rating.EASY);
            int good_interval = next_interval(customData.good.s);
            int easy_interval = Math.max(next_interval(customData.easy.s), good_interval + 1);
            card.good_interval = good_interval;
            card.easy_interval = easy_interval;
        } else if (is_review(card)) {


            int interval = card.elapsedDays;
            double last_d = customData.again.d;
            double last_s = customData.again.s;
            double retrievability = forgetting_curve(interval, last_s);

            customData.again.d = next_difficulty(last_d, Rating.AGAIN);
            customData.again.s = next_forget_stability(last_d, last_s, retrievability);
            customData.hard.d = next_difficulty(last_d, Rating.HARD);
            customData.hard.s = next_recall_stability(last_d, last_s, retrievability, Rating.HARD);
            customData.good.d = next_difficulty(last_d, Rating.GOOD);
            customData.good.s = next_recall_stability(last_d, last_s, retrievability, Rating.GOOD);
            customData.easy.d = next_difficulty(last_d, Rating.EASY);
            customData.easy.s = next_recall_stability(last_d, last_s, retrievability, Rating.EASY);
            int hard_interval = next_interval(customData.hard.s);
            int good_interval = next_interval(customData.good.s);
            int easy_interval = next_interval(customData.easy.s);
            hard_interval = Math.min(hard_interval, good_interval);
            good_interval = Math.max(good_interval, hard_interval + 1);
            easy_interval = Math.max(easy_interval, good_interval + 1);
            card.hard_interval = hard_interval;
            card.good_interval = good_interval;
            card.easy_interval = easy_interval;
        }
    }

    private static boolean isNew(Card card) {
        return  card.learnState == Card.NEW_STATE;
    }

    private static boolean is_learning(Card card) {
        return card.learnState == Card.LEARNING_STATE || card.learnState == Card.BEFORE_REVIEW_STATE;
    }

    private static boolean is_review(Card card) {
        return card.learnState == Card.REVIEW_STATE;
    }


    private static void init_states(Card card) {
        CustomData customData = card.getCustomData();
        customData.again.d = init_difficulty(Rating.AGAIN);
        customData.again.s = init_stability(Rating.AGAIN);
        customData.hard.d = init_difficulty(Rating.HARD);
        customData.hard.s = init_stability(Rating.HARD);
        customData.good.d = init_difficulty(Rating.GOOD);
        customData.good.s = init_stability(Rating.GOOD);
        customData.easy.d = init_difficulty(Rating.EASY);
        customData.easy.s = init_stability(Rating.EASY);
    }

    private static double init_difficulty(Rating r) {
        return new Decimal(constrain_difficulty(w[4] - Math.exp(w[5] * (r.val - 1)) + 1)).toFixed(2).val();
    }

    private static double next_difficulty(double d, Rating r) {
        double delta_d = -w[6] * (r.val - 3);
        double next_d = d + linear_damping(delta_d, d);
        return constrain_difficulty(mean_reversion(init_difficulty(Rating.EASY), next_d));
    }

    private static double linear_damping(double delta_d, double old_d) {
        return delta_d * (10 - old_d) / 9;
    }

    private static double next_short_term_stability(double s, Rating r) {
        double sinc = Math.exp(w[17] * (r.val - 3 + w[18])) * Math.pow(s, -w[19]);
        if (r.val >= 3) {
            sinc = Math.max(sinc, 1);
        }
        return new Decimal(s * sinc).toFixed(2).val();
    }

    /**
     * 均值回归
     *
     * @param init
     * @param current
     * @return
     */
    private static double mean_reversion(double init, double current) {
        return w[7] * init + (1 - w[7]) * current;
    }

    /**
     * 限制难度在 1 ~ 10 之间
     *
     * @param difficulty 难 度
     * @return 难 度
     */
    private static double constrain_difficulty(double difficulty) {
        return Decimal.min(Decimal.max(new Decimal(difficulty).toFixed(2), 1), 10).val();
    }

    private static double init_stability(Rating r) {
        return Decimal.max(w[r.val - 1], 0.1).toFixed(2).val();
    }

    private static int next_interval(double stability) {
        double new_interval = apply_fuzz(stability / FACTOR * (Math.pow(requestRetention, 1 / DECAY) - 1));
        return (int) Math.min(Math.max(Math.round(new_interval), 1), maximumInterval);
    }

    private static double forgetting_curve(int elpased_days, double stability) {
        return Math.pow(1 + FACTOR * elpased_days / stability, DECAY);
    }

    private static double next_forget_stability(double d, double s, double r) {
        double sMin = s / Math.exp(w[17] * w[18]);
        return new Decimal(Math.min(w[11] * Math.pow(d, -w[12]) *
                (Math.pow(s + 1, w[13]) - 1) *
                Math.exp((1 - r) * w[14]), sMin)).toFixed(2).val();
    }

    private static double next_recall_stability(double d, double s, double r, Rating rating) {
        double hardPenalty = rating == Rating.HARD ? w[15] : 1;
        double easyBonus = rating == Rating.EASY ? w[16] : 1;
        return new Decimal(s * (1 + Math.exp(w[8]) *
                (11 - d) *
                Math.pow(s, -w[9]) *
                (Math.exp((1 - r) * w[10]) - 1) *
                hardPenalty *
                easyBonus)).toFixed(2).val();
    }

    /**
     * 模糊因子，免得复习天数堆在一天，暂时不实现，因为意义不大，正常情况下会经常背一天玩一天
     *
     * @param ivl
     * @return
     */
    private static double apply_fuzz(double ivl) {
        return ivl;
    }


}
