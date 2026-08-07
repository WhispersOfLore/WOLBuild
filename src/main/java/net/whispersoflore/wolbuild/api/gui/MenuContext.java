package net.whispersoflore.wolbuild.api.gui;

import java.util.UUID;

/**
 * Per-player GUI navigation state (docs/ui/Main-Menu.md: {@code MenuContext
 * {player, projectId, returnRoute, revision}}). Immutable snapshot,
 * replaced wholesale on every navigation -- same pattern as
 * {@code BuilderSession}. Expires on disconnect/context change per the doc;
 * "expiry" here means the tracking manager simply drops it, there is no
 * lingering expired entry.
 *
 * @param menuId      the currently open menu's {@link WolMenu#id()}
 * @param projectId   nullable placeholder; Projects don't exist until Phase 8
 * @param returnRoute nullable; the menu id {@link GuiService#back} navigates to
 * @param revision    bumped on every navigation; diagnostic/audit bookkeeping
 */
public record MenuContext(UUID player, String menuId, String projectId, String returnRoute, long revision) {

    public static MenuContext open(UUID player, String menuId, String returnRoute) {
        return new MenuContext(player, menuId, null, returnRoute, 1L);
    }

    public MenuContext navigateTo(String newMenuId, String newReturnRoute) {
        return new MenuContext(player, newMenuId, projectId, newReturnRoute, revision + 1);
    }
}
