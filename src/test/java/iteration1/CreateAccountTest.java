package iteration1;

import generators.RandomModelGenerator;
import models.request_models.CreateUserRequestModel;
import models.response_models.AccountsResponseModel;
import models.response_models.UsersResponseModel;
import org.junit.jupiter.api.Test;
import steps.AdminSteps;
import steps.UserSteps;

public class CreateAccountTest extends BaseTest {

    @Test
    public void userCanCreateAccountTest() {
        CreateUserRequestModel user = RandomModelGenerator.generate(CreateUserRequestModel.class);
        long userId = AdminSteps.createUser(user).getId();
        long accountId = UserSteps.createAccount(user).getId();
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


