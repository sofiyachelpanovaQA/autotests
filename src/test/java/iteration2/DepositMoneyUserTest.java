package iteration2;

import io.restassured.RestAssured;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import org.apache.http.HttpStatus;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.restassured.RestAssured.given;

public class DepositMoneyUserTest {
    @BeforeAll
    public static void setupRestAssured() {
        RestAssured.filters(
                List.of(new RequestLoggingFilter(),
                        new ResponseLoggingFilter())
        );
    }

    @Test
    public void userCanDepositMoneyIntoHisAccount() {
        given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .header("authorization", "Basic U29ueWEwMDE6UGFzc3dvcmQhMTE=")
                .body("""
                        {
                          "id": 1,
                          "balance": 5000
                        }
                        """)
                .post("http://localhost:4111/api/v1/accounts/deposit")
                .then()
                .statusCode(HttpStatus.SC_OK)
                .body("balance", Matchers.greaterThan(0.01f))
                .body("transactions.find { it.id == 1 }.type", Matchers.equalTo("DEPOSIT"))
                .body("transactions.max { it.id }.amount", Matchers.equalTo(5000.0f))
                .body("transactions.find { it.id == 1 }.relatedAccountId", Matchers.equalTo(1));
    }
}
