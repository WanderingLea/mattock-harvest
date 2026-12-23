package dev.dsh.mattockharvest;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Captures ItemEntity (and ExperienceOrb) spawns synchronously created during Quark
 * SimpleHarvest / HoeHarvesting execution on the server thread and relocates them
 * directly to the harvesting player's tile (like vein mining).
 */
public final class HarvestDropMagnet {
    private static final class Frame {
        final ServerPlayer player; // null means inactive frame (skip magnet)
        final ServerLevel level;

        Frame(ServerPlayer player, ServerLevel level) {
            this.player = player;
            this.level = level;
        }
    }

    private static final Frame INACTIVE = new Frame(null, null);
    private static final ThreadLocal<Deque<Frame>> STACK = ThreadLocal.withInitial(ArrayDeque::new);

    public static void pushCapture(Player player, ItemStack tool) {
        Deque<Frame> stack = STACK.get();
        if (!(player instanceof ServerPlayer serverPlayer) || serverPlayer.m_5833_()) {
            stack.push(INACTIVE);
            return;
        }
        Level rawLevel = serverPlayer.m_9236_();
        if (!(rawLevel instanceof ServerLevel serverLevel)) {
            stack.push(INACTIVE);
            return;
        }
        try {
            if (!MattockHarvestConfig.ENABLE_DROP_MAGNET.get()) {
                stack.push(INACTIVE);
                return;
            }
            if (MattockHarvestConfig.MAGNET_ONLY_FOR_SUPPORTED_TOOLS.get()
                && !MattockHarvestHelper.isSupportedTool(tool)) {
                stack.push(INACTIVE);
                return;
            }
        } catch (Throwable ignored) {
            stack.push(INACTIVE);
            return;
        }

        stack.push(new Frame(serverPlayer, serverLevel));
    }

    public static void popCapture() {
        Deque<Frame> stack = STACK.get();
        if (!stack.isEmpty()) {
            stack.pop();
        }
        if (stack.isEmpty()) {
            STACK.remove();
        }
    }

    private static Frame currentActiveFrame() {
        Deque<Frame> stack = STACK.get();
        if (stack.isEmpty()) {
            return null;
        }
        for (Frame frame : stack) {
            if (frame.player != null && frame.level != null) {
                return frame;
            }
        }
        return null;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.loadedFromDisk() || event.isCanceled()) {
            return;
        }
        Frame ctx = currentActiveFrame();
        if (ctx == null) {
            return;
        }
        if (event.getLevel() != ctx.level || ctx.player.m_213877_()) {
            return;
        }

        Entity entity = event.getEntity();
        if (entity instanceof ItemEntity itemEntity) {
            double px = ctx.player.m_20185_();
            double py = ctx.player.m_20186_() + 0.25D;
            double pz = ctx.player.m_20189_();
            itemEntity.m_6034_(px, py, pz);
            itemEntity.m_20334_(0.0D, 0.0D, 0.0D);
            if (MattockHarvestConfig.ZERO_PICKUP_DELAY.get()) {
                itemEntity.m_32061_(); // setNoPickUpDelay
            }
        } else if (entity instanceof ExperienceOrb orb) {
            double px = ctx.player.m_20185_();
            double py = ctx.player.m_20186_() + 0.25D;
            double pz = ctx.player.m_20189_();
            orb.m_6034_(px, py, pz);
            orb.m_20334_(0.0D, 0.0D, 0.0D);
        }
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            // Safety guard in case a harvested block threw an uncaught exception before RETURN.
            STACK.remove();
        }
    }
}
