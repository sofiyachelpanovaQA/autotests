package iteration1.ui;

import api.models.response_models.AccountsResponseModel;
import common.annotations.UserSession;
import common.storage.SessionStorage;
import org.junit.jupiter.api.Test;
import ui.pages.BankAlert;
import ui.pages.UserDashboard;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

public class CreateAccountUiTest extends BaseUiTest {

    @Test
    @UserSession
    public void userCanCreateAccountTest() {

        new UserDashboard().open()
                .createNewAccount()
                .chekAlertMessageAndAccept(BankAlert.NEW_ACCOUNT_CREATED.getMessage());

        AccountsResponseModel[] createdAccounts = SessionStorage.getSteps().getAccounts();
        String accountNumber = Arrays.stream(createdAccounts).findFirst().get().getAccountNumber();
        assertThat(createdAccounts).hasSize(1);

        assertThat(Arrays.stream(createdAccounts).findFirst().get().getBalance()).isZero();

    }
}
