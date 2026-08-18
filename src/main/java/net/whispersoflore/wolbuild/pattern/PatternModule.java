package net.whispersoflore.wolbuild.pattern;

import net.whispersoflore.wolbuild.api.pattern.PatternService;
import net.whispersoflore.wolbuild.core.Module;
import net.whispersoflore.wolbuild.core.ServiceRegistry;

import java.io.File;

/**
 * The Pattern Library module (docs/features/WorldEdit-Tools.md). Requires
 * nothing but a data folder -- unlike Builder/Schematic it has no WorldEdit
 * or authorization dependency of its own (permission checks for
 * create/update/delete happen at the command/GUI boundary, same as
 * Favorites/Recents), so it always enables.
 */
public final class PatternModule implements Module {

    private final File dataFolder;

    public PatternModule(File dataFolder) {
        this.dataFolder = dataFolder;
    }

    @Override
    public String id() {
        return "pattern";
    }

    @Override
    public String name() {
        return "Pattern Library";
    }

    @Override
    public void enable(ServiceRegistry services) {
        PatternManager manager = new PatternManager(new PatternFileStore(dataFolder));
        services.register(PatternService.class, manager);
    }

    @Override
    public void disable() {
        // Every mutation is persisted immediately; nothing to flush here.
    }
}
