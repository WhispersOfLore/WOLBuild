package net.whispersoflore.wolbuild.api.gui;

import java.time.Instant;

/**
 * docs/ui/Notifications.md: {@code Notification {severity, messageKey,
 * context, actionRoute, expiresAt}}. {@code messageKey} is the raw text for
 * now -- a localization-key lookup layer is a documented future concern
 * ("Configure... localization"), not built in this foundation phase.
 *
 * @param context    nullable; the affected resource/action, e.g. "selection"
 * @param actionRoute nullable; a menu id the player could navigate to next
 * @param expiresAt  nullable; unused by the current transient channels (chat/action bar),
 *                   reserved for the persistent inbox channel a later phase adds
 */
public record Notification(NotificationSeverity severity, String messageKey, String context,
                            String actionRoute, Instant expiresAt) {

    public static Notification of(NotificationSeverity severity, String messageKey) {
        return new Notification(severity, messageKey, null, null, null);
    }
}
