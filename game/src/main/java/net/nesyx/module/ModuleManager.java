package net.nesyx.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ModuleManager {
    private final List<Module> modules = new ArrayList<>();

    public void register(Module module) {
        if (module == null) throw new IllegalArgumentException("module cannot be null");
        if (getModule(module.getName()) != null) {
            throw new IllegalArgumentException("Duplicate module: " + module.getName());
        }
        modules.add(module);
    }

    public Module getModule(String name) {
        for (Module module : modules) {
            if (module.getName().equalsIgnoreCase(name)) return module;
        }
        return null;
    }

    public List<Module> getModules() {
        return Collections.unmodifiableList(modules);
    }

    public void tick() {
        for (Module module : modules) {
            if (module.isEnabled()) module.tick();
        }
    }
}
