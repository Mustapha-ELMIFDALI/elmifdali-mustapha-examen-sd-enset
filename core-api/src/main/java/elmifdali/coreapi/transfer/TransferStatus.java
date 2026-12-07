package elmifdali.coreapi.transfer;

import java.util.Map;
import java.util.Set;

/**
 * Etats d'un virement et transitions autorisees :
 * PENDING -> EXECUTED | REJECTED | CANCELED
 * EXECUTED, REJECTED et CANCELED sont des etats finaux.
 */
public enum TransferStatus {
    PENDING, EXECUTED, REJECTED, CANCELED;

    private static final Map<TransferStatus, Set<TransferStatus>> TRANSITIONS = Map.of(
            PENDING, Set.of(EXECUTED, REJECTED, CANCELED),
            EXECUTED, Set.of(),
            REJECTED, Set.of(),
            CANCELED, Set.of()
    );

    public boolean canMoveTo(TransferStatus target) {
        return TRANSITIONS.get(this).contains(target);
    }

    public boolean isFinal() {
        return TRANSITIONS.get(this).isEmpty();
    }
}
