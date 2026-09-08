package api.models.response_models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TransactionResponseModel {
    private long id;
    private double amount;
    private String type;
    private String timestamp;
    private String relatedAccount;
    private long relatedAccountId;
    private double amountAsDouble;
    private String timestampAsString;
}
