package net.whispersoflore.wolbuild.integrations;

import net.whispersoflore.wolbuild.api.integration.IntegrationHealth;
import net.whispersoflore.wolbuild.api.integration.IntegrationService;
import net.whispersoflore.wolbuild.api.integration.IntegrationStatus;
import net.whispersoflore.wolbuild.core.WolLogger;
import org.bukkit.Server;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Registers {@link IntegrationHook}s and probes them against the running
 * server, implementing the public {@link IntegrationService} contract
 * (docs/ARCHITECTURE_AUDIT.md "Integration strategy"). An unhealthy
 * optional adapter never affects another adapter's probe; an unhealthy
 * required adapter is logged clearly but does not stop WOLBuild itself
 * from enabling -- it only means operational modules refuse to enable
 * later (Phase 2+).
 */
public final class IntegrationManager implements IntegrationService {

    private final WolLogger logger;
    private final Map<String, IntegrationHook> hooks = new LinkedHashMap<>();
    private final Map<String, IntegrationStatus> statuses = new LinkedHashMap<>();

    public IntegrationManager(WolLogger logger) {
        this.logger = logger;
    }

    public void register(IntegrationHook hook) {
        hooks.put(hook.id(), hook);
    }

    /** Probes every registered hook and stores the resulting snapshot. */
    public void probeAll(Server server) {
        for (IntegrationHook hook : hooks.values()) {
            IntegrationStatus status;
            try {
                status = hook.probe(server);
            } catch (Exception e) {
                logger.error("Integration probe threw for " + hook.id(), e);
                status = IntegrationStatus.unavailable(hook.id(), hook.displayName(), hook.required(),
                        "Probe failed: " + e.getMessage());
            }
            statuses.put(hook.id(), status);
            logStatus(status);
        }
    }

    private void logStatus(IntegrationStatus status) {
        String kind = status.required() ? "required" : "optional";
        switch (status.health()) {
            case AVAILABLE -> logger.info(status.displayName() + " (" + kind + "): available"
                    + (status.detectedVersion() != null ? " (" + status.detectedVersion() + ")" : ""));
            case DEGRADED -> logger.warn(status.displayName() + " (" + kind + "): degraded - " + status.message());
            case UNAVAILABLE -> {
                String message = status.displayName() + " (" + kind + "): unavailable - " + status.message();
                if (status.required()) {
                    logger.warn(message);
                } else {
                    logger.debug(message);
                }
            }
        }
    }

    @Override
    public Optional<IntegrationStatus> status(String id) {
        return Optional.ofNullable(statuses.get(id));
    }

    @Override
    public Collection<IntegrationStatus> all() {
        return List.copyOf(statuses.values());
    }

    @Override
    public boolean requiredIntegrationsHealthy() {
        return statuses.values().stream()
                .filter(IntegrationStatus::required)
                .allMatch(status -> status.health() == IntegrationHealth.AVAILABLE);
    }
}
