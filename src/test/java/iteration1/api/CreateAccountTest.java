package iteration1.api;

import api.dao.AccountDao;
import api.dao.comparison.DaoAndModelAssertions;
import api.generators.RandomModelGenerator;
import api.models.request_models.CreateUserRequestModel;
import api.models.response_models.AccountsResponseModel;
import api.models.response_models.UserCreateAccountResponseModel;
import api.models.response_models.UsersResponseModel;
import api.steps.DataBaseSteps;
import org.junit.jupiter.api.Test;
import api.steps.AdminSteps;
import api.steps.UserSteps;

public class CreateAccountTest extends BaseTest {

    @Test
    public void userCanCreateAccountTest() {
        CreateUserRequestModel user = RandomModelGenerator.generate(CreateUserRequestModel.class);
        createUser(user);

        UserCreateAccountResponseModel createAccountResponse = new UserSteps(user).createAccount();
        long accountId = createAccountResponse.getId();
        UsersResponseModel[] users = AdminSteps.getUsers();

        softly.assertThat(users)
                .flatExtracting(UsersResponseModel::getAccounts)
                .extracting(AccountsResponseModel::getId)
                .contains(accountId);

        AccountDao accountDao = DataBaseSteps.getAccountById(accountId);
        DaoAndModelAssertions.assertThat(createAccountResponse, accountDao).match();

    }

}


