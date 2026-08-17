package common.extensions;

import api.generators.RandomModelGenerator;
import api.models.request_models.CreateUserRequestModel;
import api.steps.AdminSteps;
import common.annotations.UserSession;
import common.storage.SessionStorage;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import ui.pages.BasePage;

import java.util.LinkedList;
import java.util.List;

public class UserSessionExtension implements BeforeEachCallback {
    @Override
    public void beforeEach(ExtensionContext extensionContext) throws Exception {
        // ШАГ 1: проверка есть ли у теста аннотация UserSession
        UserSession annotation = extensionContext.getRequiredTestMethod().getAnnotation(UserSession.class);
        if (annotation != null) {
            int userCount = annotation.value();
            SessionStorage.clear();

            List<CreateUserRequestModel> users = new LinkedList<>();
            List<Long> ids = new LinkedList<>();

            for (int i = 0; i < userCount; i++) {
                CreateUserRequestModel user = RandomModelGenerator.generate(CreateUserRequestModel.class);
                long userId = AdminSteps.createUser(user).getId();
                users.add(user);
                ids.add(userId);
            }
            SessionStorage.addUsers(users);
            SessionStorage.addIds(ids);
            int authAsUser = annotation.auth();
            BasePage.authAsUser(SessionStorage.getUser(authAsUser));

            }
        }
}
