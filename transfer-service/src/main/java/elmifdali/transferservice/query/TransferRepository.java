package elmifdali.transferservice.query;

import elmifdali.coreapi.transfer.TransferStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransferRepository extends JpaRepository<Transfer, String> {
    List<Transfer> findByBeneficiaryIdOrderByDateDesc(String beneficiaryId);

    List<Transfer> findByStatusOrderByDateDesc(TransferStatus status);

    List<Transfer> findAllByOrderByDateDesc();
}
