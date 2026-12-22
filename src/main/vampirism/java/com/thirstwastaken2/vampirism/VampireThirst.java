package com.thirstwastaken2.vampirism;

import com.thirstwastaken2.data.ThirstManager;
import com.thirstwastaken2.vampirism.platform.VampirePlayers;

/** Exempts vampires from thirst: they live on blood (issue #77). Loaded only with Vampirism installed. */
final class VampireThirst {
    private VampireThirst() { }

    static void install() {
        ThirstManager.setThirstless(VampirePlayers::isVampire);
    }
}
