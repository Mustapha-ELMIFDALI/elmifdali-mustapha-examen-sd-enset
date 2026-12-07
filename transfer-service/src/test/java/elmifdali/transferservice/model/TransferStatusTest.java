package elmifdali.transferservice.model;

import elmifdali.coreapi.transfer.TransferStatus;
import org.junit.jupiter.api.Test;

import static elmifdali.coreapi.transfer.TransferStatus.*;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransferStatusTest {

    @Test
    void transitionsAutoriseesDepuisPending() {
        assertTrue(PENDING.canMoveTo(EXECUTED));
        assertTrue(PENDING.canMoveTo(REJECTED));
        assertTrue(PENDING.canMoveTo(CANCELED));
        assertFalse(PENDING.canMoveTo(PENDING));
    }

    @Test
    void etatsFinaux() {
        for (TransferStatus s : new TransferStatus[]{EXECUTED, REJECTED, CANCELED}) {
            assertTrue(s.isFinal());
            for (TransferStatus cible : TransferStatus.values()) {
                assertFalse(s.canMoveTo(cible), s + " -> " + cible);
            }
        }
    }
}
