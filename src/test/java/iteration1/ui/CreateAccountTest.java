package iteration1.ui;

import api.models.response_models.AccountsResponseModel;
import common.annotations.UserSession;
import common.storage.SessionStorage;
import org.junit.jupiter.api.Test;
import ui.pages.BankAlert;
import ui.pages.UserDashboard;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

public class CreateAccountTest extends BaseUiTest {

    @Test
    @UserSession
    public void userCanCreateAccountTest() {

        new UserDashboard().open().createNewAccount();

        AccountsResponseModel[] createdAccounts = SessionStorage.getSteps().getAccounts();
        assertThat(createdAccounts).hasSize(1);
        String accountNumber = Arrays.stream(createdAccounts).findFirst().get().getAccountNumber();

        new UserDashboard().chekAlertMessageAndAccept(BankAlert.NEW_ACCOUNT_CREATED.getMessage() + accountNumber);
        assertThat(Arrays.stream(createdAccounts).findFirst().get().getBalance()).isZero();

    }
}
