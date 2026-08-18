package net.whispersoflore.wolbuild.wand;

import net.whispersoflore.wolbuild.api.builder.BuilderOperationRequest;
import net.whispersoflore.wolbuild.api.builder.BuilderResult;
import net.whispersoflore.wolbuild.api.builder.BuilderService;
import net.whispersoflore.wolbuild.api.wand.WandService;
import net.whispersoflore.wolbuild.api.wand.WandSettings;
import net.whispersoflore.wolbuild.api.worldedit.BlockPosition;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WandListenerTest {

    @Mock
    private BuilderService builder;
    @Mock
    private WandService wand;
    @Mock
    private PlayerInteractEvent event;
    @Mock
    private Player player;
    @Mock
    private Block clickedBlock;
    @Mock
    private Location location;
    @Mock
    private World world;
    @Mock
    private ItemStack item;

    private WandListener listener;

    @BeforeEach
    void setUp() {
        listener = new WandListener(builder, wand);
    }

    private void stubClick(Action action) {
        when(event.getAction()).thenReturn(action);
        when(event.getItem()).thenReturn(item);
        when(wand.isWand(item)).thenReturn(true);
        when(event.getClickedBlock()).thenReturn(clickedBlock);
        when(event.getPlayer()).thenReturn(player);
        when(clickedBlock.getLocation()).thenReturn(location);
        when(location.getWorld()).thenReturn(world);
        when(world.getName()).thenReturn("world");
        when(location.getBlockX()).thenReturn(10);
        when(location.getBlockY()).thenReturn(64);
        when(location.getBlockZ()).thenReturn(20);
    }

    @Test
    void ignoresClicksWithoutAWolbuildWandItem() {
        when(event.getAction()).thenReturn(Action.LEFT_CLICK_BLOCK);
        when(event.getItem()).thenReturn(item);
        when(wand.isWand(item)).thenReturn(false);

        listener.onInteract(event);

        verify(builder, never()).submitOperation(any(), any());
        verify(event, never()).setCancelled(true);
    }

    @Test
    void ignoresNonBlockClicks() {
        when(event.getAction()).thenReturn(Action.LEFT_CLICK_AIR);

        listener.onInteract(event);

        verify(builder, never()).submitOperation(any(), any());
    }

    @Test
    void leftClickSetsPosition1AndCancelsTheEvent() {
        stubClick(Action.LEFT_CLICK_BLOCK);
        lenient().when(wand.settings()).thenReturn(WandSettings.defaults());
        BlockPosition expected = new BlockPosition("world", 10, 64, 20);
        when(builder.submitOperation(player, BuilderOperationRequest.setPosition1(expected)))
                .thenReturn(BuilderResult.success("set-position-1-applied"));

        listener.onInteract(event);

        verify(event).setCancelled(true);
        verify(builder).submitOperation(player, BuilderOperationRequest.setPosition1(expected));
    }

    @Test
    void rightClickSetsPosition2() {
        stubClick(Action.RIGHT_CLICK_BLOCK);
        lenient().when(wand.settings()).thenReturn(WandSettings.defaults());
        BlockPosition expected = new BlockPosition("world", 10, 64, 20);
        when(builder.submitOperation(player, BuilderOperationRequest.setPosition2(expected)))
                .thenReturn(BuilderResult.success("set-position-2-applied"));

        listener.onInteract(event);

        verify(builder).submitOperation(player, BuilderOperationRequest.setPosition2(expected));
    }

    @Test
    void doesNotThrowWhenTheOperationFails() {
        stubClick(Action.LEFT_CLICK_BLOCK);
        BlockPosition expected = new BlockPosition("world", 10, 64, 20);
        when(builder.submitOperation(player, BuilderOperationRequest.setPosition1(expected)))
                .thenReturn(BuilderResult.failure("no-active-session", "Start a builder session first."));

        listener.onInteract(event);
    }

    @Test
    void ignoresClicksWithNoClickedBlock() {
        when(event.getAction()).thenReturn(Action.LEFT_CLICK_BLOCK);
        when(event.getItem()).thenReturn(item);
        when(wand.isWand(item)).thenReturn(true);
        when(event.getClickedBlock()).thenReturn(null);

        listener.onInteract(event);

        verify(builder, never()).submitOperation(any(), any());
        verify(event, never()).setCancelled(true);
    }
}
