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
            int userPosition = annotation.user();
            int accountPosition = annotation.accountPosition();
            UserDepositMoneyRequestModel depositRequest = RandomModelGenerator.generate(UserDepositMoneyRequestModel.class);
            depositRequest.setAmount(5000);
            depositRequest.setAccountId(SessionStorage.getAccountsByUserNumber(userPosition).get(accountPosition - 1).getId());

            for (int i = 0; i < depositCount; i++) {
                SessionStorage.getSteps().depositMoney(depositRequest);
            }
        }
    }
}
