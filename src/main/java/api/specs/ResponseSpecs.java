package api.specs;

import api.generators.InvalidAmountType;
import api.generators.InvalidUsernameType;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.specification.ResponseSpecification;
import org.apache.http.HttpStatus;
import org.hamcrest.Matchers;

public class ResponseSpecs {
    private ResponseSpecs() {}

    private static ResponseSpecBuilder defaultResponseBuilder() {
        return new ResponseSpecBuilder();
    }

    public static ResponseSpecification entityWasCreated() {
        return defaultResponseBuilder()
                .expectStatusCode(HttpStatus.SC_CREATED)
                .build();
    }

    public static ResponseSpecification requestReturnsOK() {
        return defaultResponseBuilder()
                .expectStatusCode(HttpStatus.SC_OK)
                .build();
    }

    public static ResponseSpecification forbidden() {
        return defaultResponseBuilder()
                .expectStatusCode(HttpStatus.SC_FORBIDDEN)
                .expectBody(Matchers.equalTo("Unauthorized access to account"))
                .build();
    }

    public static ResponseSpecification requestReturnsBadRequestBecauseOfIncorrectPassword() {
        return defaultResponseBuilder()
                .expectStatusCode(HttpStatus.SC_BAD_REQUEST)
                .expectBody("password", Matchers.hasItem("Password must contain at least one digit, one lower case, one upper case, one special character, no spaces, and be at least 8 characters long"))
                .build();
    }

    public static ResponseSpecification requestReturnsBadRequestBecauseOfIncorrectUsername(InvalidUsernameType type) {
        switch (type) {
            case BLANK:
                return defaultResponseBuilder()
                        .expectStatusCode(HttpStatus.SC_BAD_REQUEST)
                        .expectBody("username", Matchers.hasItem("Username cannot be blank"))
                        .build();

            case TOO_SHORT, TOO_LONG:
                return defaultResponseBuilder()
                        .expectStatusCode(HttpStatus.SC_BAD_REQUEST)
                        .expectBody("username", Matchers.hasItem("Username must be between 3 and 15 characters"))
                        .build();


            case INVALID_SYMBOL, WITH_SPACES:
                return defaultResponseBuilder()
                        .expectStatusCode(HttpStatus.SC_BAD_REQUEST)
                        .expectBody("username", Matchers.hasItem("Username must contain only letters, digits, dashes, underscores, and dots"))
                        .build();

            default:
                throw new IllegalArgumentException();
        }
    }

    public static ResponseSpecification requestReturnsBadRequestBecauseOfIncorrectBalance(InvalidAmountType type) {
        switch (type) {
            case LESS_THEN_MIN:
                return defaultResponseBuilder()
                        .expectStatusCode(HttpStatus.SC_BAD_REQUEST)
                        .expectBody(Matchers.equalTo("Invalid account or amount"))
                        .build();

            case MORE_THEN_MAX:
                return defaultResponseBuilder()
                        .expectStatusCode(HttpStatus.SC_BAD_REQUEST)
                        .expectBody(Matchers.equalTo("Deposit amount exceeds the 5000 limit"))
                        .build();
            default:
                throw new IllegalArgumentException();

        }
    }

    public static ResponseSpecification requestReturnsBadRequestBecauseOfIncorrectAmount(InvalidAmountType type) {
        switch (type) {
            case LESS_THEN_MIN:
                return defaultResponseBuilder()
                        .expectStatusCode(HttpStatus.SC_BAD_REQUEST)
                        .expectBody(Matchers.equalTo("Invalid transfer: insufficient funds or invalid accounts"))
                        .build();

            case MORE_THEN_MAX:
                return defaultResponseBuilder()
                        .expectStatusCode(HttpStatus.SC_BAD_REQUEST)
                        .expectBody(Matchers.equalTo("Transfer amount cannot exceed 10000"))
                        .build();
            case INSUFFICIENT_FUNDS:
                return defaultResponseBuilder()
                        .expectStatusCode(HttpStatus.SC_BAD_REQUEST)
                        .expectBody(Matchers.equalTo("Invalid transfer: insufficient funds or invalid accounts"))
                        .build();
            default:
                throw new IllegalArgumentException();

        }
    }

    public static ResponseSpecification requestReturnsBadRequestBecauseOfIncorrectName() {
        return defaultResponseBuilder()
                .expectStatusCode(HttpStatus.SC_BAD_REQUEST)
                .expectBody(Matchers.equalTo("Name must contain two words with letters only"))
                .build();
    }




}
