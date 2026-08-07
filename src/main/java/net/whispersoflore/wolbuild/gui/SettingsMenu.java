package net.whispersoflore.wolbuild.gui;

import net.kyori.adventure.text.format.NamedTextColor;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationRequest;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationService;
import net.whispersoflore.wolbuild.api.gui.MenuContext;
import net.whispersoflore.wolbuild.api.gui.WolMenu;
import net.whispersoflore.wolbuild.api.integration.IntegrationHealth;
import net.whispersoflore.wolbuild.api.integration.IntegrationService;
import net.whispersoflore.wolbuild.integrations.WeGoHook;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

/**
 * Read-only account status panel (docs/ui/Main-Menu.md main-menu entry
 * "Settings"). There is no persisted player-preferences system anywhere in
 * this codebase (no phase built one), so this deliberately doesn't invent
 * one -- it shows the player's own permission-derived capability, computed
 * live through the existing {@link AuthorizationService}, exactly the
 * "use existing AuthorizationService, do not invent new permission
 * systems" instruction for this layer. Nothing here is mutable; the only
 * actionable slots are Back/Close.
 */
public final class SettingsMenu implements WolMenu {

    public static final String ID = "settings";

    private static final int SLOT_BUILDER = 10;
    private static final int SLOT_SCHEMATICS = 11;
    private static final int SLOT_ASSETS = 12;
    private static final int SLOT_PROJECTS = 13;
    private static final int SLOT_ADMIN = 14;
    private static final int SLOT_WEGO = 15;
    private static final int SLOT_BACK = 22;
    private static final int SLOT_CLOSE = 26;

    private final AuthorizationService authorization;
    private final IntegrationService integrations;
    private final GuiManager gui;

    public SettingsMenu(AuthorizationService authorization, IntegrationService integrations, GuiManager gui) {
        this.authorization = authorization;
        this.integrations = integrations;
        this.gui = gui;
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public String title() {
        return "Settings";
    }

    @Override
    public int size() {
        return 27;
    }

    @Override
    public String requiredPermission() {
        return "wolbuild.use";
    }

    @Override
    public void render(MenuContext context, Inventory inventory, Player player) {
        inventory.clear();
        inventory.setItem(SLOT_BUILDER, capability(player, "Builder Mode", "wolbuild.builder.mode"));
        inventory.setItem(SLOT_SCHEMATICS, capability(player, "Save Schematics", "wolbuild.schematics.save"));
        inventory.setItem(SLOT_ASSETS, capability(player, "Manage Assets", "wolbuild.assets.manage"));
        inventory.setItem(SLOT_PROJECTS, capability(player, "Create Projects", "wolbuild.projects.create"));
        inventory.setItem(SLOT_ADMIN, capability(player, "Administration", "wolbuild.admin"));

        boolean weGoHealthy = integrations.status(WeGoHook.ID)
                .map(status -> status.health() == IntegrationHealth.AVAILABLE)
                .orElse(false);
        inventory.setItem(SLOT_WEGO, MainMenu.button(Material.ENDER_EYE, "WeGo Integration",
                weGoHealthy ? NamedTextColor.GREEN : NamedTextColor.GRAY,
                weGoHealthy ? "Installed and healthy" : "Not installed"));

        inventory.setItem(SLOT_BACK, MainMenu.button(Material.ARROW, "Back", NamedTextColor.GRAY, null));
        inventory.setItem(SLOT_CLOSE, MainMenu.button(Material.BARRIER, "Close", NamedTextColor.RED, null));
    }

    private org.bukkit.inventory.ItemStack capability(Player player, String label, String permission) {
        boolean allowed = authorization.authorize(new AuthorizationRequest(player.getUniqueId(), permission)).allowed();
        return MainMenu.button(allowed ? Material.LIME_DYE : Material.GRAY_DYE, label,
                allowed ? NamedTextColor.GREEN : NamedTextColor.GRAY, allowed ? "Allowed" : "Not permitted");
    }

    @Override
    public void handleClick(MenuContext context, int slot, Player player) {
        switch (slot) {
            case SLOT_BACK -> gui.back(player);
            case SLOT_CLOSE -> gui.closeMenu(player);
            default -> {
                // read-only capability rows: no action
            }
        }
    }
}
