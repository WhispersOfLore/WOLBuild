package net.whispersoflore.wolbuild.gui;

import net.kyori.adventure.text.Component;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationDecision;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationRequest;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationService;
import net.whispersoflore.wolbuild.api.events.MenuCloseEvent;
import net.whispersoflore.wolbuild.api.events.MenuOpenEvent;
import net.whispersoflore.wolbuild.api.gui.GuiService;
import net.whispersoflore.wolbuild.api.gui.MenuContext;
import net.whispersoflore.wolbuild.api.gui.Notification;
import net.whispersoflore.wolbuild.api.gui.NotificationSeverity;
import net.whispersoflore.wolbuild.api.gui.NotificationService;
import net.whispersoflore.wolbuild.api.gui.WolMenu;
import net.whispersoflore.wolbuild.core.WolLogger;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import java.util.Optional;
import java.util.UUID;

/**
 * The real {@link GuiService} implementation (ADR-003). Composes menu
 * registration, per-player context tracking, permission re-checking, and
 * notification dispatch. {@link #handleClick}/{@link #handleClose} are
 * called by {@link WolInventoryListener}, the thin Bukkit-event adapter --
 * kept separate so the actual decision logic here is testable with plain
 * {@code (Player, int)} arguments, no real {@code InventoryClickEvent}
 * construction needed.
 */
public final class GuiManager implements GuiService {

    private final MenuRegistry registry;
    private final MenuContextManager contexts;
    private final AuthorizationService authorization;
    private final NotificationService notifications;
    private final Server server;
    private final WolLogger logger;

    public GuiManager(MenuRegistry registry, MenuContextManager contexts, AuthorizationService authorization,
                       NotificationService notifications, Server server, WolLogger logger) {
        this.registry = registry;
        this.contexts = contexts;
        this.authorization = authorization;
        this.notifications = notifications;
        this.server = server;
        this.logger = logger;
    }

    @Override
    public void openMenu(Player player, String menuId) {
        openMenu(player, menuId, null);
    }

    @Override
    public void openMenu(Player player, String menuId, String returnRoute) {
        Optional<WolMenu> menuOpt = registry.get(menuId);
        if (menuOpt.isEmpty()) {
            logger.warn("Attempted to open unknown menu: " + menuId);
            return;
        }
        WolMenu menu = menuOpt.get();

        AuthorizationDecision decision = authorization.authorize(
                new AuthorizationRequest(player.getUniqueId(), menu.requiredPermission()));
        if (!decision.allowed()) {
            notifications.notify(player, Notification.of(NotificationSeverity.DENIAL, "You do not have permission to open that menu."));
            return;
        }

        WolMenuHolder holder = new WolMenuHolder(player.getUniqueId(), menuId);
        Inventory inventory = server.createInventory(holder, menu.size(), Component.text(menu.title()));
        holder.setInventory(inventory);

        MenuContext context = MenuContext.open(player.getUniqueId(), menuId, returnRoute);
        menu.render(context, inventory, player);
        contexts.put(context);

        player.openInventory(inventory);
        server.getPluginManager().callEvent(new MenuOpenEvent(player, menuId));
    }

    @Override
    public void closeMenu(Player player) {
        player.closeInventory();
    }

    @Override
    public void back(Player player) {
        Optional<MenuContext> current = contexts.get(player.getUniqueId());
        if (current.isEmpty()) {
            return;
        }
        String returnRoute = current.get().returnRoute();
        if (returnRoute == null) {
            closeMenu(player);
            return;
        }
        openMenu(player, returnRoute);
    }

    @Override
    public Optional<MenuContext> activeContext(UUID playerId) {
        return contexts.get(playerId);
    }

    /** Called by {@link WolInventoryListener} for every click inside a WOLBuild menu. */
    public void handleClick(Player player, int slot) {
        Optional<MenuContext> contextOpt = contexts.get(player.getUniqueId());
        if (contextOpt.isEmpty()) {
            return;
        }
        MenuContext context = contextOpt.get();

        Optional<WolMenu> menuOpt = registry.get(context.menuId());
        if (menuOpt.isEmpty()) {
            contexts.remove(player.getUniqueId());
            return;
        }
        WolMenu menu = menuOpt.get();

        // Re-checked on every click, not only at open time (docs/ui/Main-Menu.md:
        // "Render actions from capability and permission snapshots, then recheck on click").
        AuthorizationDecision decision = authorization.authorize(
                new AuthorizationRequest(player.getUniqueId(), menu.requiredPermission()));
        if (!decision.allowed()) {
            notifications.notify(player, Notification.of(NotificationSeverity.DENIAL, "Permission changed; closing menu."));
            closeMenu(player);
            return;
        }

        if (slot < 0 || slot >= menu.size()) {
            return;
        }

        menu.handleClick(context, slot, player);
    }

    /** Called by {@link WolInventoryListener} whenever a WOLBuild menu's inventory closes. */
    public void handleClose(Player player) {
        contexts.remove(player.getUniqueId())
                .ifPresent(context -> server.getPluginManager().callEvent(
                        new MenuCloseEvent(player.getUniqueId(), context.menuId())));
    }
}
