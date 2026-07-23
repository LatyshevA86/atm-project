package ru.otus.routing.wiremock;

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
import ru.otus.routing.constants.HttpHeaderConstants;

@UtilityClass
public class WireMockBankUtils {

    public static final String ACCOUNT_BY_USER_PATH = "/api/accounts/users/1";
    public static final String DEBIT_PATH = "/api/accounts/10/debit";
    public static final String CREDIT_PATH = "/api/accounts/10/credit";

    private static final String ACCOUNT_OK_BODY =
            "{\"id\":10,\"userId\":1,\"balance\":50000,\"currency\":\"RUB\"}";
    private static final String DEBIT_OK_BODY =
            "{\"success\":true,\"balance\":45000,\"message\":\"Debit successful\"}";
    private static final String CREDIT_OK_BODY =
            "{\"success\":true,\"balance\":51000,\"message\":\"Credit successful\"}";
    private static final String RETRY_SCENARIO = "retry-get";
    private static final String RETRY_CREDIT_SCENARIO = "retry-credit";

    public static void reset(WireMockServer server) {
        server.resetAll();
    }

    public static void stubDefaultProxyResponses(WireMockServer server) {
        stubAccountByUserOk(server);
        stubDebitOk(server);
    }

    public static void stubAccountByUserOk(WireMockServer server) {
        server.stubFor(WireMock.get(urlEqualTo(ACCOUNT_BY_USER_PATH))
                .willReturn(aResponse()
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody(ACCOUNT_OK_BODY)));
    }

    public static void stubDebitOk(WireMockServer server) {
        server.stubFor(WireMock.post(urlEqualTo(DEBIT_PATH))
                .willReturn(aResponse()
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody(DEBIT_OK_BODY)));
    }

    public static void stubAccountByUserStatus(WireMockServer server, int status) {
        server.stubFor(WireMock.get(urlEqualTo(ACCOUNT_BY_USER_PATH))
                .willReturn(aResponse().withStatus(status)));
    }

    public static void stubAccountByUserRetryThenOk(WireMockServer server) {
        server.stubFor(WireMock.get(urlEqualTo(ACCOUNT_BY_USER_PATH))
                .inScenario(RETRY_SCENARIO)
                .whenScenarioStateIs(Scenario.STARTED)
                .willReturn(aResponse().withStatus(HttpStatus.SERVICE_UNAVAILABLE.value()))
                .willSetStateTo("second"));
        server.stubFor(WireMock.get(urlEqualTo(ACCOUNT_BY_USER_PATH))
                .inScenario(RETRY_SCENARIO)
                .whenScenarioStateIs("second")
                .willReturn(aResponse().withStatus(HttpStatus.SERVICE_UNAVAILABLE.value()))
                .willSetStateTo("third"));
        server.stubFor(WireMock.get(urlEqualTo(ACCOUNT_BY_USER_PATH))
                .inScenario(RETRY_SCENARIO)
                .whenScenarioStateIs("third")
                .willReturn(aResponse()
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody(ACCOUNT_OK_BODY)));
    }

    public static void stubDebitStatus(WireMockServer server, int status) {
        server.stubFor(WireMock.post(urlEqualTo(DEBIT_PATH))
                .willReturn(aResponse().withStatus(status)));
    }

    public static void stubCreditStatus(WireMockServer server, int status) {
        server.stubFor(WireMock.post(urlEqualTo(CREDIT_PATH))
                .willReturn(aResponse().withStatus(status)));
    }

    public static void stubCreditRetryThenOk(WireMockServer server) {
        server.stubFor(WireMock.post(urlEqualTo(CREDIT_PATH))
                .inScenario(RETRY_CREDIT_SCENARIO)
                .whenScenarioStateIs(Scenario.STARTED)
                .willReturn(aResponse().withStatus(HttpStatus.SERVICE_UNAVAILABLE.value()))
                .willSetStateTo("second"));
        server.stubFor(WireMock.post(urlEqualTo(CREDIT_PATH))
                .inScenario(RETRY_CREDIT_SCENARIO)
                .whenScenarioStateIs("second")
                .willReturn(aResponse().withStatus(HttpStatus.SERVICE_UNAVAILABLE.value()))
                .willSetStateTo("third"));
        server.stubFor(WireMock.post(urlEqualTo(CREDIT_PATH))
                .inScenario(RETRY_CREDIT_SCENARIO)
                .whenScenarioStateIs("third")
                .willReturn(aResponse()
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody(CREDIT_OK_BODY)));
    }

    public static void verifyAccountByUser(WireMockServer server, int times) {
        server.verify(times, getRequestedFor(urlEqualTo(ACCOUNT_BY_USER_PATH)));
    }

    public static void verifyCredit(WireMockServer server, int times) {
        server.verify(times, postRequestedFor(urlEqualTo(CREDIT_PATH)));
    }

    public static void verifyDebitWithIdempotencyKey(WireMockServer server, int times, String idempotencyKey) {
        server.verify(times, postRequestedFor(urlEqualTo(DEBIT_PATH))
                .withHeader(HttpHeaderConstants.IDEMPOTENCY_KEY, equalTo(idempotencyKey)));
    }

    public static void verifyCreditWithIdempotencyKey(WireMockServer server, int times, String idempotencyKey) {
        server.verify(times, postRequestedFor(urlEqualTo(CREDIT_PATH))
                .withHeader(HttpHeaderConstants.IDEMPOTENCY_KEY, equalTo(idempotencyKey)));
    }
}
