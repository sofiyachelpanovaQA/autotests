package iteration1.api;

import api.generators.RandomModelGenerator;
import api.models.request_models.CreateUserRequestModel;
import api.models.response_models.AccountsResponseModel;
import api.models.response_models.UsersResponseModel;
import org.junit.jupiter.api.Test;
import api.steps.AdminSteps;
import api.steps.UserSteps;

public class CreateAccountTest extends BaseTest {

    @Test
    public void userCanCreateAccountTest() {
        CreateUserRequestModel user = RandomModelGenerator.generate(CreateUserRequestModel.class);
        long userId = AdminSteps.createUser(user).getId();
        long accountId = (new UserSteps(user).createAccount()).getId();
        UsersResponseModel[] users = AdminSteps.getUsers();

        try {
            softly.assertThat(users)
                    .flatExtracting(UsersResponseModel::getAccounts)
                    .extracting(AccountsResponseModel::getId)
                    .contains(accountId);
        } finally {
            AdminSteps.deleteUser(userId);
        }

    }

}


