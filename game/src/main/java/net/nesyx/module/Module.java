package net.nesyx.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.nesyx.module.settings.Setting;

public abstract class Module {
    private final String name;
    private final Category category;
    private final List<Setting<?>> settings = new ArrayList<>();
    private boolean enabled;

    protected Module(String name, Category category) {
        this.name = name;
        this.category = category;
    }

    public final String getName() { return name; }
    public final Category getCategory() { return category; }
    public final boolean isEnabled() { return enabled; }
    public final List<Setting<?>> getSettings() {
        return Collections.unmodifiableList(settings);
    }

    protected final <T extends Setting<?>> T addSetting(T setting) {
        settings.add(setting);
        return setting;
    }

    public final void setEnabled(boolean enabled) {
        if (this.enabled == enabled) return;
        this.enabled = enabled;
        if (enabled) onEnable();
        else onDisable();
    }

    public final void toggle() { setEnabled(!enabled); }

    protected void onEnable() { }
    protected void onDisable() { }
    public void tick() { }
}
