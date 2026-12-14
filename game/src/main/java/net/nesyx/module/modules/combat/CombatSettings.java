package net.nesyx.module.modules.combat;

import net.nesyx.module.Category;
import net.nesyx.module.Module;
import net.nesyx.module.settings.BooleanSetting;
import net.nesyx.module.settings.ModeSetting;
import net.nesyx.module.settings.NumberSetting;

/**
 * Settings container for the Nesyx combat category.
 * This module exposes configurable values only; it does not automate attacks.
 */
public final class CombatSettings extends Module {
    public final NumberSetting range =
            addSetting(new NumberSetting("Range", 3.5, 1.0, 6.0, 0.1));
    public final NumberSetting delay =
            addSetting(new NumberSetting("Delay (ms)", 100.0, 50.0, 1000.0, 10.0));
    public final NumberSetting cps =
            addSetting(new NumberSetting("CPS display", 10.0, 1.0, 20.0, 1.0));
    public final ModeSetting targetMode =
            addSetting(new ModeSetting("Target mode", "Single", "Single", "Nearest"));
    public final BooleanSetting players =
            addSetting(new BooleanSetting("Players", true));
    public final BooleanSetting mobs =
            addSetting(new BooleanSetting("Mobs", false));

    public CombatSettings() {
        super("Combat Settings", Category.COMBAT);
    }
}
