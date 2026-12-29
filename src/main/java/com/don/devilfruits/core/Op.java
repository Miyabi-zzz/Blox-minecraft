package com.don.devilfruits.core;

import java.util.ArrayList;
import java.util.List;

/** Mot thanh phan cua chieu, vi du "bolt 22 7 burn" hoac "nova@aim 2 3 burn". */
public record Op(String kind, boolean atAim, double[] num, String word) {
    public static List<Op> parse(String text) {
        List<Op> ops = new ArrayList<>();
        for (String part : text.split("\\+")) {
            String[] t = part.trim().split(" ");
            boolean aim = t[0].endsWith("@aim");
            String kind = aim ? t[0].substring(0, t[0].length() - 4) : t[0];
            double[] num = new double[3];
            String word = "none";
            int n = 0;
            for (int i = 1; i < t.length; i++) {
                if (Character.isDigit(t[i].charAt(0))) num[n++] = Double.parseDouble(t[i]);
                else word = t[i];
            }
            ops.add(new Op(kind, aim, num, word));
        }
        return ops;
    }
}
