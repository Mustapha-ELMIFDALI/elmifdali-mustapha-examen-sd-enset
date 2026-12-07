package elmifdali.beneficiaryservice.query;

import elmifdali.coreapi.beneficiary.BeneficiaryEvents.BeneficiaryCreatedEvent;
import elmifdali.coreapi.beneficiary.BeneficiaryEvents.BeneficiaryDeletedEvent;
import elmifdali.coreapi.beneficiary.BeneficiaryEvents.BeneficiaryUpdatedEvent;
import elmifdali.coreapi.beneficiary.BeneficiaryQueries.BeneficiaryDTO;
import elmifdali.coreapi.beneficiary.BeneficiaryQueries.BeneficiaryList;
import elmifdali.coreapi.beneficiary.BeneficiaryQueries.GetAllBeneficiariesQuery;
import elmifdali.coreapi.beneficiary.BeneficiaryQueries.GetBeneficiaryByIdQuery;
import elmifdali.coreapi.beneficiary.BeneficiaryQueries.SearchBeneficiariesQuery;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.ResetHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ProcessingGroup("beneficiaries")
public class BeneficiaryProjection {

    private final BeneficiaryRepository repository;

    public BeneficiaryProjection(BeneficiaryRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    @Transactional
    public void on(BeneficiaryCreatedEvent event) {
        repository.save(new Beneficiary(event.id(), event.nom(), event.prenom(), event.rib(), event.type()));
    }

    @EventHandler
    @Transactional
    public void on(BeneficiaryUpdatedEvent event) {
        repository.findById(event.id())
                .ifPresent(b -> b.update(event.nom(), event.prenom(), event.rib(), event.type()));
    }

    @EventHandler
    @Transactional
    public void on(BeneficiaryDeletedEvent event) {
        repository.deleteById(event.id());
    }

    @ResetHandler
    public void reset() {
        repository.deleteAll();
    }

    @QueryHandler
    public BeneficiaryList handle(GetAllBeneficiariesQuery query) {
        return new BeneficiaryList(repository.findAll().stream().map(Beneficiary::toDto).toList());
    }

    @QueryHandler
    public BeneficiaryDTO handle(GetBeneficiaryByIdQuery query) {
        return repository.findById(query.id())
                .map(Beneficiary::toDto)
                .orElseThrow(() -> new BeneficiaryNotFoundException(query.id()));
    }

    @QueryHandler
    public BeneficiaryList handle(SearchBeneficiariesQuery query) {
        String kw = query.keyword() == null ? "" : query.keyword();
        return new BeneficiaryList(repository.findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(kw, kw)
                .stream().map(Beneficiary::toDto).toList());
    }
}
