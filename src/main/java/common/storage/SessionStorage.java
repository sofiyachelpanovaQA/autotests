package common.storage;

import api.models.request_models.CreateUserRequestModel;
import api.models.response_models.AccountsResponseModel;
import api.models.response_models.UserCreateAccountResponseModel;
import api.steps.UserSteps;

import java.util.*;

public class SessionStorage {
    private static final SessionStorage INSTANCE = new SessionStorage();
    private final LinkedHashMap<CreateUserRequestModel, UserSteps> userStepsMap = new LinkedHashMap<>();
    private final LinkedHashMap<CreateUserRequestModel, List<UserCreateAccountResponseModel>> accounts = new LinkedHashMap<>();
    private final List<Long> ids = new LinkedList<>();
    private SessionStorage() {}

    public static void addUsers(List<CreateUserRequestModel> users) {
        for (CreateUserRequestModel user: users) {
            INSTANCE.userStepsMap.put(user, new UserSteps(user));
        }
    }

    public static void addIds(List<Long> ids) {
        INSTANCE.ids.addAll(ids);
    }

    public static List<Long> getIds() {
        return INSTANCE.ids;
    }

    public static CreateUserRequestModel getUser(int number) {
        return new ArrayList<>(INSTANCE.userStepsMap.keySet()).get(number-1);
    }
    public static CreateUserRequestModel getUser() {
        return getUser(1);
    }

    public static UserSteps getSteps(int number) {
        return new ArrayList<>(INSTANCE.userStepsMap.values()).get(number-1);
    }

    public static UserSteps getSteps() {
        return getSteps(1);
    }

    public static UserSteps getSteps(CreateUserRequestModel user) {
        return INSTANCE.userStepsMap.get(user);
    }

    public static void setAccounts(CreateUserRequestModel user, List<UserCreateAccountResponseModel> accounts) {
        INSTANCE.accounts.put(user, accounts);
    }

    public static List<UserCreateAccountResponseModel> getAccountsByUserNumber(int number) {
        return INSTANCE.accounts.get(getUser(number));
    }

    public static List<UserCreateAccountResponseModel> getAccounts() {
        return getAccountsByUserNumber(1);
    }

    public static UserCreateAccountResponseModel getAccount(int number) {
        return getAccounts().get(number-1);
    }

    public static UserCreateAccountResponseModel getAccount() {
        return getAccount(1);
    }

    public static List<AccountsResponseModel> getActualAccounts() {
        return Arrays.stream(SessionStorage.getSteps().getAccounts())
                .sorted(Comparator.comparing(AccountsResponseModel::getId))
                .toList();
    }

    public static void clear() {
        INSTANCE.userStepsMap.clear();
        INSTANCE.ids.clear();
    }

}
