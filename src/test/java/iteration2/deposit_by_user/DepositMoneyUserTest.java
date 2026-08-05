package iteration2.deposit_by_user;

import generators.InvalidAmountType;
import generators.RandomData;
import generators.RandomModelGenerator;
import iteration1.BaseTest;
import models.request_models.CreateUserRequestModel;
import models.request_models.UserDepositMoneyRequestModel;
import models.response_models.TransactionResponseModel;
import models.response_models.UserDepositMoneyResponseModel;
import org.apache.commons.lang3.RandomUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import requests.skelethon.Endpoint;
import requests.skelethon.requesters.CrudRequester;
import specs.RequestSpecs;
import specs.ResponseSpecs;
import steps.AdminSteps;
import steps.UserSteps;


import java.util.Arrays;

import static generators.Repeat.repeat;



public class DepositMoneyUserTest extends BaseTest {

    @Test
    public void userCanDepositMoneyIntoHisAccount() {
        CreateUserRequestModel user = RandomModelGenerator.generate(CreateUserRequestModel.class);
        long userId = AdminSteps.createUser(user).getId();
        long accountId = UserSteps.createAccount(user).getId();

        try {
            UserDepositMoneyRequestModel request = RandomModelGenerator.generate(UserDepositMoneyRequestModel.class);
            request.setId(accountId);
            double amount = request.getBalance();
            UserDepositMoneyResponseModel userDepositMoneyResponse = UserSteps.depositMoney(request, user);

            TransactionResponseModel transactionFromDepositMoneyResponse = userDepositMoneyResponse.getTransactions().getLast();

            softly.assertThat(userDepositMoneyResponse)
                    .usingRecursiveComparison()
                    .ignoringFields("accountNumber", "transactions")
                    .isEqualTo(request);

            softly.assertThat(transactionFromDepositMoneyResponse.getAmount())
                    .isEqualTo(amount);

            TransactionResponseModel transactionFromGetTransactionRequest = Arrays.stream(UserSteps.getTransactions(user, accountId)).toList().getLast();
            softly.assertThat(transactionFromGetTransactionRequest)
                    .usingRecursiveComparison()
                    .isEqualTo(transactionFromDepositMoneyResponse);

        } finally {
            AdminSteps.deleteUser(userId);
        }

    }

    @Test
    public void userCanDepositMoneyMultipleTimes() {
        CreateUserRequestModel user = RandomModelGenerator.generate(CreateUserRequestModel.class);
        long userId = AdminSteps.createUser(user).getId();
        long accountId = UserSteps.createAccount(user).getId();
        int repeatCount = RandomUtils.nextInt(0, 10);

        try {
            UserDepositMoneyRequestModel request = RandomModelGenerator.generate(UserDepositMoneyRequestModel.class);
            request.setId(accountId);
            double amount = request.getBalance();

            repeat(repeatCount, () -> UserSteps.depositMoney(request, user));

            TransactionResponseModel[] transactions = UserSteps.getTransactions(user, accountId);
            double actualSum = Arrays.stream(transactions)
                            .mapToDouble(TransactionResponseModel::getAmount)
                                    .sum();

            softly.assertThat(actualSum)
                    .isEqualTo(amount * repeatCount);

        } finally {
            AdminSteps.deleteUser(userId);
        }

    }

    @ParameterizedTest
    @ValueSource(doubles = {5000.00, 0.01, 4999.99})
    public void userCanDepositMoneyWithCornerAmounts(double amount) {
        CreateUserRequestModel user = RandomModelGenerator.generate(CreateUserRequestModel.class);
        long userId = AdminSteps.createUser(user).getId();
        long accountId = UserSteps.createAccount(user).getId();

        try {
            UserDepositMoneyRequestModel request = RandomModelGenerator.generate(UserDepositMoneyRequestModel.class);
            request.setId(accountId);
            request.setBalance(amount);

            UserDepositMoneyResponseModel userDepositMoneyResponse = UserSteps.depositMoney(request, user);
            TransactionResponseModel transactionFromDepositMoneyResponse = userDepositMoneyResponse.getTransactions().getLast();

            softly.assertThat(userDepositMoneyResponse)
                    .usingRecursiveComparison()
                    .ignoringFields("accountNumber", "transactions")
                    .isEqualTo(request);

            softly.assertThat(transactionFromDepositMoneyResponse.getAmount())
                    .isEqualTo(amount);


            TransactionResponseModel transactionFromGetTransactionRequest = Arrays.stream(UserSteps.getTransactions(user, accountId)).toList().getLast();
            softly.assertThat(transactionFromGetTransactionRequest)
                    .usingRecursiveComparison()
                    .isEqualTo(transactionFromDepositMoneyResponse);

        } finally {
            AdminSteps.deleteUser(userId);
        }

    }

    @ParameterizedTest
    @ValueSource(doubles = {0.00, -0.01})
    public void userCanNotDepositLessThanMinAmount(double amount) {
        CreateUserRequestModel user = RandomModelGenerator.generate(CreateUserRequestModel.class);
        long userId = AdminSteps.createUser(user).getId();
        long accountId = UserSteps.createAccount(user).getId();
        int transactionsCountBefore = UserSteps.getTransactions(user, accountId).length;

        try {
            UserDepositMoneyRequestModel request = RandomModelGenerator.generate(UserDepositMoneyRequestModel.class);
            request.setId(accountId);
            request.setBalance(amount);

            new CrudRequester(
                    RequestSpecs.authAsUser(user.getUsername(), user.getPassword()),
                    Endpoint.DEPOSIT,
                    ResponseSpecs.requestReturnsBadRequestBecauseOfIncorrectBalance(InvalidAmountType.LESS_THEN_MIN)
            ).post(request);

            int transactionsCountAfter = UserSteps.getTransactions(user, accountId).length;
            softly.assertThat(transactionsCountAfter)
                    .isEqualTo(transactionsCountBefore);
        } finally {
            AdminSteps.deleteUser(userId);
        }
    }

    @ParameterizedTest
    @ValueSource(doubles = {5000.01})
    public void userCanNotDepositMoreThanMaxAmount(double amount) {
        CreateUserRequestModel user = RandomModelGenerator.generate(CreateUserRequestModel.class);
        long userId = AdminSteps.createUser(user).getId();
        long accountId = UserSteps.createAccount(user).getId();
        int transactionsCountBefore = Arrays.stream(UserSteps.getTransactions(user, accountId)).toList().size();

        try {
            UserDepositMoneyRequestModel request = RandomModelGenerator.generate(UserDepositMoneyRequestModel.class);
            request.setId(accountId);
            request.setBalance(amount);

            new CrudRequester(
                    RequestSpecs.authAsUser(user.getUsername(), user.getPassword()),
                    Endpoint.DEPOSIT,
                    ResponseSpecs.requestReturnsBadRequestBecauseOfIncorrectBalance(InvalidAmountType.MORE_THEN_MAX)
            ).post(request);

            int transactionsCountAfter = Arrays.stream(UserSteps.getTransactions(user, accountId)).toList().size();
            softly.assertThat(transactionsCountAfter)
                    .isEqualTo(transactionsCountBefore);

        } finally {
            AdminSteps.deleteUser(userId);
        }
    }

    @Test
    public void userCanNotDepositMoneyIntoOtherAccount() {
        CreateUserRequestModel user = RandomModelGenerator.generate(CreateUserRequestModel.class);
        long userId = AdminSteps.createUser(user).getId();
        long accountId = UserSteps.createAccount(user).getId();

        try {
            UserDepositMoneyRequestModel request = RandomModelGenerator.generate(UserDepositMoneyRequestModel.class);
            request.setId(RandomData.getRandomIdWithException(accountId));

            new CrudRequester(
                    RequestSpecs.authAsUser(user.getUsername(), user.getPassword()),
                    Endpoint.DEPOSIT,
                    ResponseSpecs.forbidden()
            ).post(request);

        } finally {
            AdminSteps.deleteUser(userId);
        }

    }
}
