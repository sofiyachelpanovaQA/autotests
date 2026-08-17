package iteration2.api;

import api.generators.InvalidAmountType;
import api.generators.RandomModelGenerator;
import api.generators.Repeat;
import iteration1.api.BaseTest;
import api.models.request_models.CreateUserRequestModel;
import api.models.request_models.UserDepositMoneyRequestModel;
import api.models.request_models.UserTransferMoneyRequest;
import api.models.response_models.AccountsResponseModel;
import api.models.response_models.UserTransferMoneyResponse;
import org.apache.commons.lang3.RandomUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import api.skelethon.Endpoint;
import api.skelethon.requesters.CrudRequester;
import api.specs.RequestSpecs;
import api.specs.ResponseSpecs;
import api.steps.AdminSteps;
import api.steps.UserSteps;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class TransferMoneyUserTest extends BaseTest {

    @Test
    public void userCanTransferMoneyBetweenHisAccounts() {
        CreateUserRequestModel user = RandomModelGenerator.generate(CreateUserRequestModel.class);
        long userId = AdminSteps.createUser(user).getId();
        long firstAccountId = (new UserSteps(user).createAccount()).getId();
        long secondAccountId = (new UserSteps(user).createAccount()).getId();

        try {
            UserDepositMoneyRequestModel depositRequest = RandomModelGenerator.generate(UserDepositMoneyRequestModel.class);
            depositRequest.setId(firstAccountId);
            depositRequest.setBalance(5000);
            Repeat.repeat(3, () -> new UserSteps(user).depositMoney(depositRequest));

            UserTransferMoneyRequest request = RandomModelGenerator.generate(UserTransferMoneyRequest.class);
            request.setSenderAccountId(firstAccountId);
            request.setReceiverAccountId(secondAccountId);

            UserTransferMoneyResponse userTransferMoneyResponse = UserSteps.transfer(user, request);

            softly.assertThat(userTransferMoneyResponse)
                    .usingRecursiveComparison()
                    .ignoringFields("message")
                    .isEqualTo(request);

            List<AccountsResponseModel> userAccounts = Arrays.stream(new UserSteps(user).getAccounts())
                    .sorted(Comparator.comparing(AccountsResponseModel::getId))
                    .toList();

            softly.assertThat(userAccounts.getFirst().getBalance())
                    .isEqualTo(15000 - request.getAmount());

            softly.assertThat(userAccounts.getLast().getBalance())
                    .isEqualTo(request.getAmount());
        } finally {
            AdminSteps.deleteUser(userId);
        }

    }

    @Test
    public void userCanTransferMoneyToAnotherUserAccount() {
        CreateUserRequestModel userSender = RandomModelGenerator.generate(CreateUserRequestModel.class);
        CreateUserRequestModel userReceiver = RandomModelGenerator.generate(CreateUserRequestModel.class);
        System.out.println(userSender == userReceiver);
        long userSenderId = AdminSteps.createUser(userSender).getId();
        long userReceiverId = AdminSteps.createUser(userReceiver).getId();
        long userSenderAccountId = (new UserSteps(userSender).createAccount()).getId();
        long userReceiverAccountId = (new UserSteps(userReceiver).createAccount()).getId();

        try {
            UserDepositMoneyRequestModel depositRequest = RandomModelGenerator.generate(UserDepositMoneyRequestModel.class);
            depositRequest.setId(userSenderAccountId);
            depositRequest.setBalance(5000);
            Repeat.repeat(3, () -> new UserSteps(userSender).depositMoney(depositRequest));

            UserTransferMoneyRequest request = RandomModelGenerator.generate(UserTransferMoneyRequest.class);
            request.setSenderAccountId(userSenderAccountId);
            request.setReceiverAccountId(userReceiverAccountId);

            UserTransferMoneyResponse userTransferMoneyResponse = UserSteps.transfer(userSender, request);

            softly.assertThat(userTransferMoneyResponse)
                    .usingRecursiveComparison()
                    .ignoringFields("message")
                    .isEqualTo(request);

            List<AccountsResponseModel> usersAccounts = Arrays.stream(AdminSteps.getUsers())
                    .filter(u -> u.getId().equals(userSenderId) || u.getId().equals(userReceiverId))
                    .flatMap(user -> user.getAccounts().stream())
                    .sorted(Comparator.comparing(AccountsResponseModel::getId))
                    .toList();

            softly.assertThat(usersAccounts.getFirst().getBalance())
                    .isEqualTo(15000 - request.getAmount());

            softly.assertThat(usersAccounts.getLast().getBalance())
                    .isEqualTo(request.getAmount());
        } finally {
            AdminSteps.deleteUser(userSenderId);
            AdminSteps.deleteUser(userReceiverId);
        }

    }

    @ParameterizedTest
    @ValueSource(doubles = {10000.00, 0.01})
    public void userCanTransferMoneyBetweenHisAccountsWithCornerAmounts(double amount) {
        CreateUserRequestModel user = RandomModelGenerator.generate(CreateUserRequestModel.class);
        long userId = AdminSteps.createUser(user).getId();
        long firstAccountId = (new UserSteps(user).createAccount()).getId();
        long secondAccountId = (new UserSteps(user).createAccount()).getId();

        try {
            UserDepositMoneyRequestModel depositRequest = RandomModelGenerator.generate(UserDepositMoneyRequestModel.class);
            depositRequest.setId(firstAccountId);
            depositRequest.setBalance(5000);
            Repeat.repeat(3, () -> new UserSteps(user).depositMoney(depositRequest));

            UserTransferMoneyRequest request = RandomModelGenerator.generate(UserTransferMoneyRequest.class);
            request.setSenderAccountId(firstAccountId);
            request.setReceiverAccountId(secondAccountId);
            request.setAmount(amount);

            UserTransferMoneyResponse userTransferMoneyResponse = UserSteps.transfer(user, request);

            softly.assertThat(userTransferMoneyResponse)
                    .usingRecursiveComparison()
                    .ignoringFields("message")
                    .isEqualTo(request);

            List<AccountsResponseModel> userAccounts = Arrays.stream(new UserSteps(user).getAccounts())
                    .sorted(Comparator.comparing(AccountsResponseModel::getId))
                    .toList();

            softly.assertThat(userAccounts.getFirst().getBalance())
                    .isEqualTo(15000 - request.getAmount());

            softly.assertThat(userAccounts.getLast().getBalance())
                    .isEqualTo(request.getAmount());
        } finally {
            AdminSteps.deleteUser(userId);
        }

    }

    @Test
    public void userCanTransferAllBalance() {
        CreateUserRequestModel user = RandomModelGenerator.generate(CreateUserRequestModel.class);
        long userId = AdminSteps.createUser(user).getId();
        long firstAccountId = (new UserSteps(user).createAccount()).getId();
        long secondAccountId = (new UserSteps(user).createAccount()).getId();

        try {
            UserDepositMoneyRequestModel depositRequest = RandomModelGenerator.generate(UserDepositMoneyRequestModel.class);
            depositRequest.setId(firstAccountId);
            new UserSteps(user).depositMoney(depositRequest);

            UserTransferMoneyRequest request = RandomModelGenerator.generate(UserTransferMoneyRequest.class);
            request.setSenderAccountId(firstAccountId);
            request.setReceiverAccountId(secondAccountId);
            request.setAmount(depositRequest.getBalance());

            UserTransferMoneyResponse userTransferMoneyResponse = UserSteps.transfer(user, request);

            softly.assertThat(userTransferMoneyResponse)
                    .usingRecursiveComparison()
                    .ignoringFields("message")
                    .isEqualTo(request);

            List<AccountsResponseModel> userAccounts = Arrays.stream(new UserSteps(user).getAccounts())
                    .sorted(Comparator.comparing(AccountsResponseModel::getId))
                    .toList();

            softly.assertThat(userAccounts.getFirst().getBalance())
                    .isEqualTo(0);

            softly.assertThat(userAccounts.getLast().getBalance())
                    .isEqualTo(request.getAmount());
        } finally {
            AdminSteps.deleteUser(userId);
        }

    }


    @Test
    public void userCanTransferMoneyBetweenHisAccountsMultiplyTimes() {
        CreateUserRequestModel user = RandomModelGenerator.generate(CreateUserRequestModel.class);
        long userId = AdminSteps.createUser(user).getId();
        long firstAccountId = (new UserSteps(user).createAccount()).getId();
        long secondAccountId = (new UserSteps(user).createAccount()).getId();

        try {
            UserDepositMoneyRequestModel depositRequest = RandomModelGenerator.generate(UserDepositMoneyRequestModel.class);
            depositRequest.setId(firstAccountId);
            depositRequest.setBalance(5000);
            Repeat.repeat(10, () -> new UserSteps(user).depositMoney(depositRequest));
            int repeatCount = RandomUtils.nextInt(0, 6);

            UserTransferMoneyRequest request = RandomModelGenerator.generate(UserTransferMoneyRequest.class);
            request.setSenderAccountId(firstAccountId);
            request.setReceiverAccountId(secondAccountId);

            Repeat.repeat(repeatCount, () -> UserSteps.transfer(user, request));

            List<AccountsResponseModel> userAccounts = Arrays.stream(new UserSteps(user).getAccounts())
                    .sorted(Comparator.comparing(AccountsResponseModel::getId))
                    .toList();

            softly.assertThat(userAccounts.getLast().getBalance())
                    .isEqualTo(request.getAmount() * repeatCount);
        } finally {
            AdminSteps.deleteUser(userId);
        }

    }

    public static Stream<Arguments> amountsInvalidData() {
        return Stream.of(
                Arguments.of(10000.01, InvalidAmountType.MORE_THEN_MAX),
                Arguments.of(-0.01, InvalidAmountType.LESS_THEN_MIN),
                Arguments.of(0.00, InvalidAmountType.LESS_THEN_MIN)
        );
    }

    @ParameterizedTest
    @MethodSource("amountsInvalidData")
    public void userCanNotTransferMoneyBetweenHisAccountsWithCornerAmounts(double amount, InvalidAmountType type) {
        CreateUserRequestModel user = RandomModelGenerator.generate(CreateUserRequestModel.class);
        long userId = AdminSteps.createUser(user).getId();
        long firstAccountId = (new UserSteps(user).createAccount()).getId();
        long secondAccountId = (new UserSteps(user).createAccount()).getId();

        try {
            UserDepositMoneyRequestModel depositRequest = RandomModelGenerator.generate(UserDepositMoneyRequestModel.class);
            depositRequest.setId(firstAccountId);
            new UserSteps(user).depositMoney(depositRequest);

            UserTransferMoneyRequest request = RandomModelGenerator.generate(UserTransferMoneyRequest.class);
            request.setSenderAccountId(firstAccountId);
            request.setReceiverAccountId(secondAccountId);
            request.setAmount(amount);

            new CrudRequester(
                    RequestSpecs.authAsUser(user),
                    Endpoint.TRANSFER,
                    ResponseSpecs.requestReturnsBadRequestBecauseOfIncorrectAmount(type)
            ).post(request);

            List<AccountsResponseModel> userAccounts = Arrays.stream(new UserSteps(user).getAccounts())
                    .sorted(Comparator.comparing(AccountsResponseModel::getId))
                    .toList();

            softly.assertThat(userAccounts.getFirst().getBalance())
                    .isEqualTo(depositRequest.getBalance());

            softly.assertThat(userAccounts.getLast().getBalance())
                    .isEqualTo(0);
        } finally {
            AdminSteps.deleteUser(userId);
        }
    }

    @Test
    public void userCanNotTransferIfInsufficientFunds() {
        CreateUserRequestModel user = RandomModelGenerator.generate(CreateUserRequestModel.class);
        long userId = AdminSteps.createUser(user).getId();
        long firstAccountId = (new UserSteps(user).createAccount()).getId();
        long secondAccountId = (new UserSteps(user).createAccount()).getId();

        try {
            UserDepositMoneyRequestModel depositRequest = RandomModelGenerator.generate(UserDepositMoneyRequestModel.class);
            depositRequest.setId(firstAccountId);
            new UserSteps(user).depositMoney(depositRequest);

            UserTransferMoneyRequest request = RandomModelGenerator.generate(UserTransferMoneyRequest.class);
            request.setSenderAccountId(firstAccountId);
            request.setReceiverAccountId(secondAccountId);
            request.setAmount(depositRequest.getBalance() + 0.01);

            new CrudRequester(
                    RequestSpecs.authAsUser(user),
                    Endpoint.TRANSFER,
                    ResponseSpecs.requestReturnsBadRequestBecauseOfIncorrectAmount(InvalidAmountType.INSUFFICIENT_FUNDS)
            ).post(request);

            List<AccountsResponseModel> userAccounts = Arrays.stream(new UserSteps(user).getAccounts())
                    .sorted(Comparator.comparing(AccountsResponseModel::getId))
                    .toList();

            softly.assertThat(userAccounts.getFirst().getBalance())
                    .isEqualTo(depositRequest.getBalance());

            softly.assertThat(userAccounts.getLast().getBalance())
                    .isEqualTo(0);
        } finally {
            AdminSteps.deleteUser(userId);
        }
    }
}
