package steps;

import models.request_models.CreateUserRequestModel;
import models.response_models.CreateUserResponseModel;
import models.response_models.UsersResponseModel;
import requests.skelethon.Endpoint;
import requests.skelethon.requesters.CrudRequester;
import requests.skelethon.requesters.ValidatedCrudRequester;
import specs.RequestSpecs;
import specs.ResponseSpecs;

public class AdminSteps {

    public static void deleteUser(long id) {
        new CrudRequester(
                RequestSpecs.adminSpec(),
                Endpoint.ADMIN_DELETE_USER,
                ResponseSpecs.requestReturnsOK())
                .delete(id);
    }

    public static CreateUserResponseModel createUser(CreateUserRequestModel user) {
        return new ValidatedCrudRequester<CreateUserResponseModel>(
                RequestSpecs.adminSpec(),
                Endpoint.ADMIN_CREATE_USER,
                ResponseSpecs.entityWasCreated())
                .post(user);
    }

    public static UsersResponseModel[] getUsers() {
        return new ValidatedCrudRequester<UsersResponseModel[]>
                (RequestSpecs.adminSpec(),
                        Endpoint.ADMIN_GET_USERS,
                        ResponseSpecs.requestReturnsOK())
                .get();
    }

}
