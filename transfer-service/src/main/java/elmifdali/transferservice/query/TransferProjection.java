package elmifdali.transferservice.query;

import elmifdali.coreapi.transfer.TransferEvents.TransferCanceledEvent;
import elmifdali.coreapi.transfer.TransferEvents.TransferCreatedEvent;
import elmifdali.coreapi.transfer.TransferEvents.TransferExecutedEvent;
import elmifdali.coreapi.transfer.TransferEvents.TransferRejectedEvent;
import elmifdali.coreapi.transfer.TransferQueries.GetAllTransfersQuery;
import elmifdali.coreapi.transfer.TransferQueries.GetTransferByIdQuery;
import elmifdali.coreapi.transfer.TransferQueries.GetTransfersByBeneficiaryQuery;
import elmifdali.coreapi.transfer.TransferQueries.GetTransfersByStatusQuery;
import elmifdali.coreapi.transfer.TransferQueries.TransferDTO;
import elmifdali.coreapi.transfer.TransferQueries.TransferList;
import elmifdali.coreapi.transfer.TransferStatus;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.ResetHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@ProcessingGroup("transfers")
public class TransferProjection {

    private final TransferRepository repository;

    public TransferProjection(TransferRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    @Transactional
    public void on(TransferCreatedEvent e) {
        repository.save(new Transfer(e.id(), e.beneficiaryId(), e.sourceRib(), e.amount(), e.description(),
                e.date(), e.type(), e.status()));
    }

    @EventHandler
    @Transactional
    public void on(TransferExecutedEvent e) {
        repository.findById(e.id()).ifPresent(t -> t.changeStatus(TransferStatus.EXECUTED, null, e.date()));
    }

    @EventHandler
    @Transactional
    public void on(TransferRejectedEvent e) {
        repository.findById(e.id()).ifPresent(t -> t.changeStatus(TransferStatus.REJECTED, e.reason(), e.date()));
    }

    @EventHandler
    @Transactional
    public void on(TransferCanceledEvent e) {
        repository.findById(e.id()).ifPresent(t -> t.changeStatus(TransferStatus.CANCELED, null, e.date()));
    }

    @ResetHandler
    public void reset() {
        repository.deleteAll();
    }

    @QueryHandler
    public TransferList handle(GetAllTransfersQuery query) {
        return toList(repository.findAllByOrderByDateDesc());
    }

    @QueryHandler
    public TransferDTO handle(GetTransferByIdQuery query) {
        return repository.findById(query.id()).map(Transfer::toDto)
                .orElseThrow(() -> new IllegalArgumentException("Virement introuvable : " + query.id()));
    }

    @QueryHandler
    public TransferList handle(GetTransfersByBeneficiaryQuery query) {
        return toList(repository.findByBeneficiaryIdOrderByDateDesc(query.beneficiaryId()));
    }

    @QueryHandler
    public TransferList handle(GetTransfersByStatusQuery query) {
        return toList(repository.findByStatusOrderByDateDesc(query.status()));
    }

    private static TransferList toList(List<Transfer> transfers) {
        return new TransferList(transfers.stream().map(Transfer::toDto).toList());
    }
}
