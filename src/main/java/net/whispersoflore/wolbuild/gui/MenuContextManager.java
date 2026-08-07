package net.whispersoflore.wolbuild.gui;

import net.whispersoflore.wolbuild.api.gui.MenuContext;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Pure in-memory per-player GUI context registry -- the same shape as
 * {@code BuilderSessionManager}. No permission, rendering, or Bukkit event
 * concerns here; {@link GuiManager} composes this with those.
 */
public final class MenuContextManager {

    private final Map<UUID, MenuContext> contexts = new ConcurrentHashMap<>();

    public Optional<MenuContext> get(UUID playerId) {
        return Optional.ofNullable(contexts.get(playerId));
    }

    public void put(MenuContext context) {
        contexts.put(context.player(), context);
    }

    public Optional<MenuContext> remove(UUID playerId) {
        return Optional.ofNullable(contexts.remove(playerId));
    }
}
