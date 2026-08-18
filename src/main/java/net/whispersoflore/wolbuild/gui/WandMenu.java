package net.whispersoflore.wolbuild.gui;

import net.kyori.adventure.text.format.NamedTextColor;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationDecision;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationRequest;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationService;
import net.whispersoflore.wolbuild.api.gui.MenuContext;
import net.whispersoflore.wolbuild.api.gui.Notification;
import net.whispersoflore.wolbuild.api.gui.NotificationSeverity;
import net.whispersoflore.wolbuild.api.gui.NotificationService;
import net.whispersoflore.wolbuild.api.gui.WolMenu;
import net.whispersoflore.wolbuild.api.wand.WandService;
import net.whispersoflore.wolbuild.api.wand.WandSettings;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import java.util.List;

/**
 * Selection Wand configuration (docs/features/WorldEdit-Tools.md "Wand
 * Configuration"). Item material is chosen from a small curated list
 * (clicking cycles to the next one) rather than free text -- same
 * limitation every other menu in this GUI framework already has.
 */
public final class WandMenu implements WolMenu {

    public static final String ID = "wand";

    private static final List<String> MATERIAL_CYCLE = List.of(
            "WOODEN_AXE", "STICK", "BLAZE_ROD", "DIAMOND_AXE", "GOLDEN_HOE");

    private static final int SLOT_GIVE = 10;
    private static final int SLOT_MATERIAL = 12;
    private static final int SLOT_SHOW_SELECTION = 13;
    private static final int SLOT_SHOW_COORDINATES = 14;
    private static final int SLOT_BACK = 22;
    private static final int SLOT_CLOSE = 26;

    private final WandService wand;
    private final AuthorizationService authorization;
    private final GuiManager gui;
    private final NotificationService notifications;

    public WandMenu(WandService wand, AuthorizationService authorization, GuiManager gui, NotificationService notifications) {
        this.wand = wand;
        this.authorization = authorization;
        this.gui = gui;
        this.notifications = notifications;
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public String title() {
        return "Selection Wand";
    }

    @Override
    public int size() {
        return 27;
    }

    @Override
    public String requiredPermission() {
        return "wolbuild.wand.use";
    }

    @Override
    public void render(MenuContext context, Inventory inventory, Player player) {
        inventory.clear();
        WandSettings settings = wand.settings();

        inventory.setItem(SLOT_GIVE, MainMenu.button(Material.matchMaterial(settings.material()) != null
                        ? Material.matchMaterial(settings.material()) : Material.WOODEN_AXE,
                "Give Wand", NamedTextColor.GREEN, "Left click: Position 1, Right click: Position 2"));
        inventory.setItem(SLOT_MATERIAL, MainMenu.button(Material.ANVIL, "Wand Item: " + settings.material(),
                NamedTextColor.AQUA, "Click to cycle"));
        inventory.setItem(SLOT_SHOW_SELECTION, MainMenu.button(Material.ENDER_EYE,
                "Show Selection: " + (settings.showSelection() ? "ON" : "OFF"),
                settings.showSelection() ? NamedTextColor.GREEN : NamedTextColor.RED, "Click to toggle"));
        inventory.setItem(SLOT_SHOW_COORDINATES, MainMenu.button(Material.COMPASS,
                "Show Coordinates: " + (settings.showCoordinates() ? "ON" : "OFF"),
                settings.showCoordinates() ? NamedTextColor.GREEN : NamedTextColor.RED, "Click to toggle"));

        inventory.setItem(SLOT_BACK, MainMenu.button(Material.ARROW, "Back", NamedTextColor.GRAY, null));
        inventory.setItem(SLOT_CLOSE, MainMenu.button(Material.BARRIER, "Close", NamedTextColor.RED, null));
    }

    @Override
    public void handleClick(MenuContext context, int slot, Player player) {
        switch (slot) {
            case SLOT_GIVE -> giveWand(player);
            case SLOT_MATERIAL -> updateIfAuthorized(context, player, s ->
                    new WandSettings(nextMaterial(s.material()), s.showSelection(), s.showCoordinates()));
            case SLOT_SHOW_SELECTION -> updateIfAuthorized(context, player, s ->
                    new WandSettings(s.material(), !s.showSelection(), s.showCoordinates()));
            case SLOT_SHOW_COORDINATES -> updateIfAuthorized(context, player, s ->
                    new WandSettings(s.material(), s.showSelection(), !s.showCoordinates()));
            case SLOT_BACK -> gui.back(player);
            case SLOT_CLOSE -> gui.closeMenu(player);
            default -> {
                // unassigned slot: no action
            }
        }
    }

    private void giveWand(Player player) {
        wand.giveWand(player);
        notifications.notify(player, Notification.of(NotificationSeverity.SUCCESS, "Wand given."));
    }

    private void updateIfAuthorized(MenuContext context, Player player, java.util.function.UnaryOperator<WandSettings> update) {
        AuthorizationDecision decision = authorization.authorize(
                new AuthorizationRequest(player.getUniqueId(), "wolbuild.wand.manage"));
        if (!decision.allowed()) {
            notifications.notify(player, Notification.of(NotificationSeverity.DENIAL, "You do not have permission to change the wand configuration."));
            return;
        }
        wand.updateSettings(update.apply(wand.settings()));
        refresh(context, player);
    }

    private void refresh(MenuContext context, Player player) {
        Inventory top = player.getOpenInventory().getTopInventory();
        if (top.getHolder() instanceof WolMenuHolder) {
            render(context, top, player);
        }
    }

    private static String nextMaterial(String current) {
        int index = MATERIAL_CYCLE.indexOf(current);
        return MATERIAL_CYCLE.get((index + 1) % MATERIAL_CYCLE.size());
    }
}
