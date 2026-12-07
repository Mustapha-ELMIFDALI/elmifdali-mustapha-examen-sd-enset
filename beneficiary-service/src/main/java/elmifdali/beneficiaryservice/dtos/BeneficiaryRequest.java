package elmifdali.beneficiaryservice.dtos;

import elmifdali.coreapi.beneficiary.BeneficiaryType;

public record BeneficiaryRequest(String nom, String prenom, String rib, BeneficiaryType type) {
}
