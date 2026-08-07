package net.whispersoflore.wolbuild.asset;

import net.whispersoflore.wolbuild.api.catalog.RecentEntry;
import net.whispersoflore.wolbuild.api.catalog.RecentsService;
import net.whispersoflore.wolbuild.storage.RecentsRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class RecentsManager implements RecentsService {

    private final RecentsRepository repository;

    public RecentsManager(RecentsRepository repository) {
        this.repository = repository;
    }

    @Override
    public void record(UUID playerId, String resourceType, UUID resourceId) {
        repository.recordUse(new RecentEntry(playerId, resourceType, resourceId, Instant.now())).join();
    }

    @Override
    public List<RecentEntry> list(UUID playerId, int limit) {
        return repository.list(playerId, limit).join();
    }

    @Override
    public void clear(UUID playerId) {
        repository.clear(playerId).join();
    }
}
