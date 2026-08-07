package net.whispersoflore.wolbuild.integrations;

import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.EmptyClipboardException;
import com.sk89q.worldedit.IncompleteRegionException;
import com.sk89q.worldedit.LocalSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.WorldEditException;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.extent.clipboard.BlockArrayClipboard;
import com.sk89q.worldedit.extent.clipboard.Clipboard;
import com.sk89q.worldedit.extent.clipboard.io.BuiltInClipboardFormat;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardReader;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardWriter;
import com.sk89q.worldedit.function.operation.ForwardExtentCopy;
import com.sk89q.worldedit.function.operation.Operation;
import com.sk89q.worldedit.function.operation.Operations;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.regions.Region;
import com.sk89q.worldedit.session.ClipboardHolder;
import com.sk89q.worldedit.world.World;
import net.whispersoflore.wolbuild.api.worldedit.BlockPosition;
import net.whispersoflore.wolbuild.api.worldedit.OperationResult;
import net.whispersoflore.wolbuild.api.worldedit.PasteOptions;
import net.whispersoflore.wolbuild.api.worldedit.RegionBounds;
import net.whispersoflore.wolbuild.api.worldedit.WorldEditService;
import org.bukkit.entity.Player;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Optional;

/**
 * The real {@link WorldEditService} implementation (ADR-005, docs/references/WorldEdit.md).
 * The only class in WOLBuild that imports WorldEdit's own API. Deliberately
 * separate from {@link WorldEditHook}: {@code WOLBuildBootstrap} only
 * constructs this class after {@link WorldEditHook#probe} already reported
 * WorldEdit {@code AVAILABLE} -- see {@link WorldEditHook}'s class comment
 * for why that split is required, not stylistic.
 * <p>
 * Every method translates WorldEdit's checked exceptions (and any
 * unexpected runtime failure) into {@link OperationResult}/{@code Optional}
 * -- no WorldEdit type or exception ever reaches a caller.
 */
public final class WorldEditAdapter implements WorldEditService {

    @Override
    public boolean isAvailable() {
        return true;
    }

    @Override
    public Optional<RegionBounds> currentSelection(Player player) {
        try {
            com.sk89q.worldedit.entity.Player actor = BukkitAdapter.adapt(player);
            LocalSession session = WorldEdit.getInstance().getSessionManager().get(actor);
            return Optional.of(toBounds(session.getSelection(actor.getWorld())));
        } catch (IncompleteRegionException e) {
            return Optional.empty();
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }

    @Override
    public OperationResult copySelectionToClipboard(Player player) {
        try {
            com.sk89q.worldedit.entity.Player actor = BukkitAdapter.adapt(player);
            LocalSession session = WorldEdit.getInstance().getSessionManager().get(actor);
            World world = actor.getWorld();
            Region region = session.getSelection(world);

            BlockArrayClipboard clipboard = new BlockArrayClipboard(region);
            clipboard.setOrigin(region.getMinimumPoint());
            try (EditSession editSession = WorldEdit.getInstance().newEditSession(world)) {
                ForwardExtentCopy copy = new ForwardExtentCopy(editSession, region, clipboard, region.getMinimumPoint());
                copy.setCopyingEntities(true);
                Operations.complete(copy);
                session.setClipboard(new ClipboardHolder(clipboard));
                return OperationResult.success(copy.getAffected());
            }
        } catch (IncompleteRegionException e) {
            return OperationResult.failure("No selection is defined.");
        } catch (WorldEditException e) {
            return OperationResult.failure("Copy failed: " + e.getMessage());
        } catch (RuntimeException e) {
            return OperationResult.failure("Copy failed: " + e.getMessage());
        }
    }

    @Override
    public Optional<RegionBounds> clipboardBounds(Player player) {
        try {
            com.sk89q.worldedit.entity.Player actor = BukkitAdapter.adapt(player);
            LocalSession session = WorldEdit.getInstance().getSessionManager().get(actor);
            Clipboard clipboard = session.getClipboard().getClipboard();
            return Optional.of(toBounds(clipboard.getRegion()));
        } catch (EmptyClipboardException e) {
            return Optional.empty();
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }

    @Override
    public OperationResult paste(Player player, PasteOptions options) {
        try {
            com.sk89q.worldedit.entity.Player actor = BukkitAdapter.adapt(player);
            LocalSession session = WorldEdit.getInstance().getSessionManager().get(actor);
            ClipboardHolder holder = session.getClipboard();
            World world = actor.getWorld();

            try (EditSession editSession = WorldEdit.getInstance().newEditSession(world)) {
                Operation operation = holder.createPaste(editSession)
                        .to(toBlockVector3(options.target()))
                        .ignoreAirBlocks(options.ignoreAirBlocks())
                        .copyEntities(options.copyEntities())
                        .copyBiomes(options.copyBiomes())
                        .build();
                Operations.complete(operation);
                session.remember(editSession);
                return OperationResult.success(editSession.getBlockChangeCount());
            }
        } catch (EmptyClipboardException e) {
            return OperationResult.failure("Clipboard is empty.");
        } catch (WorldEditException e) {
            return OperationResult.failure("Paste failed: " + e.getMessage());
        } catch (RuntimeException e) {
            return OperationResult.failure("Paste failed: " + e.getMessage());
        }
    }

    @Override
    public OperationResult undo(Player player) {
        try {
            com.sk89q.worldedit.entity.Player actor = BukkitAdapter.adapt(player);
            LocalSession session = WorldEdit.getInstance().getSessionManager().get(actor);
            EditSession undone = session.undo(null, actor);
            if (undone == null) {
                return OperationResult.failure("Nothing to undo.");
            }
            return OperationResult.success(undone.getBlockChangeCount());
        } catch (RuntimeException e) {
            return OperationResult.failure("Undo failed: " + e.getMessage());
        }
    }

    @Override
    public OperationResult redo(Player player) {
        try {
            com.sk89q.worldedit.entity.Player actor = BukkitAdapter.adapt(player);
            LocalSession session = WorldEdit.getInstance().getSessionManager().get(actor);
            EditSession redone = session.redo(null, actor);
            if (redone == null) {
                return OperationResult.failure("Nothing to redo.");
            }
            return OperationResult.success(redone.getBlockChangeCount());
        } catch (RuntimeException e) {
            return OperationResult.failure("Redo failed: " + e.getMessage());
        }
    }

    @Override
    public void clearSession(Player player) {
        try {
            com.sk89q.worldedit.entity.Player actor = BukkitAdapter.adapt(player);
            WorldEdit.getInstance().getSessionManager().remove(actor);
        } catch (RuntimeException ignored) {
            // Best-effort cleanup; nothing meaningful to report if the session was already gone.
        }
    }

    @Override
    public Optional<byte[]> captureSelectionAsSchematic(Player player) {
        try {
            com.sk89q.worldedit.entity.Player actor = BukkitAdapter.adapt(player);
            LocalSession session = WorldEdit.getInstance().getSessionManager().get(actor);
            World world = actor.getWorld();
            Region region = session.getSelection(world);

            BlockArrayClipboard clipboard = new BlockArrayClipboard(region);
            clipboard.setOrigin(region.getMinimumPoint());
            try (EditSession editSession = WorldEdit.getInstance().newEditSession(world)) {
                ForwardExtentCopy copy = new ForwardExtentCopy(editSession, region, clipboard, region.getMinimumPoint());
                copy.setCopyingEntities(true);
                Operations.complete(copy);
            }

            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (ClipboardWriter writer = BuiltInClipboardFormat.SPONGE_V3_SCHEMATIC.getWriter(bytes)) {
                writer.write(clipboard);
            }
            return Optional.of(bytes.toByteArray());
        } catch (IncompleteRegionException e) {
            return Optional.empty();
        } catch (IOException | WorldEditException e) {
            return Optional.empty();
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }

    @Override
    public OperationResult loadSchematicIntoClipboard(Player player, byte[] data) {
        try {
            com.sk89q.worldedit.entity.Player actor = BukkitAdapter.adapt(player);
            LocalSession session = WorldEdit.getInstance().getSessionManager().get(actor);

            Clipboard clipboard;
            try (ClipboardReader reader = BuiltInClipboardFormat.SPONGE_V3_SCHEMATIC.getReader(new ByteArrayInputStream(data))) {
                clipboard = reader.read();
            }
            session.setClipboard(new ClipboardHolder(clipboard));
            return OperationResult.success(clipboard.getRegion().getVolume());
        } catch (IOException e) {
            return OperationResult.failure("Failed to read schematic data: " + e.getMessage());
        } catch (RuntimeException e) {
            return OperationResult.failure("Failed to load schematic: " + e.getMessage());
        }
    }

    private static RegionBounds toBounds(Region region) {
        BlockVector3 min = region.getMinimumPoint();
        BlockVector3 max = region.getMaximumPoint();
        String worldName = region.getWorld() != null ? region.getWorld().getName() : "";
        return new RegionBounds(
                new BlockPosition(worldName, min.x(), min.y(), min.z()),
                new BlockPosition(worldName, max.x(), max.y(), max.z()));
    }

    private static BlockVector3 toBlockVector3(BlockPosition position) {
        return BlockVector3.at(position.x(), position.y(), position.z());
    }
}
