package steps;

import models.request_models.CreateUserRequestModel;
import models.request_models.UpdateProfileRequestModel;
import models.request_models.UserDepositMoneyRequestModel;
import models.request_models.UserTransferMoneyRequest;
import models.response_models.*;
import requests.skelethon.Endpoint;
import requests.skelethon.requesters.ValidatedCrudRequester;
import specs.RequestSpecs;
import specs.ResponseSpecs;

public class UserSteps {

    public static UserCreateAccountResponseModel createAccount(CreateUserRequestModel user) {
        return new ValidatedCrudRequester<UserCreateAccountResponseModel>(
                RequestSpecs.authAsUser(user.getUsername(), user.getPassword()),
                Endpoint.CREATE_ACCOUNT,
                ResponseSpecs.entityWasCreated())
                .post(null);
    }

    public static UserDepositMoneyResponseModel depositMoney(UserDepositMoneyRequestModel request, CreateUserRequestModel user) {
        return new ValidatedCrudRequester<UserDepositMoneyResponseModel>(
                RequestSpecs.authAsUser(user.getUsername(), user.getPassword()),
                    Endpoint.DEPOSIT,
                    ResponseSpecs.requestReturnsOK())
                .post(request);
    }

    public static TransactionResponseModel[] getTransactions(CreateUserRequestModel user, long id) {
        return new ValidatedCrudRequester<TransactionResponseModel[]>(
                RequestSpecs.authAsUser(user.getUsername(), user.getPassword()),
                Endpoint.GET_TRANSACTIONS,
                ResponseSpecs.requestReturnsOK())
                .get(id, "accountId");
    }

    public static UserTransferMoneyResponse transfer(CreateUserRequestModel user, UserTransferMoneyRequest request) {
        return new ValidatedCrudRequester<UserTransferMoneyResponse>(
                RequestSpecs.authAsUser(user.getUsername(), user.getPassword()),
                Endpoint.TRANSFER,
                ResponseSpecs.requestReturnsOK())
                .post(request);
    }

    public static AccountsResponseModel[] getAccounts(CreateUserRequestModel user) {
        return new ValidatedCrudRequester<AccountsResponseModel[]>(
                RequestSpecs.authAsUser(user.getUsername(), user.getPassword()),
                Endpoint.GET_ACCOUNTS,
                ResponseSpecs.requestReturnsOK())
                .get();
    }

    public static UpdateProfileResponseModel updateProfile(CreateUserRequestModel user, UpdateProfileRequestModel request) {
        return new ValidatedCrudRequester<UpdateProfileResponseModel>(
                RequestSpecs.authAsUser(user.getUsername(), user.getPassword()),
                Endpoint.UPDATE_PROFILE,
                ResponseSpecs.requestReturnsOK())
                .put(request);
    }

    public static UsersResponseModel getProfile(CreateUserRequestModel user) {
        return new ValidatedCrudRequester<UsersResponseModel>(
                RequestSpecs.authAsUser(user.getUsername(), user.getPassword()),
                Endpoint.GET_PROFILE,
                ResponseSpecs.requestReturnsOK())
                .get();
    }



}
