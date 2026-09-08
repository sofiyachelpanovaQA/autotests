package iteration2.api;

import api.generators.RandomData;
import api.models.*;
import api.models.response_models.UserTransferMoneyResponse;
import api.steps.UserSteps;
import common.annotations.*;
import common.extensions.FraudCheckWireMockExtension;
import common.extensions.TimingExtension;
import common.storage.SessionStorage;
import iteration1.api.BaseTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.Arrays;

@ExtendWith({TimingExtension.class, FraudCheckWireMockExtension.class})
public class TransferWithFraudCheckTest extends BaseTest {

    @Test
    @FraudCheckMock(FraudScenario.APPROVED)
    @UserSession(value = 2, uiAuth = false)
    @UserAccount(user = 2)
    @UserDeposit(user = 1, value = 2)
    public void testTransferWithFraudCheckApprovedDecisionTest() {
        TransferContext context = prepareTransfer();

        UserTransferMoneyResponse response = context.sender
                .transferWithFraudCheck(
                        context.senderAccountId,
                        context.receiverAccountId,
                        context.amount);

        softly.assertThat(response).isNotNull();

        assertTransferResponse(
                response,
                context,
                FraudScenario.APPROVED.getDecision(),
                FraudScenario.APPROVED.getMessage(),
                FraudScenario.APPROVED.getFraudRiskScore(),
                FraudScenario.APPROVED.getFraudReason(),
                FraudScenario.APPROVED.isRequiresManualReview(),
                FraudScenario.APPROVED.isRequiresVerification()
        );

        assertBalancesChanged(context);
    }

    @Test
    @FraudCheckMock(FraudScenario.BLOCKED)
    @UserSession(value = 2, uiAuth = false)
    @UserAccount(user = 2)
    @UserDeposit(user = 1, value = 2)
    public void testTransferWithFraudCheckBlockedDecisionTest() {
        TransferContext context = prepareTransfer();

        UserTransferMoneyResponse response = context.sender
                .transferWithFraudCheck(
                        context.senderAccountId,
                        context.receiverAccountId,
                        context.amount);
        softly.assertThat(response).isNotNull();

        assertTransferResponse(
                response,
                context,
                FraudScenario.BLOCKED.getDecision(),
                FraudScenario.BLOCKED.getMessage(),
                FraudScenario.BLOCKED.getFraudRiskScore(),
                FraudScenario.BLOCKED.getFraudReason(),
                FraudScenario.BLOCKED.isRequiresManualReview(),
                FraudScenario.BLOCKED.isRequiresVerification()
        );
        assertBalancesUnchanged(context);
    }

    @Test
    @FraudCheckMock(FraudScenario.MANUAL_REVIEW_REQUIRED)
    @UserSession(value = 2, uiAuth = false)
    @UserAccount(user = 2)
    @UserDeposit(user = 1, value = 2)
    public void testTransferWithFraudCheckReviewRequiredDecisionTest() {
        TransferContext context = prepareTransfer();

        UserTransferMoneyResponse response = context.sender
                .transferWithFraudCheck(
                        context.senderAccountId,
                        context.receiverAccountId,
                        context.amount);
        softly.assertThat(response).isNotNull();

        assertTransferResponse(
                response,
                context,
                FraudScenario.MANUAL_REVIEW_REQUIRED.getStatus(),
                FraudScenario.MANUAL_REVIEW_REQUIRED.getMessage(),
                FraudScenario.MANUAL_REVIEW_REQUIRED.getFraudRiskScore(),
                FraudScenario.MANUAL_REVIEW_REQUIRED.getFraudReason(),
                FraudScenario.MANUAL_REVIEW_REQUIRED.isRequiresManualReview(),
                FraudScenario.MANUAL_REVIEW_REQUIRED.isRequiresVerification()
        );
        assertBalancesUnchanged(context);
    }

    @Test
    @FraudCheckMock(FraudScenario.VERIFICATION_REQUIRED)
    @UserSession(value = 2, uiAuth = false)
    @UserAccount(user = 2)
    @UserDeposit(user = 1, value = 2)
    public void testTransferWithFraudCheckVerificationRequiredDecisionTest() {
        TransferContext context = prepareTransfer();

        UserTransferMoneyResponse response = context.sender
                .transferWithFraudCheck(
                        context.senderAccountId,
                        context.receiverAccountId,
                        context.amount);
        softly.assertThat(response).isNotNull();

        assertTransferResponse(
                response,
                context,
                FraudScenario.VERIFICATION_REQUIRED.getStatus(),
                FraudScenario.VERIFICATION_REQUIRED.getMessage(),
                FraudScenario.VERIFICATION_REQUIRED.getFraudRiskScore(),
                FraudScenario.VERIFICATION_REQUIRED.getFraudReason(),
                FraudScenario.VERIFICATION_REQUIRED.isRequiresManualReview(),
                FraudScenario.VERIFICATION_REQUIRED.isRequiresVerification()
        );
        assertBalancesUnchanged(context);
    }

    @Test
    @FraudCheckMock(value = FraudScenario.SERVER_ERROR, isConnectionError = true)
    @UserSession(value = 2, uiAuth = false)
    @UserAccount(user = 2)
    @UserDeposit(user = 1, value = 2)
    public void testTransferWithFraudCheckServerErrorTest() {
        TransferContext context = prepareTransfer();

        UserTransferMoneyResponse response = context.sender
                .transferWithFraudCheck(
                        context.senderAccountId,
                        context.receiverAccountId,
                        context.amount);
        softly.assertThat(response).isNotNull();

        assertTransferResponse(
                response,
                context,
                FraudScenario.SERVER_ERROR.getStatus(),
                FraudScenario.SERVER_ERROR.getMessage(),
                FraudScenario.SERVER_ERROR.getFraudRiskScore(),
                FraudScenario.SERVER_ERROR.getFraudReason(),
                FraudScenario.SERVER_ERROR.isRequiresManualReview(),
                FraudScenario.SERVER_ERROR.isRequiresVerification()
        );
        assertBalancesUnchanged(context);
    }



    private record TransferContext(UserSteps sender,
                                   UserSteps receiver,
                                   long senderAccountId,
                                   long receiverAccountId,
                                   double senderBalanceBefore,
                                   double receiverBalanceBefore,
                                   double amount) {}

    private double getFirstAccountBalance(UserSteps userSteps) {
        return Arrays.stream(userSteps.getAccounts())
                .findFirst()
                .orElseThrow()
                .getBalance();
    }

    private TransferContext prepareTransfer() {
        long senderAccountId = SessionStorage.getAccountsByUserNumber(1).getFirst().getId();
        long receiverAccountId = SessionStorage.getAccountsByUserNumber(2).getFirst().getId();

        UserSteps sender = new UserSteps(SessionStorage.getUser(1));
        UserSteps receiver = new UserSteps(SessionStorage.getUser(2));

        double senderBalanceBefore = getFirstAccountBalance(sender);
        double receiverBalanceBefore = getFirstAccountBalance(receiver);
        double amount = RandomData.getAmount();

        return new TransferContext(
                sender,
                receiver,
                senderAccountId,
                receiverAccountId,
                senderBalanceBefore,
                receiverBalanceBefore,
                amount
        );
    }

    private void assertTransferResponse(
            UserTransferMoneyResponse actual,
            TransferContext context,
            String status,
            String message,
            double fraudRiskScore,
            String fraudReason,
            boolean requiresManualReview,
            boolean requiresVerification
    ) {
        UserTransferMoneyResponse expected = UserTransferMoneyResponse.builder()
                .status(status)
                .message(message)
                .amount(context.amount())
                .senderAccountId(context.senderAccountId())
                .receiverAccountId(context.receiverAccountId())
                .fraudRiskScore(fraudRiskScore)
                .fraudReason(fraudReason)
                .requiresManualReview(requiresManualReview)
                .requiresVerification(requiresVerification)
                .transactionId(actual.getTransactionId())
                .build();

        softly.assertThat(actual)
                .usingRecursiveComparison()
                .isEqualTo(expected);
    }

    private void assertBalancesChanged(TransferContext context) {
        double senderBalanceAfter = getFirstAccountBalance(context.sender());
        double receiverBalanceAfter = getFirstAccountBalance(context.receiver());

        softly.assertThat(senderBalanceAfter)
                .isEqualTo(context.senderBalanceBefore() - context.amount());

        softly.assertThat(receiverBalanceAfter)
                .isEqualTo(context.receiverBalanceBefore() + context.amount());
    }

    private void assertBalancesUnchanged(TransferContext context) {
        double senderBalanceAfter = getFirstAccountBalance(context.sender());
        double receiverBalanceAfter = getFirstAccountBalance(context.receiver());

        softly.assertThat(senderBalanceAfter)
                .isEqualTo(context.senderBalanceBefore());

        softly.assertThat(receiverBalanceAfter)
                .isEqualTo(context.receiverBalanceBefore());
    }
}