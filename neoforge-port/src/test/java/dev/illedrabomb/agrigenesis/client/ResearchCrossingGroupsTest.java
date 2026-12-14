package dev.illedrabomb.agrigenesis.client;
import dev.illedrabomb.agrigenesis.content.ResearchBookData.MutationHint;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class ResearchCrossingGroupsTest {
    @Test void reversedParentsAndDuplicateChildrenAreGroupedWithoutUnlockingOthers() {
        var hints = List.of(new MutationHint("a","b","c"), new MutationHint("b","a","d"),
                new MutationHint("b","a","c"), new MutationHint("a","b","secret"));
        var groups = ResearchCrossingGroups.forSpecies("c", hints, Set.of("c","d"));
        assertEquals(1, groups.size());
        assertEquals(List.of("c","d"), groups.getFirst().children());
    }
    @Test void unrelatedPairIsExcluded() {
        assertTrue(ResearchCrossingGroups.forSpecies("x", List.of(new MutationHint("a","b","c")), Set.of("c")).isEmpty());
    }
    @Test void liveCatalogueRestoresOwnRecipeWithoutRevealingUnknownChildren() {
        var plants = List.of("minecraft:a", "minecraft:b", "minecraft:c", "minecraft:secret").stream()
                .map(id -> new dev.illedrabomb.agrigenesis.data.PlantConditionsView.Entry(id, List.of(),
                        dev.illedrabomb.agrigenesis.data.PlantRequirements.defaultFarmland(),
                        dev.illedrabomb.agrigenesis.data.PlantConditionsView.SiteRule.NONE)).toList();
        var rules = new dev.illedrabomb.agrigenesis.data.PlantConditionsView(plants, List.of(
                new dev.illedrabomb.agrigenesis.data.MutationDefinition("minecraft:c", "minecraft:a", "minecraft:b", .5),
                new dev.illedrabomb.agrigenesis.data.MutationDefinition("minecraft:secret", "minecraft:a", "minecraft:b", .5)));
        var found = ResearchCrossingGroups.forSpecies("minecraft:c", List.of(), Set.of("minecraft:c"), rules);
        assertEquals(1, found.size());
        assertEquals(List.of("minecraft:c"), found.getFirst().children());
        assertTrue(ResearchCrossingGroups.forSpecies("minecraft:c", List.of(), Set.of("minecraft:c"),
                new dev.illedrabomb.agrigenesis.data.PlantConditionsView(List.of(), List.of())).isEmpty());
    }
}
