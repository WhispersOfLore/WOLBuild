package net.whispersoflore.wolbuild.integrations;

import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.EmptyClipboardException;
import com.sk89q.worldedit.IncompleteRegionException;
import com.sk89q.worldedit.LocalConfiguration;
import com.sk89q.worldedit.LocalSession;
import com.sk89q.worldedit.MaxChangedBlocksException;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.bukkit.BukkitPlayer;
import com.sk89q.worldedit.extension.factory.MaskFactory;
import com.sk89q.worldedit.extension.factory.PatternFactory;
import com.sk89q.worldedit.extension.input.InputParseException;
import com.sk89q.worldedit.extension.input.ParserContext;
import com.sk89q.worldedit.extent.clipboard.Clipboard;
import com.sk89q.worldedit.function.mask.Mask;
import com.sk89q.worldedit.function.pattern.Pattern;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.regions.Region;
import com.sk89q.worldedit.regions.RegionSelector;
import com.sk89q.worldedit.session.ClipboardHolder;
import com.sk89q.worldedit.session.SessionManager;
import com.sk89q.worldedit.world.World;
import net.whispersoflore.wolbuild.api.worldedit.BlockPosition;
import net.whispersoflore.wolbuild.api.worldedit.OperationResult;
import net.whispersoflore.wolbuild.api.worldedit.RegionBounds;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Covers every path reachable without executing WorldEdit's own block-copy
 * algorithm (which {@code Operations.complete} runs internally for
 * copy/paste success) or its schematic serializer (which needs a
 * registered WorldEdit {@code Platform} -- confirmed via
 * {@code NoCapablePlatformException} even for an all-air 1x1x1 clipboard).
 * Both need a real World/server and aren't practically mockable -- see
 * memory/known-issues.md. Everything else -- absence/error paths,
 * undo/redo, session cleanup, malformed-schematic-data handling, and the
 * {@link RegionBounds} mapping itself (exercised via {@code clipboardBounds},
 * which reads but never executes an operation) -- is covered here.
 */
class WorldEditAdapterTest {

    private final WorldEditAdapter adapter = new WorldEditAdapter();

    private com.sk89q.worldedit.entity.Player mockActorAndSession(
            Player bukkitPlayer, WorldEdit we, MockedStatic<BukkitAdapter> bukkitAdapter) {
        // BukkitAdapter.adapt(org.bukkit.entity.Player) resolves to the overload
        // returning the concrete BukkitPlayer, not the Actor/Player interface --
        // Mockito's static stub must return an actual BukkitPlayer instance.
        BukkitPlayer actor = mock(BukkitPlayer.class);
        bukkitAdapter.when(() -> BukkitAdapter.adapt(bukkitPlayer)).thenReturn(actor);
        return actor;
    }

    @Test
    void currentSelectionIsEmptyWhenUndefined() throws Exception {
        Player bukkitPlayer = mock(Player.class);
        WorldEdit we = mock(WorldEdit.class);
        SessionManager sessionManager = mock(SessionManager.class);
        LocalSession session = mock(LocalSession.class);
        World world = mock(World.class);

        try (MockedStatic<WorldEdit> worldEdit = mockStatic(WorldEdit.class);
             MockedStatic<BukkitAdapter> bukkitAdapter = mockStatic(BukkitAdapter.class)) {
            worldEdit.when(WorldEdit::getInstance).thenReturn(we);
            com.sk89q.worldedit.entity.Player actor = mockActorAndSession(bukkitPlayer, we, bukkitAdapter);
            when(we.getSessionManager()).thenReturn(sessionManager);
            when(sessionManager.get(actor)).thenReturn(session);
            when(actor.getWorld()).thenReturn(world);
            when(session.getSelection(world)).thenThrow(new IncompleteRegionException());

            assertTrue(adapter.currentSelection(bukkitPlayer).isEmpty());
        }
    }

    @Test
    void currentSelectionReturnsMappedBoundsWhenDefined() throws Exception {
        Player bukkitPlayer = mock(Player.class);
        WorldEdit we = mock(WorldEdit.class);
        SessionManager sessionManager = mock(SessionManager.class);
        LocalSession session = mock(LocalSession.class);
        World world = mock(World.class);
        Region region = mock(Region.class);

        try (MockedStatic<WorldEdit> worldEdit = mockStatic(WorldEdit.class);
             MockedStatic<BukkitAdapter> bukkitAdapter = mockStatic(BukkitAdapter.class)) {
            worldEdit.when(WorldEdit::getInstance).thenReturn(we);
            com.sk89q.worldedit.entity.Player actor = mockActorAndSession(bukkitPlayer, we, bukkitAdapter);
            when(we.getSessionManager()).thenReturn(sessionManager);
            when(sessionManager.get(actor)).thenReturn(session);
            when(actor.getWorld()).thenReturn(world);
            when(world.getName()).thenReturn("build_world");
            when(session.getSelection(world)).thenReturn(region);
            when(region.getMinimumPoint()).thenReturn(BlockVector3.at(0, 4, 0));
            when(region.getMaximumPoint()).thenReturn(BlockVector3.at(9, 14, 9));
            when(region.getWorld()).thenReturn(world);

            Optional<RegionBounds> bounds = adapter.currentSelection(bukkitPlayer);

            assertTrue(bounds.isPresent());
            assertEquals("build_world", bounds.get().min().world());
            assertEquals(10, bounds.get().width());
            assertEquals(11, bounds.get().height());
            assertEquals(10, bounds.get().length());
            assertEquals(1100L, bounds.get().volume());
        }
    }

    @Test
    void clipboardBoundsIsEmptyWhenClipboardIsEmpty() throws Exception {
        Player bukkitPlayer = mock(Player.class);
        WorldEdit we = mock(WorldEdit.class);
        SessionManager sessionManager = mock(SessionManager.class);
        LocalSession session = mock(LocalSession.class);

        try (MockedStatic<WorldEdit> worldEdit = mockStatic(WorldEdit.class);
             MockedStatic<BukkitAdapter> bukkitAdapter = mockStatic(BukkitAdapter.class)) {
            worldEdit.when(WorldEdit::getInstance).thenReturn(we);
            com.sk89q.worldedit.entity.Player actor = mockActorAndSession(bukkitPlayer, we, bukkitAdapter);
            when(we.getSessionManager()).thenReturn(sessionManager);
            when(sessionManager.get(actor)).thenReturn(session);
            when(session.getClipboard()).thenThrow(new EmptyClipboardException());

            assertTrue(adapter.clipboardBounds(bukkitPlayer).isEmpty());
        }
    }

    @Test
    void clipboardBoundsReturnsMappedBoundsWhenPresent() throws Exception {
        Player bukkitPlayer = mock(Player.class);
        WorldEdit we = mock(WorldEdit.class);
        SessionManager sessionManager = mock(SessionManager.class);
        LocalSession session = mock(LocalSession.class);
        ClipboardHolder holder = mock(ClipboardHolder.class);
        Clipboard clipboard = mock(Clipboard.class);
        Region region = mock(Region.class);
        World world = mock(World.class);

        try (MockedStatic<WorldEdit> worldEdit = mockStatic(WorldEdit.class);
             MockedStatic<BukkitAdapter> bukkitAdapter = mockStatic(BukkitAdapter.class)) {
            worldEdit.when(WorldEdit::getInstance).thenReturn(we);
            com.sk89q.worldedit.entity.Player actor = mockActorAndSession(bukkitPlayer, we, bukkitAdapter);
            when(we.getSessionManager()).thenReturn(sessionManager);
            when(sessionManager.get(actor)).thenReturn(session);
            when(session.getClipboard()).thenReturn(holder);
            when(holder.getClipboard()).thenReturn(clipboard);
            when(clipboard.getRegion()).thenReturn(region);
            when(region.getMinimumPoint()).thenReturn(BlockVector3.at(-5, 0, -5));
            when(region.getMaximumPoint()).thenReturn(BlockVector3.at(5, 10, 5));
            when(region.getWorld()).thenReturn(world);
            when(world.getName()).thenReturn("build_world");

            Optional<RegionBounds> bounds = adapter.clipboardBounds(bukkitPlayer);

            assertTrue(bounds.isPresent());
            assertEquals(11, bounds.get().width());
        }
    }

    @Test
    void pasteFailsWhenClipboardIsEmpty() throws Exception {
        Player bukkitPlayer = mock(Player.class);
        WorldEdit we = mock(WorldEdit.class);
        SessionManager sessionManager = mock(SessionManager.class);
        LocalSession session = mock(LocalSession.class);

        try (MockedStatic<WorldEdit> worldEdit = mockStatic(WorldEdit.class);
             MockedStatic<BukkitAdapter> bukkitAdapter = mockStatic(BukkitAdapter.class)) {
            worldEdit.when(WorldEdit::getInstance).thenReturn(we);
            com.sk89q.worldedit.entity.Player actor = mockActorAndSession(bukkitPlayer, we, bukkitAdapter);
            when(we.getSessionManager()).thenReturn(sessionManager);
            when(sessionManager.get(actor)).thenReturn(session);
            when(session.getClipboard()).thenThrow(new EmptyClipboardException());

            OperationResult result = adapter.paste(bukkitPlayer,
                    net.whispersoflore.wolbuild.api.worldedit.PasteOptions.at(
                            new net.whispersoflore.wolbuild.api.worldedit.BlockPosition("world", 0, 64, 0)));

            assertFalse(result.success());
            assertEquals("Clipboard is empty.", result.errorMessage());
        }
    }

    @Test
    void undoReturnsFailureWhenThereIsNothingToUndo() {
        Player bukkitPlayer = mock(Player.class);
        WorldEdit we = mock(WorldEdit.class);
        SessionManager sessionManager = mock(SessionManager.class);
        LocalSession session = mock(LocalSession.class);

        try (MockedStatic<WorldEdit> worldEdit = mockStatic(WorldEdit.class);
             MockedStatic<BukkitAdapter> bukkitAdapter = mockStatic(BukkitAdapter.class)) {
            worldEdit.when(WorldEdit::getInstance).thenReturn(we);
            com.sk89q.worldedit.entity.Player actor = mockActorAndSession(bukkitPlayer, we, bukkitAdapter);
            when(we.getSessionManager()).thenReturn(sessionManager);
            when(sessionManager.get(actor)).thenReturn(session);
            when(session.undo(null, actor)).thenReturn(null);

            OperationResult result = adapter.undo(bukkitPlayer);

            assertFalse(result.success());
            assertEquals("Nothing to undo.", result.errorMessage());
        }
    }

    @Test
    void undoSucceedsAndReportsAffectedBlocks() {
        Player bukkitPlayer = mock(Player.class);
        WorldEdit we = mock(WorldEdit.class);
        SessionManager sessionManager = mock(SessionManager.class);
        LocalSession session = mock(LocalSession.class);
        EditSession undone = mock(EditSession.class);

        try (MockedStatic<WorldEdit> worldEdit = mockStatic(WorldEdit.class);
             MockedStatic<BukkitAdapter> bukkitAdapter = mockStatic(BukkitAdapter.class)) {
            worldEdit.when(WorldEdit::getInstance).thenReturn(we);
            com.sk89q.worldedit.entity.Player actor = mockActorAndSession(bukkitPlayer, we, bukkitAdapter);
            when(we.getSessionManager()).thenReturn(sessionManager);
            when(sessionManager.get(actor)).thenReturn(session);
            when(session.undo(null, actor)).thenReturn(undone);
            when(undone.getBlockChangeCount()).thenReturn(42);

            OperationResult result = adapter.undo(bukkitPlayer);

            assertTrue(result.success());
            assertEquals(42, result.affectedBlocks());
        }
    }

    @Test
    void redoReturnsFailureWhenThereIsNothingToRedo() {
        Player bukkitPlayer = mock(Player.class);
        WorldEdit we = mock(WorldEdit.class);
        SessionManager sessionManager = mock(SessionManager.class);
        LocalSession session = mock(LocalSession.class);

        try (MockedStatic<WorldEdit> worldEdit = mockStatic(WorldEdit.class);
             MockedStatic<BukkitAdapter> bukkitAdapter = mockStatic(BukkitAdapter.class)) {
            worldEdit.when(WorldEdit::getInstance).thenReturn(we);
            com.sk89q.worldedit.entity.Player actor = mockActorAndSession(bukkitPlayer, we, bukkitAdapter);
            when(we.getSessionManager()).thenReturn(sessionManager);
            when(sessionManager.get(actor)).thenReturn(session);
            when(session.redo(null, actor)).thenReturn(null);

            OperationResult result = adapter.redo(bukkitPlayer);

            assertFalse(result.success());
            assertEquals("Nothing to redo.", result.errorMessage());
        }
    }

    @Test
    void clearSessionRemovesTheActorFromTheSessionManager() {
        Player bukkitPlayer = mock(Player.class);
        WorldEdit we = mock(WorldEdit.class);
        SessionManager sessionManager = mock(SessionManager.class);

        try (MockedStatic<WorldEdit> worldEdit = mockStatic(WorldEdit.class);
             MockedStatic<BukkitAdapter> bukkitAdapter = mockStatic(BukkitAdapter.class)) {
            worldEdit.when(WorldEdit::getInstance).thenReturn(we);
            com.sk89q.worldedit.entity.Player actor = mockActorAndSession(bukkitPlayer, we, bukkitAdapter);
            when(we.getSessionManager()).thenReturn(sessionManager);

            adapter.clearSession(bukkitPlayer);

            verify(sessionManager).remove(actor);
        }
    }

    @Test
    void clearSessionSwallowsUnexpectedRuntimeFailures() {
        Player bukkitPlayer = mock(Player.class);

        try (MockedStatic<BukkitAdapter> bukkitAdapter = mockStatic(BukkitAdapter.class)) {
            bukkitAdapter.when(() -> BukkitAdapter.adapt(bukkitPlayer))
                    .thenThrow(new IllegalStateException("no server context"));

            adapter.clearSession(bukkitPlayer);
            // No exception should propagate.
        }
    }

    @Test
    void undoTranslatesUnexpectedRuntimeFailuresIntoAFailureResult() {
        Player bukkitPlayer = mock(Player.class);

        try (MockedStatic<BukkitAdapter> bukkitAdapter = mockStatic(BukkitAdapter.class)) {
            bukkitAdapter.when(() -> BukkitAdapter.adapt(bukkitPlayer))
                    .thenThrow(new IllegalStateException("no server context"));

            OperationResult result = adapter.undo(bukkitPlayer);

            assertFalse(result.success());
            assertTrue(result.errorMessage().contains("Undo failed"));
        }
    }

    @Test
    void isAvailableIsAlwaysTrueSinceThisClassOnlyExistsWhenWorldEditIsConnected() {
        assertTrue(adapter.isAvailable());
    }

    @Test
    void captureSelectionAsSchematicIsEmptyWhenNoSelectionIsDefined() throws Exception {
        Player bukkitPlayer = mock(Player.class);
        WorldEdit we = mock(WorldEdit.class);
        SessionManager sessionManager = mock(SessionManager.class);
        LocalSession session = mock(LocalSession.class);
        World world = mock(World.class);

        try (MockedStatic<WorldEdit> worldEdit = mockStatic(WorldEdit.class);
             MockedStatic<BukkitAdapter> bukkitAdapter = mockStatic(BukkitAdapter.class)) {
            worldEdit.when(WorldEdit::getInstance).thenReturn(we);
            com.sk89q.worldedit.entity.Player actor = mockActorAndSession(bukkitPlayer, we, bukkitAdapter);
            when(we.getSessionManager()).thenReturn(sessionManager);
            when(sessionManager.get(actor)).thenReturn(session);
            when(actor.getWorld()).thenReturn(world);
            when(session.getSelection(world)).thenThrow(new IncompleteRegionException());

            assertTrue(adapter.captureSelectionAsSchematic(bukkitPlayer).isEmpty());
        }
    }

    @Test
    void loadSchematicIntoClipboardFailsOnMalformedData() {
        Player bukkitPlayer = mock(Player.class);
        WorldEdit we = mock(WorldEdit.class);
        SessionManager sessionManager = mock(SessionManager.class);
        LocalSession session = mock(LocalSession.class);

        try (MockedStatic<WorldEdit> worldEdit = mockStatic(WorldEdit.class);
             MockedStatic<BukkitAdapter> bukkitAdapter = mockStatic(BukkitAdapter.class)) {
            worldEdit.when(WorldEdit::getInstance).thenReturn(we);
            com.sk89q.worldedit.entity.Player actor = mockActorAndSession(bukkitPlayer, we, bukkitAdapter);
            when(we.getSessionManager()).thenReturn(sessionManager);
            when(sessionManager.get(actor)).thenReturn(session);

            OperationResult result = adapter.loadSchematicIntoClipboard(bukkitPlayer, new byte[] {1, 2, 3, 4, 5});

            assertFalse(result.success());
        }
    }

    @Test
    void setPosition1DelegatesToTheRegionSelectorAndReportsSuccess() {
        Player bukkitPlayer = mock(Player.class);
        WorldEdit we = mock(WorldEdit.class);
        SessionManager sessionManager = mock(SessionManager.class);
        LocalSession session = mock(LocalSession.class);
        World world = mock(World.class);
        RegionSelector selector = mock(RegionSelector.class);

        try (MockedStatic<WorldEdit> worldEdit = mockStatic(WorldEdit.class);
             MockedStatic<BukkitAdapter> bukkitAdapter = mockStatic(BukkitAdapter.class)) {
            worldEdit.when(WorldEdit::getInstance).thenReturn(we);
            com.sk89q.worldedit.entity.Player actor = mockActorAndSession(bukkitPlayer, we, bukkitAdapter);
            when(we.getSessionManager()).thenReturn(sessionManager);
            when(sessionManager.get(actor)).thenReturn(session);
            when(actor.getWorld()).thenReturn(world);
            when(we.getConfiguration()).thenReturn(mock(LocalConfiguration.class));
            when(session.getRegionSelector(world)).thenReturn(selector);
            when(selector.selectPrimary(eq(BlockVector3.at(1, 2, 3)), any())).thenReturn(true);

            OperationResult result = adapter.setPosition1(bukkitPlayer, new BlockPosition("world", 1, 2, 3));

            assertTrue(result.success());
            verify(session).dispatchCUISelection(actor);
        }
    }

    @Test
    void setPosition1ReportsFailureWhenTheSelectorRejectsThePosition() {
        Player bukkitPlayer = mock(Player.class);
        WorldEdit we = mock(WorldEdit.class);
        SessionManager sessionManager = mock(SessionManager.class);
        LocalSession session = mock(LocalSession.class);
        World world = mock(World.class);
        RegionSelector selector = mock(RegionSelector.class);

        try (MockedStatic<WorldEdit> worldEdit = mockStatic(WorldEdit.class);
             MockedStatic<BukkitAdapter> bukkitAdapter = mockStatic(BukkitAdapter.class)) {
            worldEdit.when(WorldEdit::getInstance).thenReturn(we);
            com.sk89q.worldedit.entity.Player actor = mockActorAndSession(bukkitPlayer, we, bukkitAdapter);
            when(we.getSessionManager()).thenReturn(sessionManager);
            when(sessionManager.get(actor)).thenReturn(session);
            when(actor.getWorld()).thenReturn(world);
            when(we.getConfiguration()).thenReturn(mock(LocalConfiguration.class));
            when(session.getRegionSelector(world)).thenReturn(selector);
            when(selector.selectPrimary(any(), any())).thenReturn(false);

            OperationResult result = adapter.setPosition1(bukkitPlayer, new BlockPosition("world", 1, 2, 3));

            assertFalse(result.success());
        }
    }

    @Test
    void setPosition2DelegatesToTheRegionSelectorAndReportsSuccess() {
        Player bukkitPlayer = mock(Player.class);
        WorldEdit we = mock(WorldEdit.class);
        SessionManager sessionManager = mock(SessionManager.class);
        LocalSession session = mock(LocalSession.class);
        World world = mock(World.class);
        RegionSelector selector = mock(RegionSelector.class);

        try (MockedStatic<WorldEdit> worldEdit = mockStatic(WorldEdit.class);
             MockedStatic<BukkitAdapter> bukkitAdapter = mockStatic(BukkitAdapter.class)) {
            worldEdit.when(WorldEdit::getInstance).thenReturn(we);
            com.sk89q.worldedit.entity.Player actor = mockActorAndSession(bukkitPlayer, we, bukkitAdapter);
            when(we.getSessionManager()).thenReturn(sessionManager);
            when(sessionManager.get(actor)).thenReturn(session);
            when(actor.getWorld()).thenReturn(world);
            when(we.getConfiguration()).thenReturn(mock(LocalConfiguration.class));
            when(session.getRegionSelector(world)).thenReturn(selector);
            when(selector.selectSecondary(any(), any())).thenReturn(true);

            OperationResult result = adapter.setPosition2(bukkitPlayer, new BlockPosition("world", 4, 5, 6));

            assertTrue(result.success());
        }
    }

    @Test
    void clearSelectionClearsTheRegionSelector() {
        Player bukkitPlayer = mock(Player.class);
        WorldEdit we = mock(WorldEdit.class);
        SessionManager sessionManager = mock(SessionManager.class);
        LocalSession session = mock(LocalSession.class);
        World world = mock(World.class);
        RegionSelector selector = mock(RegionSelector.class);

        try (MockedStatic<WorldEdit> worldEdit = mockStatic(WorldEdit.class);
             MockedStatic<BukkitAdapter> bukkitAdapter = mockStatic(BukkitAdapter.class)) {
            worldEdit.when(WorldEdit::getInstance).thenReturn(we);
            com.sk89q.worldedit.entity.Player actor = mockActorAndSession(bukkitPlayer, we, bukkitAdapter);
            when(we.getSessionManager()).thenReturn(sessionManager);
            when(sessionManager.get(actor)).thenReturn(session);
            when(actor.getWorld()).thenReturn(world);
            when(session.getRegionSelector(world)).thenReturn(selector);

            OperationResult result = adapter.clearSelection(bukkitPlayer);

            assertTrue(result.success());
            verify(selector).clear();
        }
    }

    @Test
    void setBlocksFailsWhenNoSelectionIsDefined() throws Exception {
        Player bukkitPlayer = mock(Player.class);
        WorldEdit we = mock(WorldEdit.class);
        SessionManager sessionManager = mock(SessionManager.class);
        LocalSession session = mock(LocalSession.class);
        World world = mock(World.class);

        try (MockedStatic<WorldEdit> worldEdit = mockStatic(WorldEdit.class);
             MockedStatic<BukkitAdapter> bukkitAdapter = mockStatic(BukkitAdapter.class)) {
            worldEdit.when(WorldEdit::getInstance).thenReturn(we);
            com.sk89q.worldedit.entity.Player actor = mockActorAndSession(bukkitPlayer, we, bukkitAdapter);
            when(we.getSessionManager()).thenReturn(sessionManager);
            when(sessionManager.get(actor)).thenReturn(session);
            when(actor.getWorld()).thenReturn(world);
            when(session.getSelection(world)).thenThrow(new IncompleteRegionException());

            OperationResult result = adapter.setBlocks(bukkitPlayer, "stone");

            assertFalse(result.success());
            assertEquals("No selection is defined.", result.errorMessage());
        }
    }

    @Test
    void setBlocksSucceedsAndReportsAffectedBlocks() throws Exception {
        Player bukkitPlayer = mock(Player.class);
        WorldEdit we = mock(WorldEdit.class);
        SessionManager sessionManager = mock(SessionManager.class);
        LocalSession session = mock(LocalSession.class);
        World world = mock(World.class);
        Region region = mock(Region.class);
        EditSession editSession = mock(EditSession.class);
        PatternFactory patternFactory = mock(PatternFactory.class);
        Pattern pattern = mock(Pattern.class);

        try (MockedStatic<WorldEdit> worldEdit = mockStatic(WorldEdit.class);
             MockedStatic<BukkitAdapter> bukkitAdapter = mockStatic(BukkitAdapter.class)) {
            worldEdit.when(WorldEdit::getInstance).thenReturn(we);
            com.sk89q.worldedit.entity.Player actor = mockActorAndSession(bukkitPlayer, we, bukkitAdapter);
            when(we.getSessionManager()).thenReturn(sessionManager);
            when(sessionManager.get(actor)).thenReturn(session);
            when(actor.getWorld()).thenReturn(world);
            when(session.getSelection(world)).thenReturn(region);
            when(we.newEditSession(world)).thenReturn(editSession);
            when(we.getPatternFactory()).thenReturn(patternFactory);
            when(patternFactory.parseFromInput(eq("50%stone,50%dirt"), any(ParserContext.class))).thenReturn(pattern);
            when(editSession.setBlocks(region, pattern)).thenReturn(500);

            OperationResult result = adapter.setBlocks(bukkitPlayer, "50%stone,50%dirt");

            assertTrue(result.success());
            assertEquals(500, result.affectedBlocks());
            verify(session).remember(editSession);
        }
    }

    @Test
    void setBlocksFailsOnUnparseablePatternInput() throws Exception {
        Player bukkitPlayer = mock(Player.class);
        WorldEdit we = mock(WorldEdit.class);
        SessionManager sessionManager = mock(SessionManager.class);
        LocalSession session = mock(LocalSession.class);
        World world = mock(World.class);
        Region region = mock(Region.class);
        EditSession editSession = mock(EditSession.class);
        PatternFactory patternFactory = mock(PatternFactory.class);

        try (MockedStatic<WorldEdit> worldEdit = mockStatic(WorldEdit.class);
             MockedStatic<BukkitAdapter> bukkitAdapter = mockStatic(BukkitAdapter.class)) {
            worldEdit.when(WorldEdit::getInstance).thenReturn(we);
            com.sk89q.worldedit.entity.Player actor = mockActorAndSession(bukkitPlayer, we, bukkitAdapter);
            when(we.getSessionManager()).thenReturn(sessionManager);
            when(sessionManager.get(actor)).thenReturn(session);
            when(actor.getWorld()).thenReturn(world);
            when(session.getSelection(world)).thenReturn(region);
            when(we.newEditSession(world)).thenReturn(editSession);
            when(we.getPatternFactory()).thenReturn(patternFactory);
            when(patternFactory.parseFromInput(eq("not-a-real-block"), any(ParserContext.class)))
                    .thenThrow(new InputParseException("unknown block"));

            OperationResult result = adapter.setBlocks(bukkitPlayer, "not-a-real-block");

            assertFalse(result.success());
            assertTrue(result.errorMessage().contains("Invalid pattern"));
        }
    }

    @Test
    void setBlocksFailsWhenTooManyBlocksWouldChange() throws Exception {
        Player bukkitPlayer = mock(Player.class);
        WorldEdit we = mock(WorldEdit.class);
        SessionManager sessionManager = mock(SessionManager.class);
        LocalSession session = mock(LocalSession.class);
        World world = mock(World.class);
        Region region = mock(Region.class);
        EditSession editSession = mock(EditSession.class);
        PatternFactory patternFactory = mock(PatternFactory.class);
        Pattern pattern = mock(Pattern.class);

        try (MockedStatic<WorldEdit> worldEdit = mockStatic(WorldEdit.class);
             MockedStatic<BukkitAdapter> bukkitAdapter = mockStatic(BukkitAdapter.class)) {
            worldEdit.when(WorldEdit::getInstance).thenReturn(we);
            com.sk89q.worldedit.entity.Player actor = mockActorAndSession(bukkitPlayer, we, bukkitAdapter);
            when(we.getSessionManager()).thenReturn(sessionManager);
            when(sessionManager.get(actor)).thenReturn(session);
            when(actor.getWorld()).thenReturn(world);
            when(session.getSelection(world)).thenReturn(region);
            when(we.newEditSession(world)).thenReturn(editSession);
            when(we.getPatternFactory()).thenReturn(patternFactory);
            when(patternFactory.parseFromInput(eq("stone"), any(ParserContext.class))).thenReturn(pattern);
            when(editSession.setBlocks(region, pattern)).thenThrow(new MaxChangedBlocksException(1));

            OperationResult result = adapter.setBlocks(bukkitPlayer, "stone");

            assertFalse(result.success());
            assertEquals("Too many blocks changed at once.", result.errorMessage());
        }
    }

    @Test
    void replaceBlocksSucceedsAndReportsAffectedBlocks() throws Exception {
        Player bukkitPlayer = mock(Player.class);
        WorldEdit we = mock(WorldEdit.class);
        SessionManager sessionManager = mock(SessionManager.class);
        LocalSession session = mock(LocalSession.class);
        World world = mock(World.class);
        Region region = mock(Region.class);
        EditSession editSession = mock(EditSession.class);
        PatternFactory patternFactory = mock(PatternFactory.class);
        MaskFactory maskFactory = mock(MaskFactory.class);
        Pattern pattern = mock(Pattern.class);
        Mask mask = mock(Mask.class);

        try (MockedStatic<WorldEdit> worldEdit = mockStatic(WorldEdit.class);
             MockedStatic<BukkitAdapter> bukkitAdapter = mockStatic(BukkitAdapter.class)) {
            worldEdit.when(WorldEdit::getInstance).thenReturn(we);
            com.sk89q.worldedit.entity.Player actor = mockActorAndSession(bukkitPlayer, we, bukkitAdapter);
            when(we.getSessionManager()).thenReturn(sessionManager);
            when(sessionManager.get(actor)).thenReturn(session);
            when(actor.getWorld()).thenReturn(world);
            when(session.getSelection(world)).thenReturn(region);
            when(we.newEditSession(world)).thenReturn(editSession);
            when(we.getMaskFactory()).thenReturn(maskFactory);
            when(we.getPatternFactory()).thenReturn(patternFactory);
            when(maskFactory.parseFromInput(eq("#solid"), any(ParserContext.class))).thenReturn(mask);
            when(patternFactory.parseFromInput(eq("stone"), any(ParserContext.class))).thenReturn(pattern);
            when(editSession.replaceBlocks(region, mask, pattern)).thenReturn(250);

            OperationResult result = adapter.replaceBlocks(bukkitPlayer, "#solid", "stone");

            assertTrue(result.success());
            assertEquals(250, result.affectedBlocks());
        }
    }

    @Test
    void replaceBlocksFailsOnUnparseableMaskInput() throws Exception {
        Player bukkitPlayer = mock(Player.class);
        WorldEdit we = mock(WorldEdit.class);
        SessionManager sessionManager = mock(SessionManager.class);
        LocalSession session = mock(LocalSession.class);
        World world = mock(World.class);
        Region region = mock(Region.class);
        EditSession editSession = mock(EditSession.class);
        MaskFactory maskFactory = mock(MaskFactory.class);

        try (MockedStatic<WorldEdit> worldEdit = mockStatic(WorldEdit.class);
             MockedStatic<BukkitAdapter> bukkitAdapter = mockStatic(BukkitAdapter.class)) {
            worldEdit.when(WorldEdit::getInstance).thenReturn(we);
            com.sk89q.worldedit.entity.Player actor = mockActorAndSession(bukkitPlayer, we, bukkitAdapter);
            when(we.getSessionManager()).thenReturn(sessionManager);
            when(sessionManager.get(actor)).thenReturn(session);
            when(actor.getWorld()).thenReturn(world);
            when(session.getSelection(world)).thenReturn(region);
            when(we.newEditSession(world)).thenReturn(editSession);
            when(we.getMaskFactory()).thenReturn(maskFactory);
            when(maskFactory.parseFromInput(eq("???"), any(ParserContext.class)))
                    .thenThrow(new InputParseException("bad mask"));

            OperationResult result = adapter.replaceBlocks(bukkitPlayer, "???", "stone");

            assertFalse(result.success());
            assertTrue(result.errorMessage().contains("Invalid mask or pattern"));
        }
    }

    // A "real serialized schematic" success-path test was attempted and
    // removed: BuiltInClipboardFormat's writer/reader need a registered
    // WorldEdit Platform (block/biome registry resolution) even for an
    // all-air 1x1x1 clipboard -- confirmed empirically via
    // NoCapablePlatformException. Same category of "needs a live
    // WorldEdit/server bootstrap" gap as Operations.complete; see
    // memory/known-issues.md.
}
