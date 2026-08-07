package net.whispersoflore.wolbuild.api.gui;

import org.bukkit.entity.Player;

/**
 * Delivers {@link Notification}s (docs/ui/Notifications.md). The channel
 * (chat, action bar, title, persistent inbox) is the dispatcher's choice
 * based on severity -- callers only describe what happened, not how it's
 * shown.
 */
public interface NotificationService {

    void notify(Player player, Notification notification);
}
