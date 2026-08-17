package iteration2.ui;

import api.generators.RandomData;
import api.models.response_models.AccountsResponseModel;
import common.annotations.UserAccount;
import common.annotations.UserDeposit;
import common.annotations.UserSession;
import common.storage.SessionStorage;
import iteration1.ui.BaseUiTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ui.pages.BankAlert;
import ui.pages.TransferField;
import ui.pages.TransferMoney;
import ui.pages.UserDashboard;

import java.util.List;
import java.util.stream.Stream;

import static com.codeborne.selenide.Condition.visible;

public class TransferMoneyUserUiTest extends BaseUiTest {
    @Test
    @UserSession
    public void userCanOpenTransferMoneyPageUiTest() {
        new UserDashboard().open().goToTransferMoneyPage().getMakeATransferText().shouldBe(visible);
    }

    @Test
    @UserSession
    @UserAccount(2)
    @UserDeposit(value = 3)
    public void userCanTransferMoneyBetweenHisAccountsUiTest() {
        long firstAccountId = SessionStorage.getAccount(1).getId();
        String secondAccountNumber = SessionStorage.getAccount(2).getAccountNumber();
        double amount = RandomData.getAmount();

        List<AccountsResponseModel> userAccountsBefore = SessionStorage.getActualAccounts();
        double firstAccountBalanceBefore = userAccountsBefore.getFirst().getBalance();
        double secondAccountBalanceBefore = userAccountsBefore.getLast().getBalance();

        new TransferMoney().open()
                .fillForm(
                        firstAccountId,
                        RandomData.getName(),
                        secondAccountNumber,
                        amount,
                        true)
                .transfer()
                .chekAlertMessageAndAccept(BankAlert.SUCCESSFULLY_TRANSFERRED.format(amount, secondAccountNumber));

        List<AccountsResponseModel> userAccountsAfter = SessionStorage.getActualAccounts();
        double firstAccountBalanceAfter = userAccountsAfter.getFirst().getBalance();
        double secondAccountBalanceAfter = userAccountsAfter.getLast().getBalance();

        softly.assertThat(firstAccountBalanceAfter).isEqualTo(firstAccountBalanceBefore - amount);
        softly.assertThat(secondAccountBalanceAfter).isEqualTo(secondAccountBalanceBefore + amount);
    }

    static Stream<Arguments> invalidTransferData() {
        return Stream.of(
                Arguments.of(TransferField.ACCOUNT),
                Arguments.of(TransferField.RECIPIENT_NAME),
                Arguments.of(TransferField.RECIPIENT_ACCOUNT_NUMBER),
                Arguments.of(TransferField.AMOUNT),
                Arguments.of(TransferField.CHECKBOX)
        );
    }
    @ParameterizedTest
    @MethodSource("invalidTransferData")
    @UserSession
    @UserAccount(2)
    @UserDeposit(value = 3)
    public void userCanNotTransferMoneyIfOneFieldIsEmptyUiTest(TransferField type) {
        long firstAccountId = SessionStorage.getAccount(1).getId();
        String secondAccountNumber = SessionStorage.getAccount(2).getAccountNumber();
        double amount = RandomData.getAmount();
        List<AccountsResponseModel> userAccountsBefore = SessionStorage.getActualAccounts();
        double firstAccountBalanceBefore = userAccountsBefore.getFirst().getBalance();
        double secondAccountBalanceBefore = userAccountsBefore.getLast().getBalance();

        new TransferMoney().open()
                .fillForm(
                        firstAccountId,
                        RandomData.getName(),
                        secondAccountNumber,
                        amount,
                        true,
                        type)
                .transfer()
                .chekAlertMessageAndAccept(BankAlert.PLEASE_FILL_ALL_FIELDS_AND_CONFIRM.getMessage());

        List<AccountsResponseModel> userAccountsAfter = SessionStorage.getActualAccounts();
        double firstAccountBalanceAfter = userAccountsAfter.getFirst().getBalance();
        double secondAccountBalanceAfter = userAccountsAfter.getLast().getBalance();

        softly.assertThat(firstAccountBalanceAfter).isEqualTo(firstAccountBalanceBefore);
        softly.assertThat(secondAccountBalanceAfter).isEqualTo(secondAccountBalanceBefore);
    }

    @Test
    @UserSession
    @UserAccount
    @UserDeposit(value = 3)
    public void userCanNotTransferMoneyToNonExistAccount() {
        long accountId = SessionStorage.getAccount(1).getId();
        double amount = RandomData.getAmount();
        List<AccountsResponseModel> userAccountsBefore = SessionStorage.getActualAccounts();
        double accountBalanceBefore = userAccountsBefore.getFirst().getBalance();

        new TransferMoney().open()
                .fillForm(
                        accountId,
                        RandomData.getName(),
                        RandomData.getNonExistAccountNumber(accountId),
                        amount,
                        true)
                .transfer()
                .chekAlertMessageAndAccept(BankAlert.NO_USER_FOUND_WITH_THIS_ACCOUNT_NUMBER.getMessage());

        List<AccountsResponseModel> userAccountsAfter = SessionStorage.getActualAccounts();
        double accountBalanceAfter = userAccountsAfter.getFirst().getBalance();

        softly.assertThat(accountBalanceAfter).isEqualTo(accountBalanceBefore);
    }


}
