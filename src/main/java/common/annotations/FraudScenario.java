package common.annotations;

import lombok.Getter;

@Getter
public enum FraudScenario {
    APPROVED(
            Decision.APPROVED.toString(),
            Status.SUCCESS.toString(),
            Message.APPROVED.message,
            0.2,
            FraudReason.LOW_RISK.reason,
            false,
            false
    ),
    BLOCKED(
            Decision.BLOCKED.toString(),
            Status.SUCCESS.toString(),
            Message.BLOCKED.message,
            0.2,
            FraudReason.LOW_RISK.reason,
            false,
            false
    ),
    MANUAL_REVIEW_REQUIRED(
            Decision.REVIEW_REQUIRED.toString(),
            Status.MANUAL_REVIEW_REQUIRED.toString(),
            Message.REVIEW_REQUIRED.message,
            0.2,
            FraudReason.LOW_RISK.reason,
            true,
            false
    ),
    VERIFICATION_REQUIRED(
            Decision.VERIFICATION_REQUIRED.toString(),
            Status.VERIFICATION_REQUIRED.toString(),
            Message.VERIFICATION_REQUIRED.message,
            0.2,
            FraudReason.LOW_RISK.reason,
            false,
            true
    ),
    SERVER_ERROR(
            Decision.VERIFICATION_REQUIRED.toString(),
            Status.MANUAL_REVIEW_REQUIRED.toString(),
            Message.MANUAL_REQUIRED.message,
            0.5,
            FraudReason.ERROR.reason,
            true,
            false);

    private String decision;
    private String status;
    private String message;
    private double fraudRiskScore;
    private String fraudReason;
    private boolean requiresManualReview;
    private boolean requiresVerification;

    FraudScenario(String decision, String status, String message, double fraudRiskScore, String fraudReason, boolean requiresManualReview, boolean requiresVerification) {
        this.decision = decision;
        this.status = status;
        this.message = message;
        this.fraudRiskScore = fraudRiskScore;
        this.fraudReason = fraudReason;
        this.requiresManualReview = requiresManualReview;
        this.requiresVerification = requiresVerification;
    }

    public enum Status {
        SUCCESS,
        MANUAL_REVIEW_REQUIRED,
        VERIFICATION_REQUIRED
    }

    public enum Decision {
        APPROVED,
        BLOCKED,
        REVIEW_REQUIRED,
        VERIFICATION_REQUIRED
    }

    public enum Message {
        APPROVED("Transfer approved and processed immediately"),
        BLOCKED("Transfer blocked due to fraud detection"),
        REVIEW_REQUIRED("Transfer requires manual review"),
        VERIFICATION_REQUIRED("Additional verification required"),
        MANUAL_REQUIRED("Transfer requires manual review");

        private String message;

        Message(String message) {
            this.message = message;
        }
    }

    public enum FraudReason {
        LOW_RISK("Low risk transaction"),
        ERROR("Unexpected error during fraud check: 500 Server Error: \"Connection Error\"");

        private String reason;

        FraudReason(String reason) {
            this.reason = reason;
        }
    }

}