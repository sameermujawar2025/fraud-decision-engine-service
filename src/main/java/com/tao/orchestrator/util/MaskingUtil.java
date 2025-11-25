package com.tao.orchestrator.util;

public class MaskingUtil {
    public static String maskCard(String card) {
        if (card == null || card.length() < 4) return card;
        int len = card.length();
        String last4 = card.substring(len - 4);
        return "XXXX-XXXX-XXXX-" + last4;
    }
}
