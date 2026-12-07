package elmifdali.beneficiaryservice.query;

import elmifdali.coreapi.beneficiary.BeneficiaryQueries.BeneficiaryDTO;
import elmifdali.coreapi.beneficiary.BeneficiaryType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;

@Entity
public class Beneficiary {
    @Id
    private String id;
    private String nom;
    private String prenom;
    private String rib;
    @Enumerated(EnumType.STRING)
    private BeneficiaryType type;

    protected Beneficiary() {
    }

    public Beneficiary(String id, String nom, String prenom, String rib, BeneficiaryType type) {
        this.id = id;
        update(nom, prenom, rib, type);
    }

    public void update(String nom, String prenom, String rib, BeneficiaryType type) {
        this.nom = nom;
        this.prenom = prenom;
        this.rib = rib;
        this.type = type;
    }

    public BeneficiaryDTO toDto() {
        return new BeneficiaryDTO(id, nom, prenom, rib, type);
    }

    public String getId() {
        return id;
    }
}
