package api.skelethon;

import api.models.request_models.*;
import api.models.response_models.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import api.models.BaseModel;

@AllArgsConstructor
@Getter
public enum Endpoint {
    LOGIN(
            "/auth/login",
            LoginUserRequestModel.class,
            LoginUserResponseModel.class
    ),
    ADMIN_CREATE_USER(
            "/admin/users",
            CreateUserRequestModel.class,
            CreateUserResponseModel.class
    ),
    ADMIN_DELETE_USER(
            "/admin/users/",
            BaseModel.class,
            DeleteUserResponseModel.class
    ),
    ADMIN_GET_USERS(
            "/admin/users",
            BaseModel.class,
            UsersResponseModel[].class
    ),
    CREATE_ACCOUNT(
            "/accounts",
            BaseModel.class,
            UserCreateAccountResponseModel.class
    ),
    DEPOSIT(
            "/accounts/deposit",
            UserDepositMoneyRequestModel.class,
            UserDepositMoneyResponseModel.class
    ),
    GET_TRANSACTIONS(
            "/accounts/{accountId}/transactions",
            BaseModel.class,
            TransactionResponseModel[].class
    ),
    TRANSFER(
            "/accounts/transfer",
            UserTransferMoneyRequest.class,
            UserTransferMoneyResponse.class
    ),
    GET_ACCOUNTS(
            "/customer/accounts",
            BaseModel.class,
            AccountsResponseModel[].class
    ),
    UPDATE_PROFILE(
            "/customer/profile",
            UpdateProfileRequestModel.class,
            UpdateProfileResponseModel.class
    ),
    GET_PROFILE(
            "/customer/profile",
            BaseModel.class,
            UsersResponseModel.class
    ),
    TRANSFER_WITH_FRAUD_CHECK(
            "/accounts/transfer-with-fraud-check",
            UserTransferMoneyRequest.class,
            UserTransferMoneyResponse.class
    );

    private final String url;
    private final Class<? extends BaseModel> requestModel;
    private final Class<?> responseModel;
}
