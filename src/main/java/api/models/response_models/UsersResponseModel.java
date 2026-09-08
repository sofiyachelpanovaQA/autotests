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
public class UsersResponseModel extends BaseModel {
    private Long id;
    private String username;
    private String password;
    private String name;
    private String role;
    private List<AccountsResponseModel> accounts;
}
