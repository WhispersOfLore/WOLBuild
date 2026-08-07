package net.whispersoflore.wolbuild.builder;

import net.whispersoflore.wolbuild.api.authorization.AuthorizationDecision;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationRequest;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationService;
import net.whispersoflore.wolbuild.api.builder.BuilderOperationRequest;
import net.whispersoflore.wolbuild.api.builder.BuilderOperationType;
import net.whispersoflore.wolbuild.api.builder.BuilderResult;
import net.whispersoflore.wolbuild.api.builder.BuilderService;
import net.whispersoflore.wolbuild.api.builder.BuilderSession;
import net.whispersoflore.wolbuild.api.builder.BuilderSessionEndReason;
import net.whispersoflore.wolbuild.api.builder.PreparedPaste;
import net.whispersoflore.wolbuild.api.events.BuilderOperationCompletedEvent;
import net.whispersoflore.wolbuild.api.events.BuilderOperationEvent;
import net.whispersoflore.wolbuild.api.events.BuilderSessionEndEvent;
import net.whispersoflore.wolbuild.api.events.BuilderSessionStartEvent;
import net.whispersoflore.wolbuild.api.worldedit.OperationResult;
import net.whispersoflore.wolbuild.api.worldedit.RegionBounds;
import net.whispersoflore.wolbuild.api.worldedit.WorldEditService;
import net.whispersoflore.wolbuild.core.WolLogger;
import org.bukkit.Server;
import org.bukkit.entity.Player;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * The real {@link BuilderService} implementation: composes session
 * lifecycle ({@link BuilderSessionManager}), permission checks
 * ({@link AuthorizationService}), and WorldEdit capability ({@link WorldEditService})
 * per docs/features/Builder-Mode.md and ADR-005. Never imports a WorldEdit
 * or LuckPerms type directly -- only the WOLBuild service contracts.
 */
public final class BuilderEngine implements BuilderService {

    private final BuilderSessionManager sessions;
    private final AuthorizationService authorization;
    private final WorldEditService worldEdit;
    private final Server server;
    private final WolLogger logger;

    public BuilderEngine(BuilderSessionManager sessions, AuthorizationService authorization,
                          WorldEditService worldEdit, Server server, WolLogger logger) {
        this.sessions = sessions;
        this.authorization = authorization;
        this.worldEdit = worldEdit;
        this.server = server;
        this.logger = logger;
    }

    @Override
    public Optional<BuilderSession> activeSession(UUID actorId) {
        return sessions.get(actorId);
    }

    @Override
    public BuilderResult startSession(Player actor) {
        UUID actorId = actor.getUniqueId();
        if (sessions.isActive(actorId)) {
            return BuilderResult.failure("session-already-active", "A builder session is already active.");
        }

        AuthorizationDecision decision = authorization.authorize(new AuthorizationRequest(actorId, "wolbuild.builder.mode"));
        if (!decision.allowed()) {
            return BuilderResult.failure(decision.reasonCode(), decision.message());
        }

        BuilderSessionStartEvent event = new BuilderSessionStartEvent(actor);
        server.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return BuilderResult.failure("start-cancelled", "Session start was cancelled.");
        }

        sessions.start(actorId);
        logger.debug("Builder session started for " + actorId);
        return BuilderResult.success("session-started");
    }

    @Override
    public BuilderResult endSession(UUID actorId, BuilderSessionEndReason reason) {
        Optional<BuilderSession> removed = sessions.remove(actorId);
        if (removed.isEmpty()) {
            return BuilderResult.failure("no-active-session", "No active builder session.");
        }

        server.getPluginManager().callEvent(new BuilderSessionEndEvent(actorId, reason));
        logger.debug("Builder session ended for " + actorId + " (" + reason + ")");
        return BuilderResult.success("session-ended");
    }

    @Override
    public BuilderResult submitOperation(Player actor, BuilderOperationRequest request) {
        UUID actorId = actor.getUniqueId();
        Optional<BuilderSession> sessionOpt = sessions.get(actorId);
        if (sessionOpt.isEmpty()) {
            return BuilderResult.failure("no-active-session", "Start a builder session first.");
        }

        AuthorizationDecision decision = authorization.authorize(
                new AuthorizationRequest(actorId, permissionFor(request.type())));
        if (!decision.allowed()) {
            return BuilderResult.failure(decision.reasonCode(), decision.message());
        }

        BuilderOperationEvent operationEvent = new BuilderOperationEvent(actor, request.type());
        server.getPluginManager().callEvent(operationEvent);
        if (operationEvent.isCancelled()) {
            return BuilderResult.failure("operation-cancelled", "Operation was cancelled.");
        }

        BuilderResult result = execute(actor, sessionOpt.get(), request);
        server.getPluginManager().callEvent(new BuilderOperationCompletedEvent(actor, request.type(), result.success()));
        return result;
    }

    private BuilderResult execute(Player actor, BuilderSession session, BuilderOperationRequest request) {
        return switch (request.type()) {
            case SELECT -> executeSelect(actor, session);
            case COPY -> executeCopy(actor, session);
            case PASTE_REQUEST -> executePasteRequest(actor, session, request);
            case UNDO -> fromOperationResult(worldEdit.undo(actor), "undo");
            case REDO -> fromOperationResult(worldEdit.redo(actor), "redo");
        };
    }

    private BuilderResult executeSelect(Player actor, BuilderSession session) {
        Optional<RegionBounds> selection = worldEdit.currentSelection(actor);
        if (selection.isEmpty()) {
            return BuilderResult.failure("no-selection", "No WorldEdit selection is defined.");
        }
        sessions.replace(session.actorId(), session.withSelection(selection.get()));
        return BuilderResult.success("selection-tracked");
    }

    private BuilderResult executeCopy(Player actor, BuilderSession session) {
        if (session.selection() == null) {
            return BuilderResult.failure("no-selection", "Create a selection first.");
        }
        return fromOperationResult(worldEdit.copySelectionToClipboard(actor), "copy");
    }

    private BuilderResult executePasteRequest(Player actor, BuilderSession session, BuilderOperationRequest request) {
        if (request.target() == null) {
            return BuilderResult.failure("missing-target", "A paste target position is required.");
        }
        Optional<RegionBounds> clipboard = worldEdit.clipboardBounds(actor);
        if (clipboard.isEmpty()) {
            return BuilderResult.failure("no-clipboard", "Copy something to the clipboard first.");
        }

        PreparedPaste prepared = new PreparedPaste(session.id(), session.actorId(), request.target(), clipboard.get(), Instant.now());
        sessions.replace(session.actorId(), session.withPendingPaste(prepared));
        return BuilderResult.success("paste-prepared");
    }

    private static BuilderResult fromOperationResult(OperationResult result, String reasonPrefix) {
        if (!result.success()) {
            return BuilderResult.failure(reasonPrefix + "-failed", result.errorMessage());
        }
        return BuilderResult.success(reasonPrefix + "-applied");
    }

    private static String permissionFor(BuilderOperationType type) {
        return switch (type) {
            case SELECT -> "wolbuild.tools.use";
            case COPY -> "wolbuild.clipboard.copy";
            case PASTE_REQUEST -> "wolbuild.clipboard.paste";
            case UNDO, REDO -> "wolbuild.builder.mode";
        };
    }
}
