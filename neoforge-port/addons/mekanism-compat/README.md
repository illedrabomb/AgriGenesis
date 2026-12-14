# AgriGenesis - Mekanism Compatibility

Separate optional addon for NeoForge 1.21.1. Requires AgriGenesis 1.1.1-beta.5 and Mekanism 10.7.19 (the `Mekanism-1.21.1-10.7.19.85.jar` release). Install on both client and dedicated server.

- Crusher: one AgriGenesis genetic seed -> one Mekanism Bio Fuel.
- Enrichment Chamber: one AgriGenesis genetic seed -> one Bone Meal.

Both machines **consume the entire genetic seed**, including its genetics, analysis and original-seed provenance. This includes valuable 10/10/10 seeds. The recipes accept all genetic seed variants equally; no genetic values are transferred to the output. Each process is in a different machine so both outputs are selectable. The output amounts are initial balancing values, subject to playtesting.

The Crusher recipe is consistent with Mekanism's own seed -> Bio Fuel processing. The bone meal recipe is an AgriGenesis compatibility recipe, not a built-in Mekanism fertilizer or Garden Cloche. Other datapacks or mods may introduce overlapping recipes. This addon does not automate planting or farming and does not include Mekanism itself.

## Validation (2026-12-14)

The 1.1.1-beta.5 addon JAR built with the two recipes, metadata, MIT license and credits. SHA-256: `b934300a7dc85d02804ced3c006448de792ff136cba37e3ad4627f594524c24c`. Mekanism 10.7.19.85 was obtained from Modrinth and its SHA-512 verified. A separate local NeoForge 21.1.265 server with AgriGenesis beta.5, Mekanism and this addon started successfully without recipe parse errors.

A temporary server-start probe, preserved in `verification/MekanismProbe.java` and **not bundled** in the production addon or core, retrieved both actual Mekanism recipe objects by ID. With an analyzed 10/10/10 carrot genetic seed it verified each recipe accepts the full stack and returns one matching output; stone was rejected. This checks recipe loading and evaluation, not the physical Crusher or Enrichment Chamber, energy, sided item transfer, JEI or player experience. These still require gameplay tests. The isolated world was kept in `D:/local-agent/minecraft/agrigenesis-mekanism-beta5-server`; the probe output was observed in the run console. The diagnostic class was removed from the temporary core compilation output after the server stopped.
