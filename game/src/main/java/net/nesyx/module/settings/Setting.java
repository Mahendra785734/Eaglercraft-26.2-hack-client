package net.nesyx.module.settings;

public abstract class Setting<T> {
    private final String name;
    private T value;

    protected Setting(String name, T initialValue) {
        this.name = name;
        this.value = initialValue;
    }

    public final String getName() { return name; }
    public final T getValue() { return value; }

    public void setValue(T value) {
        this.value = validate(value);
    }

    protected T validate(T value) { return value; }
}
