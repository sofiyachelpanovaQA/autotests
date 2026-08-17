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
public class UserCreateAccountResponseModel extends BaseModel {
    private long id;
    private String accountNumber;
    private double balance;
    private List<TransactionResponseModel> transactions;
}
