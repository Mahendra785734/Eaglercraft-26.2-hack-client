package net.eaglercraft.client.modules.combat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Triple hotbar-slot swap sequence for Minecraft 26.2.
 *
 * Call onAttackTrigger() from the client's attack-input hook and onTick()
 * once per client tick. The public configuration fields are intended to be
 * exposed by the client's module/settings UI.
 */
public class TripleAttributeSwap {

    private final Minecraft mc = Minecraft.getInstance();

    // Module settings
    public boolean enabled = false;
    public double reach = 3.5;
    public int swapDelayTicks = 1;
    public boolean packetSwap = true;
    public boolean autoAttack = true;
    public boolean returnToFirst = true;

    // Hotbar slots (0-indexed)
    public int slotOne = 0;
    public int slotTwo = 1;
    public int slotThree = 2;

    // Internal state
    private int stage = 0;
    private int tickCounter = 0;
    private int originalSlot = -1;

    /**
     * Call when the player initiates an attack.
     */
    public void onAttackTrigger() {
        if (!enabled || mc.player == null || mc.level == null) {
            return;
        }

        if (!isValidTargetInReach(reach)) {
            return;
        }

        originalSlot = mc.player.getInventory().getSelectedSlot();
        stage = 1;
        tickCounter = 0;

        if (swapDelayTicks == 0) {
            executeSameTickSwap();
        }
    }

    /**
     * Call once from the client's end-of-tick hook.
     */
    public void onTick() {
        if (!enabled || stage == 0 || mc.player == null) {
            return;
        }

        if (tickCounter < swapDelayTicks) {
            tickCounter++;
            return;
        }

        tickCounter = 0;

        switch (stage) {
            case 1:
                switchSlot(slotOne);
                stage = 2;
                break;
            case 2:
                switchSlot(slotTwo);
                stage = 3;
                break;
            case 3:
                switchSlot(slotThree);
                if (autoAttack) {
                    performAttack();
                }
                stage = returnToFirst ? 4 : 0;
                break;
            case 4:
                switchSlot(originalSlot != -1 ? originalSlot : slotOne);
                stage = 0;
                break;
            default:
                stage = 0;
                break;
        }
    }

    /**
     * Executes all three swaps in the same tick when swapDelayTicks is zero.
     */
    private void executeSameTickSwap() {
        switchSlot(slotOne);
        switchSlot(slotTwo);
        switchSlot(slotThree);

        if (autoAttack) {
            performAttack();
        }

        if (returnToFirst) {
            switchSlot(originalSlot != -1 ? originalSlot : slotOne);
        }

        stage = 0;
    }

    private void switchSlot(int slot) {
        if (mc.player == null || slot < 0 || slot > 8) {
            return;
        }

        if (packetSwap) {
            ClientPacketListener connection = mc.getConnection();
            if (connection != null) {
                connection.send(new ServerboundSetCarriedItemPacket(slot));
            }
        } else {
            mc.player.getInventory().setSelectedSlot(slot);
        }
    }

    private void performAttack() {
        if (mc.player == null || mc.gameMode == null) {
            return;
        }

        HitResult hitResult = mc.hitResult;
        if (hitResult instanceof EntityHitResult entityHitResult) {
            Entity target = entityHitResult.getEntity();
            mc.gameMode.attack(mc.player, target);
            mc.player.swing(InteractionHand.MAIN_HAND);
        }
    }

    private boolean isValidTargetInReach(double maxReach) {
        if (mc.player == null) {
            return false;
        }

        HitResult hitResult = mc.hitResult;
        if (!(hitResult instanceof EntityHitResult entityHitResult)) {
            return false;
        }

        Entity target = entityHitResult.getEntity();
        if (!(target instanceof LivingEntity) || !target.isAlive()) {
            return false;
        }

        return mc.player.distanceTo(target) <= maxReach;
    }
}
