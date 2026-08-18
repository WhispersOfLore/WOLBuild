package net.whispersoflore.wolbuild.wand;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.whispersoflore.wolbuild.api.builder.BuilderOperationRequest;
import net.whispersoflore.wolbuild.api.builder.BuilderResult;
import net.whispersoflore.wolbuild.api.builder.BuilderService;
import net.whispersoflore.wolbuild.api.wand.WandService;
import net.whispersoflore.wolbuild.api.worldedit.BlockPosition;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;

/**
 * Routes wand clicks to {@link BuilderService} (docs/features/WorldEdit-Tools.md
 * "Wand"). Left click sets position 1, right click sets position 2 --
 * WorldEdit's own convention, kept here rather than made configurable this
 * phase (see {@link WandService} javadoc). Only reacts to WOLBuild's own
 * tagged wand item ({@link WandService#isWand}); every other interaction is
 * left untouched. Position setting still goes through {@link BuilderService#submitOperation},
 * so it inherits the exact same session/permission/event gating as every
 * other builder operation -- a wand click with no active Builder session
 * fails exactly like clicking "Select" in {@code BuilderMenu} would.
 * <p>
 * Sends feedback with a plain {@code player.sendMessage} rather than
 * {@code NotificationService} deliberately: this is a raw gameplay listener,
 * not a GUI component, and {@code WandModule} registers before
 * {@code GuiModule} (docs/ARCHITECTURE.md dependency rule: "Modules should
 * not directly depend on other modules") -- taking a GUI-framework
 * dependency here would invert that order for no real benefit.
 */
public final class WandListener implements Listener {

    private final BuilderService builder;
    private final WandService wand;

    public WandListener(BuilderService builder, WandService wand) {
        this.builder = builder;
        this.wand = wand;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.LEFT_CLICK_BLOCK && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        if (!wand.isWand(event.getItem())) {
            return;
        }
        Block clicked = event.getClickedBlock();
        if (clicked == null) {
            return;
        }
        event.setCancelled(true);

        Player player = event.getPlayer();
        BlockPosition position = toBlockPosition(clicked.getLocation());
        boolean settingFirst = event.getAction() == Action.LEFT_CLICK_BLOCK;
        BuilderOperationRequest request = settingFirst
                ? BuilderOperationRequest.setPosition1(position)
                : BuilderOperationRequest.setPosition2(position);

        BuilderResult result = builder.submitOperation(player, request);
        report(player, settingFirst, position, result);
    }

    private void report(Player player, boolean settingFirst, BlockPosition position, BuilderResult result) {
        if (!result.success()) {
            player.sendMessage(Component.text(
                    result.reasonCode() + (result.message() != null ? ": " + result.message() : ""),
                    NamedTextColor.RED));
            return;
        }
        String label = settingFirst ? "Position 1" : "Position 2";
        String message = wand.settings().showCoordinates()
                ? label + " set to " + position.x() + ", " + position.y() + ", " + position.z()
                : label + " set.";
        player.sendMessage(Component.text(message, NamedTextColor.AQUA));
    }

    private static BlockPosition toBlockPosition(Location location) {
        return new BlockPosition(location.getWorld().getName(), location.getBlockX(), location.getBlockY(), location.getBlockZ());
    }
}
