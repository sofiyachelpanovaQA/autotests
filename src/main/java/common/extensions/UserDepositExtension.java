package common.extensions;

import api.generators.RandomModelGenerator;
import api.models.request_models.UserDepositMoneyRequestModel;
import common.annotations.UserDeposit;
import common.storage.SessionStorage;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

public class UserDepositExtension implements BeforeEachCallback {
    @Override
    public void beforeEach(ExtensionContext extensionContext) throws Exception {
        UserDeposit annotation = extensionContext.getRequiredTestMethod().getAnnotation(UserDeposit.class);
        if (annotation != null) {
            int depositCount = annotation.value();
            UserDepositMoneyRequestModel depositRequest = RandomModelGenerator.generate(UserDepositMoneyRequestModel.class);
            depositRequest.setBalance(5000);
            depositRequest.setId(SessionStorage.getAccount(annotation.accountPosition()).getId());

            for (int i = 0; i < depositCount; i++) {
                SessionStorage.getSteps().depositMoney(depositRequest);
            }
        }
    }
}
