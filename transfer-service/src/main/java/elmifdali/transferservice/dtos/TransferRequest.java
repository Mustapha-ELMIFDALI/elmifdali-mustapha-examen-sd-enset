package elmifdali.transferservice.dtos;

import elmifdali.coreapi.transfer.TransferType;

import java.math.BigDecimal;

public record TransferRequest(String beneficiaryId, String sourceRib, BigDecimal amount, String description,
                              TransferType type) {
}
