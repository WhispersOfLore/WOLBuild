package net.whispersoflore.wolbuild.gui;

import net.kyori.adventure.text.format.NamedTextColor;
import net.whispersoflore.wolbuild.api.gui.MenuContext;
import net.whispersoflore.wolbuild.api.gui.Notification;
import net.whispersoflore.wolbuild.api.gui.NotificationSeverity;
import net.whispersoflore.wolbuild.api.gui.NotificationService;
import net.whispersoflore.wolbuild.api.gui.WolMenu;
import net.whispersoflore.wolbuild.api.integration.IntegrationHealth;
import net.whispersoflore.wolbuild.api.integration.IntegrationService;
import net.whispersoflore.wolbuild.api.wego.MappingResult;
import net.whispersoflore.wolbuild.api.wego.WeGoMapping;
import net.whispersoflore.wolbuild.api.wego.WeGoMappingService;
import net.whispersoflore.wolbuild.integrations.WeGoHook;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import java.util.List;

/**
 * Staff-facing view of {@link WeGoMappingService} (docs/features/WeGo-Integration.md).
 * Admin tooling, not a builder feature -- gated behind {@code wolbuild.admin}
 * exactly like every {@link WeGoMappingService} method (Phase 9's leak-
 * prevention requirement). Read + click-to-remove only: defining a new
 * mapping needs five structured fields (external type/id, local type/id,
 * authority mode), which is a job for {@code /wego define}, not a click --
 * same "no free-text input in GUIs" constraint documented on
 * {@link SchematicMenu}/{@link AssetMenu}/{@link ProjectMenu}.
 */
public final class WeGoMenu implements WolMenu {

    public static final String ID = "wego";

    private static final int SLOT_HEALTH = 4;
    private static final int[] LIST_SLOTS = {9, 10, 11, 12, 13, 14, 15, 16, 17};
    private static final int SLOT_BACK = 22;
    private static final int SLOT_CLOSE = 26;

    private final WeGoMappingService mappings;
    private final IntegrationService integrations;
    private final GuiManager gui;
    private final NotificationService notifications;

    public WeGoMenu(WeGoMappingService mappings, IntegrationService integrations, GuiManager gui, NotificationService notifications) {
        this.mappings = mappings;
        this.integrations = integrations;
        this.gui = gui;
        this.notifications = notifications;
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public String title() {
        return "WeGo Mappings";
    }

    @Override
    public int size() {
        return 27;
    }

    @Override
    public String requiredPermission() {
        return "wolbuild.admin";
    }

    @Override
    public void render(MenuContext context, Inventory inventory, Player player) {
        inventory.clear();
        boolean healthy = integrations.status(WeGoHook.ID)
                .map(status -> status.health() == IntegrationHealth.AVAILABLE)
                .orElse(false);
        inventory.setItem(SLOT_HEALTH, MainMenu.button(Material.ENDER_EYE, healthy ? "WeGo: Available" : "WeGo: Not Installed",
                healthy ? NamedTextColor.GREEN : NamedTextColor.GRAY,
                "Mapping records work regardless of live WeGo presence"));

        List<WeGoMapping> list = mappings.list(player);
        for (int i = 0; i < LIST_SLOTS.length && i < list.size(); i++) {
            WeGoMapping mapping = list.get(i);
            inventory.setItem(LIST_SLOTS[i], MainMenu.button(Material.NAME_TAG,
                    mapping.externalType() + ":" + mapping.externalId(), NamedTextColor.LIGHT_PURPLE,
                    "-> " + mapping.localType() + ":" + mapping.localId() + " (" + mapping.authorityMode()
                            + ") -- click to remove"));
        }

        inventory.setItem(SLOT_BACK, MainMenu.button(Material.ARROW, "Back", NamedTextColor.GRAY, null));
        inventory.setItem(SLOT_CLOSE, MainMenu.button(Material.BARRIER, "Close", NamedTextColor.RED, null));
    }

    @Override
    public void handleClick(MenuContext context, int slot, Player player) {
        switch (slot) {
            case SLOT_BACK -> gui.back(player);
            case SLOT_CLOSE -> gui.closeMenu(player);
            default -> handleMappingClick(context, slot, player);
        }
    }

    private void handleMappingClick(MenuContext context, int slot, Player player) {
        for (int i = 0; i < LIST_SLOTS.length; i++) {
            if (LIST_SLOTS[i] != slot) {
                continue;
            }
            List<WeGoMapping> list = mappings.list(player);
            if (i < list.size()) {
                MappingResult result = mappings.remove(player, list.get(i).id());
                notifications.notify(player, Notification.of(
                        result.success() ? NotificationSeverity.SUCCESS : NotificationSeverity.WARNING,
                        result.success() ? "Mapping removed." : result.reasonCode() + ": " + result.message()));
                refresh(context, player);
            }
            return;
        }
    }

    private void refresh(MenuContext context, Player player) {
        Inventory top = player.getOpenInventory().getTopInventory();
        if (top.getHolder() instanceof WolMenuHolder) {
            render(context, top, player);
        }
    }
}
