package com.thirstwastaken2.vampirism.platform;

import net.minecraft.world.entity.player.Player;

/** Vampirism's own answer to whether a player is a vampire, known on the server and to the player's client. */
public final class VampirePlayers {
    private VampirePlayers() { }

    public static boolean isVampire(Player player) {
        //? if >=26.1 {
        return de.teamlapen.vampirism.common.util.Helper.isVampire(player);
        //?} else
        //return de.teamlapen.vampirism.util.Helper.isVampire(player);
    }
}
