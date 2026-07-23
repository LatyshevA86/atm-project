package ru.otus.atmservice.wiremock;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.stubbing.Scenario;
import lombok.experimental.UtilityClass;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import ru.otus.atmservice.constants.HttpHeaderConstants;

@UtilityClass
public class WireMockRoutingUtils {

    public static final String ACCOUNTS_ME_PATH = "/api/accounts/me";
    public static final String DEPOSIT_PATH = "/api/operations/deposit";

    private static final String ACCOUNT_OK_BODY =
            "{\"id\":10,\"userId\":1,\"balance\":50000,\"currency\":\"RUB\"}";
    private static final String DEPOSIT_OK_BODY =
            "{\"success\":true,\"balance\":51000,\"message\":\"Deposit successful\"}";
    private static final String RETRY_SCENARIO = "retry-get";
    private static final String RETRY_DEPOSIT_SCENARIO = "retry-deposit";

    public static void reset(WireMockServer server) {
        server.resetAll();
    }

    public static void stubAccountsMeStatus(WireMockServer server, int status) {
        server.stubFor(WireMock.get(urlEqualTo(ACCOUNTS_ME_PATH))
                .willReturn(aResponse().withStatus(status)));
    }

    public static void stubAccountsMeRetryThenOk(WireMockServer server) {
        server.stubFor(WireMock.get(urlEqualTo(ACCOUNTS_ME_PATH))
                .inScenario(RETRY_SCENARIO)
                .whenScenarioStateIs(Scenario.STARTED)
                .willReturn(aResponse().withStatus(HttpStatus.SERVICE_UNAVAILABLE.value()))
                .willSetStateTo("second"));
        server.stubFor(WireMock.get(urlEqualTo(ACCOUNTS_ME_PATH))
                .inScenario(RETRY_SCENARIO)
                .whenScenarioStateIs("second")
                .willReturn(aResponse().withStatus(HttpStatus.SERVICE_UNAVAILABLE.value()))
                .willSetStateTo("third"));
        server.stubFor(WireMock.get(urlEqualTo(ACCOUNTS_ME_PATH))
                .inScenario(RETRY_SCENARIO)
                .whenScenarioStateIs("third")
                .willReturn(aResponse()
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody(ACCOUNT_OK_BODY)));
    }

    public static void stubDepositStatus(WireMockServer server, int status) {
        server.stubFor(WireMock.post(urlEqualTo(DEPOSIT_PATH))
                .willReturn(aResponse().withStatus(status)));
    }

    public static void stubDepositRetryThenOk(WireMockServer server) {
        server.stubFor(WireMock.post(urlEqualTo(DEPOSIT_PATH))
                .inScenario(RETRY_DEPOSIT_SCENARIO)
                .whenScenarioStateIs(Scenario.STARTED)
                .willReturn(aResponse().withStatus(HttpStatus.SERVICE_UNAVAILABLE.value()))
                .willSetStateTo("second"));
        server.stubFor(WireMock.post(urlEqualTo(DEPOSIT_PATH))
                .inScenario(RETRY_DEPOSIT_SCENARIO)
                .whenScenarioStateIs("second")
                .willReturn(aResponse().withStatus(HttpStatus.SERVICE_UNAVAILABLE.value()))
                .willSetStateTo("third"));
        server.stubFor(WireMock.post(urlEqualTo(DEPOSIT_PATH))
                .inScenario(RETRY_DEPOSIT_SCENARIO)
                .whenScenarioStateIs("third")
                .willReturn(aResponse()
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody(DEPOSIT_OK_BODY)));
    }

    public static void verifyAccountsMe(WireMockServer server, int times) {
        server.verify(times, getRequestedFor(urlEqualTo(ACCOUNTS_ME_PATH)));
    }

    public static void verifyAccountsMeWithBearer(WireMockServer server, int times, String bearerToken) {
        server.verify(times, getRequestedFor(urlEqualTo(ACCOUNTS_ME_PATH))
                .withHeader(HttpHeaders.AUTHORIZATION, equalTo(bearerToken)));
    }

    public static void verifyDeposit(WireMockServer server, int times) {
        server.verify(times, postRequestedFor(urlEqualTo(DEPOSIT_PATH)));
    }

    public static void verifyDepositWithIdempotencyKey(WireMockServer server, int times, String idempotencyKey) {
        server.verify(times, postRequestedFor(urlEqualTo(DEPOSIT_PATH))
                .withHeader(HttpHeaderConstants.IDEMPOTENCY_KEY, equalTo(idempotencyKey)));
    }
}
