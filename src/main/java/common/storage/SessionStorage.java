package common.storage;

import api.models.request_models.CreateUserRequestModel;
import api.models.response_models.AccountsResponseModel;
import api.models.response_models.UserCreateAccountResponseModel;
import api.steps.UserSteps;

import java.util.*;

public class SessionStorage {
    /* Thread Local - способ сделать SessionStorage потокобезопасным

    Каждый поток обращаясь к INSTANCE.get() получают свою КОПИЮ

    Map<Thread, SessionStorage>

    Тест1 : создал юзеров, положил в SessionStorage (СВОЯ КОПИЯ1), работает с ними
    Тест2 : создал юзеров, положил в SessionStorage (СВОЯ КОПИЯ2), работает с ними
    Тест3 : создал юзеров, положил в SessionStorage (СВОЯ КОПИЯ3), работает с ними
     */

    private static final ThreadLocal<SessionStorage> INSTANCE = ThreadLocal.withInitial(SessionStorage::new);
    private final LinkedHashMap<CreateUserRequestModel, UserSteps> userStepsMap = new LinkedHashMap<>();
    private final LinkedHashMap<CreateUserRequestModel, List<UserCreateAccountResponseModel>> accounts = new LinkedHashMap<>();
    private final List<Long> ids = new LinkedList<>();
    private SessionStorage() {}

    public static void addUsers(List<CreateUserRequestModel> users) {
        for (CreateUserRequestModel user: users) {
            INSTANCE.get().userStepsMap.put(user, new UserSteps(user));
        }
    }

    public static void addId(Long id) {
        INSTANCE.get().ids.add(id);
    }

    public static List<Long> getIds() {
        return INSTANCE.get().ids;
    }

    public static CreateUserRequestModel getUser(int number) {
        return new ArrayList<>(INSTANCE.get().userStepsMap.keySet()).get(number-1);
    }
    public static CreateUserRequestModel getUser() {
        return getUser(1);
    }

    public static UserSteps getSteps(int number) {
        return new ArrayList<>(INSTANCE.get().userStepsMap.values()).get(number-1);
    }

    public static UserSteps getSteps() {
        return getSteps(1);
    }

    public static UserSteps getSteps(CreateUserRequestModel user) {
        return INSTANCE.get().userStepsMap.get(user);
    }

    public static void setAccounts(CreateUserRequestModel user, List<UserCreateAccountResponseModel> accounts) {
        INSTANCE.get().accounts.put(user, accounts);
    }

    public static List<UserCreateAccountResponseModel> getAccountsByUserNumber(int number) {
        return INSTANCE.get().accounts.get(getUser(number));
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
        INSTANCE.get().userStepsMap.clear();
        INSTANCE.get().accounts.clear();
        INSTANCE.get().ids.clear();
    }

    public static void remove() {
        INSTANCE.remove();
    }

}
