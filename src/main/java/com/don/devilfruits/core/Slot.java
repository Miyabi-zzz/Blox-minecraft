package com.don.devilfruits.core;

/** Cac o chieu va moc Mastery mo khoa. */
public enum Slot {
    Z(1), X(25), C(50), V(100), F(150);

    public final int requiredMastery;

    Slot(int requiredMastery) { this.requiredMastery = requiredMastery; }
}
