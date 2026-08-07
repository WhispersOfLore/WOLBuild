package net.whispersoflore.wolbuild.storage;

import net.whispersoflore.wolbuild.api.wego.WeGoMapping;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public interface WeGoMappingRepository {

    CompletableFuture<Void> save(WeGoMapping mapping);

    CompletableFuture<Void> remove(UUID id);

    CompletableFuture<Optional<WeGoMapping>> findByExternal(String externalType, String externalId);

    /** Newest first. */
    CompletableFuture<List<WeGoMapping>> list();
}
