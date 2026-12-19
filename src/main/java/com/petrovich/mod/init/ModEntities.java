package com.petrovich.mod.init;

import com.petrovich.mod.Reference;
import com.petrovich.mod.entity.EntityEmptyBottle;
import com.petrovich.mod.entity.EntityMutantMosquito;
import com.petrovich.mod.entity.EntityOrbitalBeam;
import com.petrovich.mod.entity.EntityPetrovich;
import com.petrovich.mod.entity.EntitySlipper;
import com.petrovich.mod.entity.EntityUncleMisha;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Biomes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.EntityEntryBuilder;

public class ModEntities {
    private static int nextId = 0;

    public static EntityEntry[] createEntries() {
        Biome[] overworldNight = new Biome[]{
                Biomes.PLAINS, Biomes.FOREST, Biomes.TAIGA, Biomes.SWAMPLAND,
                Biomes.DESERT, Biomes.SAVANNA, Biomes.BIRCH_FOREST, Biomes.ROOFED_FOREST,
                Biomes.EXTREME_HILLS, Biomes.JUNGLE
        };

        return new EntityEntry[]{
                EntityEntryBuilder.create()
                        .entity(EntityPetrovich.class)
                        .id(new ResourceLocation(Reference.MOD_ID, "petrovich"), nextId++)
                        .name(Reference.MOD_ID + ".petrovich")
                        .tracker(80, 3, true)
                        .egg(0x3B5998, 0xFFD700)
                        .build(),
                EntityEntryBuilder.create()
                        .entity(EntityUncleMisha.class)
                        .id(new ResourceLocation(Reference.MOD_ID, "uncle_misha"), nextId++)
                        .name(Reference.MOD_ID + ".uncle_misha")
                        .tracker(64, 3, true)
                        .egg(0x6E4B2A, 0x4C8C4A)
                        .spawn(EnumCreatureType.CREATURE, 6, 1, 1, Biomes.PLAINS, Biomes.DESERT, Biomes.SAVANNA, Biomes.TAIGA)
                        .build(),
                EntityEntryBuilder.create()
                        .entity(EntityMutantMosquito.class)
                        .id(new ResourceLocation(Reference.MOD_ID, "mutant_mosquito"), nextId++)
                        .name(Reference.MOD_ID + ".mutant_mosquito")
                        .tracker(64, 3, true)
                        .egg(0x2D1E2F, 0xC1292E)
                        .spawn(EnumCreatureType.MONSTER, 35, 1, 3, overworldNight)
                        .build(),
                EntityEntryBuilder.create()
                        .entity(EntityEmptyBottle.class)
                        .id(new ResourceLocation(Reference.MOD_ID, "empty_bottle"), nextId++)
                        .name(Reference.MOD_ID + ".empty_bottle")
                        .tracker(64, 10, true)
                        .build(),
                EntityEntryBuilder.create()
                        .entity(EntitySlipper.class)
                        .id(new ResourceLocation(Reference.MOD_ID, "slipper"), nextId++)
                        .name(Reference.MOD_ID + ".slipper")
                        .tracker(64, 10, true)
                        .build(),
                EntityEntryBuilder.create()
                        .entity(EntityOrbitalBeam.class)
                        .id(new ResourceLocation(Reference.MOD_ID, "orbital_beam"), nextId++)
                        .name(Reference.MOD_ID + ".orbital_beam")
                        .tracker(160, 1, false)
                        .build()
        };
    }
}
