package net.whispersoflore.wolbuild.gui;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.whispersoflore.wolbuild.api.gui.Notification;
import net.whispersoflore.wolbuild.api.gui.NotificationService;
import org.bukkit.entity.Player;

/**
 * {@link NotificationService} implementation (docs/ui/Notifications.md).
 * Channel selection for this foundation phase: transient severities go to
 * the action bar (low-friction, self-clearing); everything a player should
 * actually read goes to chat. Per-player preferences, rate limiting, and
 * the persistent staff inbox are documented future refinements, not built
 * here -- no configuration exists yet to drive them.
 */
public final class NotificationDispatcher implements NotificationService {

    @Override
    public void notify(Player player, Notification notification) {
        Component message = Component.text(notification.messageKey(), colorFor(notification.severity()));
        switch (notification.severity()) {
            case SUCCESS, PROGRESS -> player.sendActionBar(message);
            case WARNING, DENIAL, ERROR -> player.sendMessage(message);
        }
    }

    private static NamedTextColor colorFor(net.whispersoflore.wolbuild.api.gui.NotificationSeverity severity) {
        return switch (severity) {
            case SUCCESS -> NamedTextColor.GREEN;
            case PROGRESS -> NamedTextColor.GRAY;
            case WARNING -> NamedTextColor.YELLOW;
            case DENIAL, ERROR -> NamedTextColor.RED;
        };
    }
}
