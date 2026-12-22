# src/main/vampirism: vampires have no thirst

[Vampirism](https://modrinth.com/mod/vampirism) (mod id `vampirism`, package `de.teamlapen.vampirism`).
Asked for in [#77](https://github.com/whoisnighter/ThirstWasTaken2/issues/77).

**Built on `1.21.1-neoforge`, `26.1.x-neoforge` and `1.20.1-forge`**, every build it has.

`VampirismEntrypoint` runs through `IntegrationEntrypoint`, asks `VampirismPresence`, and hands
`Helper.isVampire(Player)` to core's `ThirstManager.setThirstless`. Core asks it in
`ThirstManager.hasThirst`, which every gate on `ThirstData.enabled()` goes through: drain, damage,
sprinting, drinking, healing and the HUD. Nothing is written to `ThirstData`, so a cured player goes on
from the bar they had. `vampiresNeverThirst` turns it off; the switch is on the Thirst page only with
Vampirism installed.

Vampirism 2.0 moved `Helper` to `common.util`; the two branches are in `platform/`. No mixins.

`VampirismPresence` looks the class up as a resource and loads nothing. It warns, and vampires get
thirsty, if a later build moves it again.

Off in `runClient` by default: uncomment its `runClientMod` line. In game,
[vampirism.jsonl](../../../tools/agent/integrations/vampirism.jsonl) checks a human, a vampire and the
cured player, with `/vampirism level`.
