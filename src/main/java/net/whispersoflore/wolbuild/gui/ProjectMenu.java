package net.whispersoflore.wolbuild.gui;

import net.kyori.adventure.text.format.NamedTextColor;
import net.whispersoflore.wolbuild.api.gui.MenuContext;
import net.whispersoflore.wolbuild.api.gui.WolMenu;
import net.whispersoflore.wolbuild.api.project.ProjectMembership;
import net.whispersoflore.wolbuild.api.project.ProjectRecord;
import net.whispersoflore.wolbuild.api.project.ProjectRole;
import net.whispersoflore.wolbuild.api.project.ProjectService;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * List/detail view for {@link ProjectService} (docs/features/Project-Sessions.md).
 * Shows every project the player is a member of, and -- on selecting one
 * -- its membership and the player's own role in it. No in-GUI membership
 * mutation (add/remove member): that needs picking a target player, which
 * this inventory-only GUI framework has no picker for; use
 * {@code /project addmember}/{@code /project removemember} instead. This
 * mirrors the same "no free-text/complex input in GUIs" constraint
 * documented on {@link SchematicMenu} and {@link AssetMenu}.
 */
public final class ProjectMenu implements WolMenu {

    public static final String ID = "project";

    private static final int[] LIST_SLOTS = {0, 1, 2, 3, 4, 5, 6, 7, 9, 10, 11, 12, 13, 14, 15, 16, 17};
    private static final int SLOT_BACK = 22;
    private static final int SLOT_CLOSE = 26;

    private static final int SLOT_DETAIL_INFO = 4;
    private static final int SLOT_DETAIL_ROLE = 13;
    private static final int[] MEMBER_SLOTS = {18, 19, 20, 21, 23, 24, 25};

    private final ProjectService projects;
    private final GuiManager gui;
    private final Map<UUID, UUID> selectedByPlayer = new HashMap<>();

    public ProjectMenu(ProjectService projects, GuiManager gui) {
        this.projects = projects;
        this.gui = gui;
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public String title() {
        return "Projects";
    }

    @Override
    public int size() {
        return 27;
    }

    @Override
    public String requiredPermission() {
        return "wolbuild.projects.view";
    }

    @Override
    public void render(MenuContext context, Inventory inventory, Player player) {
        inventory.clear();
        UUID selected = selectedByPlayer.get(player.getUniqueId());
        if (selected != null) {
            Optional<ProjectRecord> record = projects.get(selected);
            if (record.isPresent()) {
                renderDetail(inventory, player, record.get());
            } else {
                selectedByPlayer.remove(player.getUniqueId());
                renderList(inventory, player);
            }
        } else {
            renderList(inventory, player);
        }
        inventory.setItem(SLOT_BACK, MainMenu.button(Material.ARROW, "Back", NamedTextColor.GRAY, null));
        inventory.setItem(SLOT_CLOSE, MainMenu.button(Material.BARRIER, "Close", NamedTextColor.RED, null));
    }

    private void renderList(Inventory inventory, Player player) {
        List<ProjectRecord> owned = projects.listForMember(player.getUniqueId());
        for (int i = 0; i < LIST_SLOTS.length && i < owned.size(); i++) {
            ProjectRecord record = owned.get(i);
            Optional<ProjectRole> role = projects.roleOf(record.id(), player.getUniqueId());
            inventory.setItem(LIST_SLOTS[i], MainMenu.button(Material.BOOK, record.name(), NamedTextColor.AQUA,
                    "Status: " + record.status() + " -- your role: " + role.map(Enum::name).orElse("unknown")));
        }
    }

    private void renderDetail(Inventory inventory, Player player, ProjectRecord record) {
        Optional<ProjectRole> role = projects.roleOf(record.id(), player.getUniqueId());
        inventory.setItem(SLOT_DETAIL_INFO, MainMenu.button(Material.BOOK, record.name(), NamedTextColor.AQUA,
                "Owner: " + record.owner() + " -- Status: " + record.status()));
        inventory.setItem(SLOT_DETAIL_ROLE, MainMenu.button(Material.NAME_TAG, "Your role: " + role.map(Enum::name).orElse("unknown"),
                NamedTextColor.YELLOW,
                role.map(ProjectRole::canManageMembers).orElse(false) ? "You can manage membership" : "View-only membership"));

        List<ProjectMembership> members = projects.listMembers(record.id());
        for (int i = 0; i < MEMBER_SLOTS.length && i < members.size(); i++) {
            ProjectMembership membership = members.get(i);
            String name = Optional.ofNullable(Bukkit.getOfflinePlayer(membership.playerId()).getName())
                    .orElse(membership.playerId().toString());
            inventory.setItem(MEMBER_SLOTS[i], MainMenu.button(Material.PLAYER_HEAD, name, NamedTextColor.WHITE,
                    "Role: " + membership.role()));
        }
    }

    @Override
    public void handleClick(MenuContext context, int slot, Player player) {
        if (slot == SLOT_BACK) {
            if (selectedByPlayer.remove(player.getUniqueId()) == null) {
                gui.back(player);
            } else {
                refresh(context, player);
            }
            return;
        }
        if (slot == SLOT_CLOSE) {
            selectedByPlayer.remove(player.getUniqueId());
            gui.closeMenu(player);
            return;
        }

        if (selectedByPlayer.containsKey(player.getUniqueId())) {
            return; // detail view: only Back/Close are actionable
        }

        for (int i = 0; i < LIST_SLOTS.length; i++) {
            if (LIST_SLOTS[i] == slot) {
                List<ProjectRecord> owned = projects.listForMember(player.getUniqueId());
                if (i < owned.size()) {
                    selectedByPlayer.put(player.getUniqueId(), owned.get(i).id());
                    refresh(context, player);
                }
                return;
            }
        }
    }

    private void refresh(MenuContext context, Player player) {
        Inventory top = player.getOpenInventory().getTopInventory();
        if (top.getHolder() instanceof WolMenuHolder) {
            render(context, top, player);
        }
    }
}
