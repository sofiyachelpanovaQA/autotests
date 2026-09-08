package api.models.request_models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import api.models.BaseModel;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserTransferMoneyRequest extends BaseModel {
    private long senderAccountId;
    private long receiverAccountId;
    private double amount;
    private String description;
}
