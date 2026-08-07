package net.whispersoflore.wolbuild.wego;

import net.whispersoflore.wolbuild.api.authorization.AuthorizationService;
import net.whispersoflore.wolbuild.api.wego.WeGoMappingService;
import net.whispersoflore.wolbuild.core.Module;
import net.whispersoflore.wolbuild.core.ServiceRegistry;
import net.whispersoflore.wolbuild.core.WolLogger;
import net.whispersoflore.wolbuild.storage.WeGoMappingRepository;

/**
 * The WeGo mapping module (docs/features/WeGo-Integration.md). Requires
 * {@link AuthorizationService} + {@link WeGoMappingRepository} --
 * deliberately NOT the {@code WeGoHook}'s probed health. Mapping
 * configuration is local, administrator-entered bookkeeping that never
 * calls WeGo (see {@link WeGoMappingManager}'s javadoc); it should exist
 * and stay usable exactly like every other admin capability regardless of
 * whether the WeGo plugin happens to be installed at this exact moment
 * (e.g. an administrator pre-configuring mappings before WeGo is
 * installed). This mirrors {@code AssetModule}'s precedent of a module
 * whose real dependency profile differs from its integration's namesake.
 */
public final class WeGoModule implements Module {

    @Override
    public String id() {
        return "wego";
    }

    @Override
    public String name() {
        return "WeGo Integration";
    }

    @Override
    public void enable(ServiceRegistry services) {
        AuthorizationService authorization = services.require(AuthorizationService.class);
        WeGoMappingRepository repository = services.require(WeGoMappingRepository.class);
        WolLogger logger = services.require(WolLogger.class);

        services.register(WeGoMappingService.class, new WeGoMappingManager(authorization, repository, logger));
    }

    @Override
    public void disable() {
        // Nothing durable to flush; all state already lives in storage.
    }
}
