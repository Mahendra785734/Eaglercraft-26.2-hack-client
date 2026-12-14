package net.nesyx.module.settings;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class ModeSetting extends Setting<String> {
    private final List<String> modes;

    public ModeSetting(String name, String initialValue, String... modes) {
        super(name, initialValue);
        if (modes == null || modes.length == 0) {
            throw new IllegalArgumentException("At least one mode is required");
        }
        this.modes = Collections.unmodifiableList(Arrays.asList(modes.clone()));
        setValue(initialValue);
    }

    public List<String> getModes() { return modes; }

    @Override
    protected String validate(String value) {
        return value != null && modes.contains(value) ? value : modes.get(0);
    }
}
