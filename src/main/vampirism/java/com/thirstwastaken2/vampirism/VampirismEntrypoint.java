package com.thirstwastaken2.vampirism;

import com.thirstwastaken2.platform.IntegrationEntrypoint;

/**
 * Run once the mod has initialized, on NeoForge and Forge, found by the annotation. It names no Vampirism
 * class and hands over to {@link VampireThirst} only after the presence check.
 */
@IntegrationEntrypoint
public final class VampirismEntrypoint implements Runnable {
    @Override
    public void run() {
        if (VampirismPresence.isPresent()) VampireThirst.install();
    }
}
