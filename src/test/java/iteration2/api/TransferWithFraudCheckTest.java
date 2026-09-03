package iteration2.api;

import api.generators.RandomData;
import api.models.*;
import api.models.response_models.UserTransferMoneyResponse;
import api.steps.UserSteps;
import common.annotations.UserAccount;
import common.annotations.UserDeposit;
import common.annotations.UserSession;
import common.extensions.FraudCheckWireMockExtension;
import common.extensions.TimingExtension;
import common.storage.SessionStorage;
import iteration1.api.BaseTest;
import common.annotations.FraudCheckMock;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.Arrays;

@ExtendWith({TimingExtension.class, FraudCheckWireMockExtension.class})
public class TransferWithFraudCheckTest extends BaseTest {

    @Test
    @FraudCheckMock(
        status = "SUCCESS",
        decision = "APPROVED"
    )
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
                "APPROVED",
                "Transfer approved and processed immediately",
                0.2,
                "Low risk transaction",
                false,
                false
        );

        assertBalancesChanged(context);
    }

    @Test
    @FraudCheckMock(
            status = "SUCCESS",
            decision = "BLOCKED"
    )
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
                "BLOCKED",
                "Transfer blocked due to fraud detection",
                0.2,
                "Low risk transaction",
                false,
                false
        );
        assertBalancesUnchanged(context);
    }

    @Test
    @FraudCheckMock(
            status = "SUCCESS",
            decision = "REVIEW_REQUIRED",
            requiresManualReview = true
    )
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
                "MANUAL_REVIEW_REQUIRED",
                "Transfer requires manual review",
                0.2,
                "Low risk transaction",
                true,
                false
        );
        assertBalancesUnchanged(context);
    }

    @Test
    @FraudCheckMock(
            status = "SUCCESS",
            decision = "VERIFICATION_REQUIRED",
            additionalVerificationRequired = true
    )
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
                "VERIFICATION_REQUIRED",
                "Additional verification required",
                0.2,
                "Low risk transaction",
                false,
                true
        );
        assertBalancesUnchanged(context);
    }

    @Test
    @FraudCheckMock(
            isConnectionError = true
    )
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
                "MANUAL_REVIEW_REQUIRED",
                "Transfer requires manual review",
                0.5,
                "Unexpected error during fraud check: 500 Server Error: \"Connection Error\"",
                true,
                false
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