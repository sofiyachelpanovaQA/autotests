package iteration2.ui;

import api.generators.*;
import api.models.request_models.UserDepositMoneyRequestModel;
import api.models.response_models.AccountsResponseModel;
import api.steps.UserSteps;
import common.annotations.UserAccount;
import common.annotations.UserSession;
import common.storage.SessionStorage;
import iteration1.ui.BaseUiTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ui.elements.UserAccounts;
import ui.pages.BankAlert;
import ui.pages.DepositMoney;
import ui.pages.UserDashboard;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static api.generators.Repeat.repeat;
import static com.codeborne.selenide.Condition.visible;

public class DepositMoneyUserUiTest extends BaseUiTest {
    @Test
    @UserSession
    public void userCanOpenDepositMoneyPageUiTest() {
        new UserDashboard().open().goToDepositMoneyPage().getDepositMoneyText().shouldBe(visible);
    }

    @Test
    @UserSession
    @UserAccount
    public void userCanGetAccountsUiTest() {
        UserSteps userSteps = SessionStorage.getSteps();

        repeat(RandomData.getRepeatCount(),
                () -> {
            long accountId = userSteps.createAccount().getId();
            UserDepositMoneyRequestModel request = RandomModelGenerator.generate(UserDepositMoneyRequestModel.class);
            request.setId(accountId);
            userSteps.depositMoney(request);
        });
        AccountsResponseModel[] expectedAccountList = userSteps.getAccounts();

        List<UserAccounts> actualAccountList =
                new DepositMoney().open().openAccountsDropdown(expectedAccountList.length).getAccounts();

        Map<String, Double> expectedAccountsFromApi = Arrays.stream(expectedAccountList)
                .collect(Collectors.toMap(
                        AccountsResponseModel::getAccountNumber,
                        AccountsResponseModel::getBalance
                ));

        Map<String, Double> actualAccountsFromUi = actualAccountList.stream()
                .collect(Collectors.toMap(
                     UserAccounts::getAccountNumber,
                     UserAccounts::getBalance
                ));

        softly.assertThat(actualAccountsFromUi)
                .containsExactlyInAnyOrderEntriesOf(expectedAccountsFromApi);
    }

    @Test
    @UserSession
    @UserAccount
    public void userCanDepositMoneyUiTest() {
        long accountId = SessionStorage.getAccount().getId();
        String accountNumber = SessionStorage.getAccount().getAccountNumber();
        double balance = RandomData.getBalance();

        new DepositMoney().open()
                .chooseAccount(accountId)
                .enterBalance(balance)
                .deposit()
                .chekAlertMessageAndAccept(BankAlert.SUCCESSFULLY_DEPOSITED.format(balance, accountNumber));

        double expectedBalance = Arrays.stream(SessionStorage.getSteps().getAccounts())
                .findFirst().get().getBalance();
        softly.assertThat(balance).isEqualTo(expectedBalance);
    }


    public static Stream<Arguments> balanceInvalidData() {
        return Stream.of(
                Arguments.of(InvalidAmountType.LESS_THEN_MIN, BankAlert.PLEASE_ENTER_A_VALID_AMOUNT),
                Arguments.of(InvalidAmountType.MORE_THEN_MAX, BankAlert.PLEASE_DEPOSIT_LESS_OR_EQUAL_TO_5000));
    }
    @ParameterizedTest
    @MethodSource("balanceInvalidData")
    @UserSession
    @UserAccount
    public void userCanNotDepositMoneyWithIncorrectBalanceUiTest(InvalidAmountType type, BankAlert alert) {
        double balance = RandomData.getInvalidBalance(type);
        long accountId = SessionStorage.getAccount().getId();

        new DepositMoney().open()
                .chooseAccount(accountId)
                .enterBalance(balance)
                .deposit()
                .chekAlertMessageAndAccept(alert.getMessage());

        double actualBalance = Arrays.stream(SessionStorage.getSteps().getAccounts()).findFirst().get().getBalance();
        softly.assertThat(actualBalance).isZero();
    }

    @Test
    @UserSession
    @UserAccount
    public void userCanNotDepositMoneyWithoutChosenAccountUiTest() {
        double balance = RandomData.getBalance();

        new DepositMoney().open()
                .enterBalance(balance)
                .deposit()
                .chekAlertMessageAndAccept(BankAlert.PLEASE_SELECT_AN_ACCOUNT.getMessage());

        double actualBalance = SessionStorage.getAccount().getBalance();
        softly.assertThat(actualBalance).isZero();
    }

}
