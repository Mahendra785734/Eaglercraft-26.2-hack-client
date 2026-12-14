package net.nesyx.module.settings;

public final class BooleanSetting extends Setting<Boolean> {
    public BooleanSetting(String name, boolean value) {
        super(name, value);
    }

    @Override
    protected Boolean validate(Boolean value) {
        return value != null && value;
    }
}
