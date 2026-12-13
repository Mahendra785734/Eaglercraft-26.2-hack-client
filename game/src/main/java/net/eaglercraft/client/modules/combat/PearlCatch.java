package net.eaglercraft.client.modules.combat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Automatically reacts to nearby ender pearls by selecting and using a wind
 * charge, matching the behavior of the supplied PearlCatch module.
 *
 * Minecraft.tick() calls onTick() once per client tick. The public settings
 * below are exposed so a client settings screen can edit them.
 */
public class PearlCatch {

    // Settings (same defaults and ranges as the supplied module)
    public boolean enabled = false;
    public double catchDistance = 4.5;
    public boolean autoWindCharge = true;
    public boolean switchBack = true;
    public boolean onlyOwnPearls = true;

    private int previousSlot = -1;
    private boolean hasCaught = false;

    private final Minecraft mc = Minecraft.getInstance();

    public void onEnable() {
        previousSlot = -1;
        hasCaught = false;
    }

    /** Call once from the client's tick. */
    public void onTick() {
        if (!enabled || mc.player == null || mc.level == null) {
            return;
        }

        LocalPlayer player = mc.player;
        ClientLevel level = mc.level;

        // Reset swap state after the previous catch attempt.
        if (hasCaught) {
            if (switchBack && previousSlot != -1) {
                player.getInventory().setSelectedSlot(previousSlot);
                previousSlot = -1;
            }
            hasCaught = false;
            return;
        }

        // Scan loaded entities for incoming ender pearls.
        for (Entity entity : level.entitiesForRendering()) {
            if (entity instanceof ThrownEnderpearl pearl) {
                // Optional check to ignore pearls not thrown by this player.
                if (onlyOwnPearls && pearl.getOwner() != player) {
                    continue;
                }

                double distance = player.distanceTo(pearl);

                // Trigger when the pearl enters the configured radius.
                if (distance <= catchDistance && pearl.tickCount > 2) {
                    executeCatch(player, pearl);
                    break;
                }
            }
        }
    }

    private void executeCatch(LocalPlayer player, ThrownEnderpearl pearl) {
        if (!autoWindCharge) {
            return;
        }

        int windChargeSlot = findWindChargeSlot(player);
        if (windChargeSlot == -1) {
            return;
        }

        // Save current hotbar slot.
        previousSlot = player.getInventory().getSelectedSlot();
        player.getInventory().setSelectedSlot(windChargeSlot);

        // Aim at the pearl's current position.
        faceEntity(player, pearl);

        // Use the wind charge (right-click action).
        if (mc.gameMode != null) {
            mc.gameMode.useItem(player, InteractionHand.MAIN_HAND);
        }

        hasCaught = true;
    }

    private int findWindChargeSlot(LocalPlayer player) {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty() && stack.getItem() == Items.WIND_CHARGE) {
                return i;
            }
        }
        return -1;
    }

    private void faceEntity(LocalPlayer player, Entity target) {
        double diffX = target.getX() - player.getX();
        double diffY = (target.getY() + target.getEyeHeight() / 2.0)
                - player.getEyeY();
        double diffZ = target.getZ() - player.getZ();

        double distance = Math.sqrt(diffX * diffX + diffZ * diffZ);
        float yaw = (float) (Math.atan2(diffZ, diffX) * 180.0 / Math.PI) - 90.0F;
        float pitch = (float) -(Math.atan2(diffY, distance) * 180.0 / Math.PI);

        player.setYRot(yaw);
        player.setXRot(pitch);
    }
}
