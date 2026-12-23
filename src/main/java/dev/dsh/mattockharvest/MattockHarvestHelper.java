package dev.dsh.mattockharvest;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraftforge.common.TierSortingRegistry;
import slimeknights.tconstruct.library.materials.IMaterialRegistry;
import slimeknights.tconstruct.library.materials.MaterialRegistry;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.materials.definition.MaterialVariant;
import slimeknights.tconstruct.library.tools.definition.module.material.ToolPartsHook;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.MaterialNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.part.IToolPart;
import slimeknights.tconstruct.library.tools.stat.ToolStats;
import slimeknights.tconstruct.library.utils.HarvestTiers;
import slimeknights.tconstruct.tools.stats.HeadMaterialStats;

import java.util.List;
import java.util.Optional;

public final class MattockHarvestHelper {
    private static volatile boolean loggedError = false;

    private MattockHarvestHelper() {}

    /**
     * Returns true if the given stack is a configured, unbroken Tinkers' tool (default: tconstruct:mattock).
     */
    public static boolean isSupportedTool(ItemStack stack) {
        if (stack == null || stack.m_41619_()) {
            return false;
        }
        try {
            if (!MattockHarvestConfig.ENABLED.get()) {
                return false;
            }
            Item item = stack.m_41720_();
            if (!(item instanceof IModifiable)) {
                return false;
            }
            ResourceLocation key = BuiltInRegistries.f_257033_.m_7981_(item);
            if (key == null) {
                return false;
            }
            String id = key.toString();
            List<? extends String> allowed = MattockHarvestConfig.SUPPORTED_TOOLS.get();
            if (allowed == null || !allowed.contains(id)) {
                return false;
            }
            ToolStack tool = ToolStack.from(stack);
            return !tool.isBroken();
        } catch (Throwable t) {
            logOnce("isSupportedTool", t);
            return false;
        }
    }

    /**
     * Resolves Quark's harvest radius for a supported Tinkers' tool based on its head material mining tier.
     * Returns -1 if not applicable (caller should keep Quark's original range).
     */
    public static int resolveHarvestRadius(ItemStack stack) {
        if (!isSupportedTool(stack)) {
            return -1;
        }
        try {
            ToolStack tool = ToolStack.from(stack);
            Tier headTier = resolveHeadMiningTier(tool);
            int rank = computeTierRank(headTier);
            return switch (rank) {
                case 0 -> MattockHarvestConfig.WOOD_TIER_RADIUS.get();
                case 1 -> MattockHarvestConfig.STONE_TIER_RADIUS.get();
                case 2 -> MattockHarvestConfig.IRON_TIER_RADIUS.get();
                case 3 -> MattockHarvestConfig.DIAMOND_TIER_RADIUS.get();
                default -> MattockHarvestConfig.NETHERITE_TIER_RADIUS.get();
            };
        } catch (Throwable t) {
            logOnce("resolveHarvestRadius", t);
            return -1;
        }
    }

    private static Tier resolveHeadMiningTier(ToolStack tool) {
        if (MattockHarvestConfig.INCLUDE_MODIFIER_HARVEST_TIER.get()) {
            Tier statTier = tool.getStats().get(ToolStats.HARVEST_TIER);
            if (statTier != null) {
                return statTier;
            }
        }

        Tier resolved = null;
        if (MaterialRegistry.isFullyLoaded()) {
            IMaterialRegistry registry = MaterialRegistry.getInstance();
            List<IToolPart> parts = ToolPartsHook.parts(tool.getDefinition());
            MaterialNBT materials = tool.getMaterials();
            MattockHarvestConfig.HeadTierAggregation mode = MattockHarvestConfig.HEAD_TIER_AGGREGATION.get();

            int count = Math.min(parts.size(), materials.size());
            for (int i = 0; i < count; i++) {
                IToolPart part = parts.get(i);
                if (!HeadMaterialStats.ID.equals(part.getStatType())) {
                    continue;
                }
                MaterialVariant variant = materials.get(i);
                MaterialId matId = variant.getVariant().getId();
                Optional<HeadMaterialStats> statsOpt = registry.getMaterialStats(matId, HeadMaterialStats.ID);
                if (statsOpt.isEmpty()) {
                    continue;
                }
                Tier partTier = statsOpt.get().tier();
                if (partTier == null) {
                    continue;
                }
                if (mode == MattockHarvestConfig.HeadTierAggregation.PRIMARY) {
                    return partTier;
                }
                if (resolved == null) {
                    resolved = partTier;
                } else if (mode == MattockHarvestConfig.HeadTierAggregation.MIN) {
                    resolved = HarvestTiers.min(resolved, partTier);
                } else {
                    resolved = HarvestTiers.max(resolved, partTier);
                }
            }
        }

        if (resolved != null) {
            return resolved;
        }
        Tier fallback = tool.getStats().get(ToolStats.HARVEST_TIER);
        return fallback != null ? fallback : Tiers.WOOD;
    }

    /**
     * Maps a Forge/Vanilla Tier to a canonical rank:
     *   0 = Wood / Gold (below Stone)
     *   1 = Stone
     *   2 = Iron
     *   3 = Diamond
     *   4 = Netherite and above
     */
    private static int computeTierRank(Tier tier) {
        if (tier == null) {
            return 0;
        }
        if (TierSortingRegistry.isTierSorted(tier)) {
            List<Tier> sorted = TierSortingRegistry.getSortedTiers();
            int idx = sorted.indexOf(tier);
            if (idx >= 0) {
                int netheriteIdx = sorted.indexOf(Tiers.NETHERITE);
                if (netheriteIdx >= 0 && idx >= netheriteIdx) return 4;
                int diamondIdx = sorted.indexOf(Tiers.DIAMOND);
                if (diamondIdx >= 0 && idx >= diamondIdx) return 3;
                int ironIdx = sorted.indexOf(Tiers.IRON);
                if (ironIdx >= 0 && idx >= ironIdx) return 2;
                int stoneIdx = sorted.indexOf(Tiers.STONE);
                if (stoneIdx >= 0 && idx >= stoneIdx) return 1;
                return 0;
            }
        }
        int level = tier.m_6609_(); // Tier.getLevel()
        if (level >= 4) return 4;
        if (level == 3) return 3;
        if (level == 2) return 2;
        if (level == 1) return 1;
        return 0;
    }

    private static void logOnce(String where, Throwable t) {
        if (!loggedError) {
            loggedError = true;
            MattockHarvestMod.LOGGER.warn("[MattockHarvest] Error in {}: {}", where, t.toString());
        }
    }
}
