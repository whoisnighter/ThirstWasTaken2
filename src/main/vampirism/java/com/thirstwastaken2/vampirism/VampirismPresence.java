package com.thirstwastaken2.vampirism;

import com.thirstwastaken2.platform.Loader;
import com.thirstwastaken2.vampirism.platform.VampirismHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Whether the Vampirism installed is one the integration was written against. Names no Vampirism class:
 * the one it needs is looked up as a resource, which never loads it.
 */
final class VampirismPresence {
    private static final String MOD_ID = "vampirism";
    private static final Logger LOGGER = LoggerFactory.getLogger("thirstwastaken2");

    private VampirismPresence() { }

    static boolean isPresent() {
        if (!Loader.isModLoaded(MOD_ID)) return false;
        if (VampirismPresence.class.getClassLoader().getResource(VampirismHelper.CLASS_FILE) != null) return true;
        LOGGER.warn("A mod with id 'vampirism' is installed but {} is not in it; vampires will get thirsty",
                VampirismHelper.CLASS_FILE);
        return false;
    }
}
