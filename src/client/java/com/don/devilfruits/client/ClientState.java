package com.don.devilfruits.client;

import com.don.devilfruits.net.Network;

/** Ban sao chi de hien thi; server moi la nguon dung. */
final class ClientState {
    static Network.Sync data;
    static final int[] cooldowns = new int[5];
    static boolean combat;

    static void accept(Network.Sync s) {
        data = s;
        System.arraycopy(s.cooldowns(), 0, cooldowns, 0, Math.min(cooldowns.length, s.cooldowns().length));
    }

    static void tick(boolean paused) {
        if (paused) return;
        for (int i = 0; i < cooldowns.length; i++) if (cooldowns[i] > 0) cooldowns[i]--;
    }

    static void clear() {
        data = null;
        combat = false;
    }
}
