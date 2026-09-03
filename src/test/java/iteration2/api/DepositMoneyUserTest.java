package iteration2.api;

import api.dao.AccountDao;
import api.dao.TransactionDao;
import api.generators.InvalidAmountType;
import api.generators.RandomData;
import api.generators.RandomModelGenerator;
import api.steps.DataBaseSteps;
import iteration1.api.BaseTest;
import api.models.request_models.CreateUserRequestModel;
import api.models.request_models.UserDepositMoneyRequestModel;
import api.models.response_models.TransactionResponseModel;
import api.models.response_models.UserDepositMoneyResponseModel;
import org.apache.commons.lang3.RandomUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import api.skelethon.Endpoint;
import api.skelethon.requesters.CrudRequester;
import api.specs.RequestSpecs;
import api.specs.ResponseSpecs;
import api.steps.UserSteps;


import java.util.Arrays;

import static api.generators.Repeat.repeat;



public class DepositMoneyUserTest extends BaseTest {

    @Test
    public void userCanDepositMoneyIntoHisAccount() {
        CreateUserRequestModel user = RandomModelGenerator.generate(CreateUserRequestModel.class);
        createUser(user);
        long accountId = (new UserSteps(user).createAccount()).getId();

        UserDepositMoneyRequestModel request = RandomModelGenerator.generate(UserDepositMoneyRequestModel.class);
        request.setAccountId(accountId);
        double amount = request.getAmount();
        UserDepositMoneyResponseModel userDepositMoneyResponse = new UserSteps(user).depositMoney(request);

        TransactionResponseModel transactionFromDepositMoneyResponse = userDepositMoneyResponse.getTransactions().getLast();

        softly.assertThat(userDepositMoneyResponse)
                .usingRecursiveComparison()
                .ignoringFields("accountNumber", "transactions")
                .isEqualTo(request);

        softly.assertThat(transactionFromDepositMoneyResponse.getAmount())
                .isEqualTo(amount);

        TransactionResponseModel transactionFromGetTransactionRequest = Arrays.stream(new UserSteps(user).getTransactions(accountId)).toList().getLast();
        softly.assertThat(transactionFromGetTransactionRequest)
                .usingRecursiveComparison()
                .ignoringFields("timestamp", "timestampAsString")
                .isEqualTo(transactionFromDepositMoneyResponse);

        AccountDao accountDao = DataBaseSteps.getAccountById(accountId);
        softly.assertThat(accountDao.getBalance()).isEqualTo(amount);
    }

    @Test
    public void userCanDepositMoneyMultipleTimes() {
        CreateUserRequestModel user = RandomModelGenerator.generate(CreateUserRequestModel.class);
        createUser(user);
        long accountId = (new UserSteps(user).createAccount()).getId();
        int repeatCount = RandomUtils.nextInt(0, 10);


        UserDepositMoneyRequestModel request = RandomModelGenerator.generate(UserDepositMoneyRequestModel.class);
        request.setAccountId(accountId);
        double amount = request.getAmount();

        repeat(repeatCount, () -> new UserSteps(user).depositMoney(request));

        TransactionResponseModel[] transactions = new UserSteps(user).getTransactions(accountId);
        double actualSum = Arrays.stream(transactions)
                .mapToDouble(TransactionResponseModel::getAmount)
                .sum();

        softly.assertThat(actualSum)
                .isEqualTo(amount * repeatCount);

        AccountDao accountDao = DataBaseSteps.getAccountById(accountId);
        softly.assertThat(accountDao.getBalance()).isEqualTo(amount * repeatCount);
    }

    @ParameterizedTest
    @ValueSource(doubles = {5000.00, 0.01, 4999.99})
    public void userCanDepositMoneyWithCornerAmounts(double amount) {
        CreateUserRequestModel user = RandomModelGenerator.generate(CreateUserRequestModel.class);
        createUser(user);
        long accountId = (new UserSteps(user).createAccount()).getId();

        UserDepositMoneyRequestModel request = RandomModelGenerator.generate(UserDepositMoneyRequestModel.class);
        request.setAccountId(accountId);
        request.setAmount(amount);

        UserDepositMoneyResponseModel userDepositMoneyResponse = new UserSteps(user).depositMoney(request);
        TransactionResponseModel transactionFromDepositMoneyResponse = userDepositMoneyResponse.getTransactions().getLast();

        softly.assertThat(userDepositMoneyResponse)
                .usingRecursiveComparison()
                .ignoringFields("accountNumber", "transactions")
                .isEqualTo(request);

        softly.assertThat(transactionFromDepositMoneyResponse.getAmount())
                .isEqualTo(amount);

        TransactionResponseModel transactionFromGetTransactionRequest = Arrays.stream(new UserSteps(user).getTransactions(accountId)).toList().getLast();
        softly.assertThat(transactionFromGetTransactionRequest)
                .usingRecursiveComparison()
                .ignoringFields("timestamp", "timestampAsString")
                .isEqualTo(transactionFromDepositMoneyResponse);

        AccountDao accountDao = DataBaseSteps.getAccountById(accountId);
        softly.assertThat(accountDao.getBalance()).isEqualTo(amount);
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.00, -0.01})
    public void userCanNotDepositLessThanMinAmount(double amount) {
        CreateUserRequestModel user = RandomModelGenerator.generate(CreateUserRequestModel.class);
        createUser(user);
        long accountId = (new UserSteps(user).createAccount()).getId();
        int transactionsCountBefore = new UserSteps(user).getTransactions(accountId).length;

        UserDepositMoneyRequestModel request = RandomModelGenerator.generate(UserDepositMoneyRequestModel.class);
        request.setAccountId(accountId);
        request.setAmount(amount);

        new CrudRequester(
                RequestSpecs.authAsUser(user),
                Endpoint.DEPOSIT,
                ResponseSpecs.requestReturnsBadRequestBecauseOfIncorrectBalance(InvalidAmountType.LESS_THEN_MIN)
        ).post(request);

        int transactionsCountAfter = new UserSteps(user).getTransactions(accountId).length;
        softly.assertThat(transactionsCountAfter)
                .isEqualTo(transactionsCountBefore);

        AccountDao accountDao = DataBaseSteps.getAccountById(accountId);
        softly.assertThat(accountDao.getBalance()).isZero();
    }

    @ParameterizedTest
    @ValueSource(doubles = {5000.01})
    public void userCanNotDepositMoreThanMaxAmount(double amount) {
        CreateUserRequestModel user = RandomModelGenerator.generate(CreateUserRequestModel.class);
        createUser(user);
        long accountId = (new UserSteps(user).createAccount()).getId();
        int transactionsCountBefore = Arrays.stream(new UserSteps(user).getTransactions(accountId)).toList().size();

        UserDepositMoneyRequestModel request = RandomModelGenerator.generate(UserDepositMoneyRequestModel.class);
        request.setAccountId(accountId);
        request.setAmount(amount);

        new CrudRequester(
                RequestSpecs.authAsUser(user),
                Endpoint.DEPOSIT,
                ResponseSpecs.requestReturnsBadRequestBecauseOfIncorrectBalance(InvalidAmountType.MORE_THEN_MAX)
        ).post(request);

        int transactionsCountAfter = Arrays.stream(new UserSteps(user).getTransactions(accountId)).toList().size();
        softly.assertThat(transactionsCountAfter)
                .isEqualTo(transactionsCountBefore);

        AccountDao accountDao = DataBaseSteps.getAccountById(accountId);
        softly.assertThat(accountDao.getBalance()).isZero();
    }

    @Test
    public void userCanNotDepositMoneyIntoOtherAccount() {
        CreateUserRequestModel user = RandomModelGenerator.generate(CreateUserRequestModel.class);
        createUser(user);
        long accountId = (new UserSteps(user).createAccount()).getId();

        int transactionsCountBefore = Arrays.stream(new UserSteps(user).getTransactions(accountId)).toList().size();

        UserDepositMoneyRequestModel request = RandomModelGenerator.generate(UserDepositMoneyRequestModel.class);
        request.setAccountId(RandomData.getRandomIdWithException(accountId));

        new CrudRequester(
                RequestSpecs.authAsUser(user),
                Endpoint.DEPOSIT,
                ResponseSpecs.forbidden()
        ).post(request);

        int transactionsCountAfter = Arrays.stream(new UserSteps(user).getTransactions(accountId)).toList().size();
        softly.assertThat(transactionsCountAfter)
                .isEqualTo(transactionsCountBefore);

        TransactionDao[] transactionsFromDataBase = DataBaseSteps.getTransactions(accountId);
        softly.assertThat(transactionsFromDataBase).isEmpty();
    }
}
