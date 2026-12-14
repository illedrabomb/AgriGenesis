# AgriGenesis - MineColonies Compatibility

Experimental separate addon for NeoForge 1.21.1, AgriGenesis 1.1.1-beta.5 and MineColonies 1.1.1420-1.21.1. Install matching builds on both client and server. This initial version is intended to let a MineColonies farmer detect and harvest **already planted** mature crops inside Crop Sticks using AgriGenesis's normal harvest rules. The sticks and genetic plant remain; ordinary output enters the farmer inventory, with excess dropped into the world.

It does not yet plant genetic seeds, place Crop Sticks, select individual genetic variants in the field UI, automate crossbreeding, or handle legacy physical gourd fruit. The farmer still follows MineColonies field assignment, phases and work schedule. Other MineColonies versions are not supported until checked. Existing planted genetics must never be treated as ordinary interchangeable seed items.

Build requires the exact MineColonies jar plus its dependencies locally under `neoforge-port/test-mods`; these jars are compile-only and are not bundled. Real colony gameplay must be verified separately; startup and compilation do not prove farmer behavior.

## Validation (2026-12-14)

The addon built against the local MineColonies 1.1.1420-1.21.1 jars, with compile-only dependencies; the resulting JAR contains no MineColonies classes and includes the license. Its SHA-256 is `12f574c874336c2d57cc0ab2d1d4f8762875058c32254c295c965b6441d3f5cc`. An isolated NeoForge 21.1.265 server with MineColonies, its required local dependencies, AgriGenesis beta.5 and this addon started on localhost:25581. The temporary, unbundled `verification/MineColoniesProbe.java` forced the exact farmer AI class to load and confirmed that the four mixin handlers were applied. The temporary probe class was removed from the core build output and the isolated server was stopped. The normal server remained untouched.

This validates startup and mixin application only. No actual citizen, field stage, harvesting, full inventory, unloaded chunk, mixed plants or gourd was exercised. In particular, verify that a field reaches the planted/harvest phase when the farmer cannot plant these seeds; successful startup does not establish that the worker will visit an already planted field. Any unexpectedly destructive behavior blocks release.
