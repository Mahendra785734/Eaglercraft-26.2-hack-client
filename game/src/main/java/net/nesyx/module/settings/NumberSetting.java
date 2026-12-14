package net.nesyx.module.settings;

public final class NumberSetting extends Setting<Double> {
    private final double min;
    private final double max;
    private final double step;

    public NumberSetting(String name, double value, double min, double max, double step) {
        super(name, value);
        if (min > max || step <= 0) throw new IllegalArgumentException("Invalid number setting bounds");
        this.min = min;
        this.max = max;
        this.step = step;
        setValue(value);
    }

    public double getMin() { return min; }
    public double getMax() { return max; }
    public double getStep() { return step; }

    @Override
    protected Double validate(Double value) {
        if (value == null) return min;
        double clamped = Math.max(min, Math.min(max, value));
        double stepped = min + Math.round((clamped - min) / step) * step;
        return Math.max(min, Math.min(max, stepped));
    }
}
