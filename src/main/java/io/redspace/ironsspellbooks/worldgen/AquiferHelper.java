package io.redspace.ironsspellbooks.worldgen;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import java.util.Set;

@EventBusSubscriber
public class AquiferHelper {
    static final Set<Identifier> structuresToTrack;
    private static final Set<Structure> structuresInterruptingAquifers;
    private static volatile boolean cached = false;

    static {
        structuresToTrack = new ObjectOpenHashSet<>();
        structuresInterruptingAquifers = new ObjectOpenHashSet<>();
        structuresToTrack.add(IronsSpellbooks.id("ice_spider_den"));
    }

    public static void registerTrackedStructure(Identifier resourceLocation) {
        structuresToTrack.add(resourceLocation);
    }

    public static Set<Structure> getOrCacheStructures(StructureManager registryAccess) {
        if (!cached) {
            synchronized (structuresInterruptingAquifers) {
                var registry = registryAccess.registryAccess().lookupOrThrow(Registries.STRUCTURE);
                for (Identifier r : structuresToTrack) {
                    var str = registry.getOptional(r).orElse(null);
                    if (str != null) {
                        structuresInterruptingAquifers.add(str);
                    }
                }
                cached = true;
            }
        }
        return structuresInterruptingAquifers;
    }

    @SubscribeEvent
    public static void clearCache(ServerStoppedEvent event) {
        // each server builds its own Structure instances
        synchronized (structuresInterruptingAquifers) {
            structuresInterruptingAquifers.clear();
            cached = false;
        }
    }
}
