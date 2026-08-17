package api.steps;

import api.models.request_models.CreateUserRequestModel;
import api.models.response_models.CreateUserResponseModel;
import api.models.response_models.UsersResponseModel;
import api.skelethon.Endpoint;
import api.skelethon.requesters.CrudRequester;
import api.skelethon.requesters.ValidatedCrudRequester;
import api.specs.RequestSpecs;
import api.specs.ResponseSpecs;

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
