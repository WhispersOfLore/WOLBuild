package net.whispersoflore.wolbuild.gui;

import net.whispersoflore.wolbuild.api.gui.MenuContext;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MenuContextManagerTest {

    @Test
    void putThenGetReturnsTheStoredContext() {
        MenuContextManager manager = new MenuContextManager();
        UUID player = UUID.randomUUID();
        MenuContext context = MenuContext.open(player, "main", null);

        manager.put(context);

        assertEquals(context, manager.get(player).orElseThrow());
    }

    @Test
    void getIsEmptyForAnUnknownPlayer() {
        MenuContextManager manager = new MenuContextManager();

        assertTrue(manager.get(UUID.randomUUID()).isEmpty());
    }

    @Test
    void removeReturnsAndClearsTheStoredContext() {
        MenuContextManager manager = new MenuContextManager();
        UUID player = UUID.randomUUID();
        manager.put(MenuContext.open(player, "main", null));

        assertTrue(manager.remove(player).isPresent());

        assertTrue(manager.get(player).isEmpty());
    }

    @Test
    void putReplacesAnExistingContextForTheSamePlayer() {
        MenuContextManager manager = new MenuContextManager();
        UUID player = UUID.randomUUID();
        manager.put(MenuContext.open(player, "main", null));

        manager.put(MenuContext.open(player, "builder", "main"));

        assertEquals("builder", manager.get(player).orElseThrow().menuId());
    }
}
