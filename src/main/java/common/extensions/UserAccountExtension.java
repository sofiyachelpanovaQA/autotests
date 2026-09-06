package common.extensions;

import api.models.request_models.CreateUserRequestModel;
import api.models.response_models.UserCreateAccountResponseModel;
import api.steps.UserSteps;
import common.annotations.UserAccount;
import common.storage.SessionStorage;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.util.LinkedList;
import java.util.List;

public class UserAccountExtension implements BeforeEachCallback {
    @Override
    public void beforeEach(ExtensionContext extensionContext) throws Exception {
        UserAccount annotation = extensionContext.getRequiredTestMethod().getAnnotation(UserAccount.class);
        if (annotation != null) {
            int accountCount = annotation.value();
            CreateUserRequestModel user = SessionStorage.getUser();
            UserSteps userSteps = SessionStorage.getSteps(user);
            List<UserCreateAccountResponseModel> accounts = new LinkedList<>();

            for (int i = 0; i < accountCount; i++) {
                UserCreateAccountResponseModel account = userSteps.createAccount();
                accounts.add(account);
            }

            SessionStorage.setAccounts(user, accounts);
        }
    }
}
