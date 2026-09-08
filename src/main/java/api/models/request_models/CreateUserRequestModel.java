package api.models.request_models;

import api.configs.Config;
import api.models.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import api.models.BaseModel;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CreateUserRequestModel extends BaseModel {
    private String username;
    private String password;
    private String role;

    public static CreateUserRequestModel getAdmin() {
        return CreateUserRequestModel.builder()
                .username(Config.getProperty("admin.username"))
                .password(Config.getProperty("admin.password"))
                .role(UserRole.ADMIN.toString())
                .build();
    }
}
