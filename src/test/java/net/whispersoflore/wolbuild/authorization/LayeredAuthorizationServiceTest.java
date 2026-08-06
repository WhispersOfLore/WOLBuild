package net.whispersoflore.wolbuild.authorization;

import net.whispersoflore.wolbuild.api.authorization.AuthorizationDecision;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationRequest;
import net.whispersoflore.wolbuild.api.authorization.AuthorizationResult;
import net.whispersoflore.wolbuild.core.WolLogger;
import net.whispersoflore.wolbuild.storage.AuditRecord;
import net.whispersoflore.wolbuild.storage.AuditRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LayeredAuthorizationServiceTest {

    private static final class RecordingAuditRepository implements AuditRepository {
        final List<AuditRecord> recorded = new CopyOnWriteArrayList<>();

        @Override
        public CompletableFuture<Void> record(AuditRecord record) {
            recorded.add(record);
            return CompletableFuture.completedFuture(null);
        }

        @Override
        public CompletableFuture<List<AuditRecord>> recent(int limit) {
            return CompletableFuture.completedFuture(List.copyOf(recorded));
        }
    }

    private static WolLogger logger() {
        return new WolLogger(Logger.getLogger("test"), () -> false);
    }

    @Test
    void grantsWhenTheBasePermissionResolvesTrue() {
        UUID actor = UUID.randomUUID();
        RecordingAuditRepository audit = new RecordingAuditRepository();
        LayeredAuthorizationService service = new LayeredAuthorizationService(
                (id, node) -> Optional.of(true), audit, logger());

        AuthorizationDecision decision = service.authorize(new AuthorizationRequest(actor, "wolbuild.use"));

        assertTrue(decision.allowed());
        assertEquals(AuthorizationResult.ALLOWED, decision.result());
        assertEquals(1, audit.recorded.size());
        assertTrue(audit.recorded.get(0).allowed());
    }

    @Test
    void deniesAndAuditsWhenTheBasePermissionResolvesFalse() {
        UUID actor = UUID.randomUUID();
        RecordingAuditRepository audit = new RecordingAuditRepository();
        LayeredAuthorizationService service = new LayeredAuthorizationService(
                (id, node) -> Optional.of(false), audit, logger());

        AuthorizationDecision decision = service.authorize(new AuthorizationRequest(actor, "wolbuild.admin"));

        assertFalse(decision.allowed());
        assertEquals("base-permission-denied", decision.reasonCode());
        assertEquals(1, audit.recorded.size());
        assertFalse(audit.recorded.get(0).allowed());
        assertEquals("wolbuild.admin", audit.recorded.get(0).action());
    }

    @Test
    void failsClosedWhenThePermissionCannotBeResolved() {
        UUID actor = UUID.randomUUID();
        RecordingAuditRepository audit = new RecordingAuditRepository();
        LayeredAuthorizationService service = new LayeredAuthorizationService(
                (id, node) -> Optional.empty(), audit, logger());

        AuthorizationDecision decision = service.authorize(new AuthorizationRequest(actor, "wolbuild.use"));

        assertFalse(decision.allowed());
        assertEquals("base-permission-unresolved", decision.reasonCode());
    }

    @Test
    void auditFailureDoesNotPropagateToTheCaller() {
        UUID actor = UUID.randomUUID();
        AuditRepository failingAudit = new AuditRepository() {
            @Override
            public CompletableFuture<Void> record(AuditRecord record) {
                return CompletableFuture.failedFuture(new RuntimeException("db down"));
            }

            @Override
            public CompletableFuture<List<AuditRecord>> recent(int limit) {
                return CompletableFuture.completedFuture(List.of());
            }
        };
        LayeredAuthorizationService service = new LayeredAuthorizationService(
                (id, node) -> Optional.of(true), failingAudit, logger());

        AuthorizationDecision decision = service.authorize(new AuthorizationRequest(actor, "wolbuild.use"));

        assertTrue(decision.allowed());
    }
}
