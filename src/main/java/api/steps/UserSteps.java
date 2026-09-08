package api.steps;

import api.models.request_models.CreateUserRequestModel;
import api.models.request_models.UpdateProfileRequestModel;
import api.models.request_models.UserDepositMoneyRequestModel;
import api.models.request_models.UserTransferMoneyRequest;
import api.models.response_models.*;
import api.models.response_models.*;
import api.skelethon.Endpoint;
import api.skelethon.requesters.ValidatedCrudRequester;
import api.specs.RequestSpecs;
import api.specs.ResponseSpecs;

import java.util.concurrent.TimeUnit;

import static org.awaitility.Awaitility.await;

public class UserSteps {
    private CreateUserRequestModel user;

    public UserSteps(CreateUserRequestModel user) {
        this.user = user;
    }

    public UserCreateAccountResponseModel createAccount() {
        return new ValidatedCrudRequester<UserCreateAccountResponseModel>(
                RequestSpecs.authAsUser(user),
                Endpoint.CREATE_ACCOUNT,
                ResponseSpecs.entityWasCreated())
                .post(null);
    }

    public UserDepositMoneyResponseModel depositMoney(UserDepositMoneyRequestModel request) {
        return new ValidatedCrudRequester<UserDepositMoneyResponseModel>(
                RequestSpecs.authAsUser(user),
                    Endpoint.DEPOSIT,
                    ResponseSpecs.requestReturnsOK())
                .post(request);
    }

    public TransactionResponseModel[] getTransactions(long accountId) {
        return new ValidatedCrudRequester<TransactionResponseModel[]>(
                RequestSpecs.authAsUser(user),
                Endpoint.GET_TRANSACTIONS,
                ResponseSpecs.requestReturnsOK())
                .get(accountId, "accountId");
    }

    public static UserTransferMoneyResponse transfer(CreateUserRequestModel user, UserTransferMoneyRequest request) {
        return new ValidatedCrudRequester<UserTransferMoneyResponse>(
                RequestSpecs.authAsUser(user),
                Endpoint.TRANSFER,
                ResponseSpecs.requestReturnsOK())
                .post(request);
    }

    public AccountsResponseModel[] getAccounts() {
        return await()
                .atMost(10, TimeUnit.SECONDS)
                .pollInterval(500, TimeUnit.MILLISECONDS)
                .until(
                        () -> new ValidatedCrudRequester<AccountsResponseModel[]>(
                                RequestSpecs.authAsUser(user),
                                Endpoint.GET_ACCOUNTS,
                                ResponseSpecs.requestReturnsOK())
                                .get(),
                        accounts -> accounts != null && accounts.length > 0);
    }

    public UpdateProfileResponseModel updateProfile(UpdateProfileRequestModel request) {
        return new ValidatedCrudRequester<UpdateProfileResponseModel>(
                RequestSpecs.authAsUser(user),
                Endpoint.UPDATE_PROFILE,
                ResponseSpecs.requestReturnsOK())
                .put(request);
    }

    public UsersResponseModel getProfile() {
        return new ValidatedCrudRequester<UsersResponseModel>(
                RequestSpecs.authAsUser(user),
                Endpoint.GET_PROFILE,
                ResponseSpecs.requestReturnsOK())
                .get();
    }

    public UserTransferMoneyResponse transferWithFraudCheck(Long senderAccountId, Long receiverAccountId, double amount) {
        UserTransferMoneyRequest transferRequest = UserTransferMoneyRequest.builder()
                    .senderAccountId(senderAccountId)
                    .receiverAccountId(receiverAccountId)
                    .amount(amount)
                    .description("Test transfer with fraud check")
                    .build();

            return new ValidatedCrudRequester<UserTransferMoneyResponse>(
                    RequestSpecs.authAsUser(user),
                    Endpoint.TRANSFER_WITH_FRAUD_CHECK,
                    ResponseSpecs.requestReturnsOK()).post(transferRequest);
    }
}
