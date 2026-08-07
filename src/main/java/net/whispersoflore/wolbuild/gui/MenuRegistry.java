package net.whispersoflore.wolbuild.gui;

import net.whispersoflore.wolbuild.api.gui.WolMenu;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Registers {@link WolMenu}s by id (ADR-003: "GUI should remain modular for
 * future menus" -- later phases register Asset Browser, Schematic Browser,
 * Project UI, etc. here without touching {@link GuiManager}).
 */
public final class MenuRegistry {

    private final Map<String, WolMenu> menus = new LinkedHashMap<>();

    public void register(WolMenu menu) {
        if (menus.containsKey(menu.id())) {
            throw new IllegalStateException("Menu already registered: " + menu.id());
        }
        menus.put(menu.id(), menu);
    }

    public Optional<WolMenu> get(String id) {
        return Optional.ofNullable(menus.get(id));
    }
}
