package api.models.response_models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserTransferMoneyResponse {
    private long senderAccountId;
    private long receiverAccountId;
    private double amount;
    private String message;
}
