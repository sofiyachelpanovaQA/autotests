package api.models.response_models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import api.models.BaseModel;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserDepositMoneyResponseModel extends BaseModel {
    private long id;
    private String accountNumber;
    private double balance;
    private double depositAmount;
    private long transactionId;
    private List<TransactionResponseModel> transactions;
}
