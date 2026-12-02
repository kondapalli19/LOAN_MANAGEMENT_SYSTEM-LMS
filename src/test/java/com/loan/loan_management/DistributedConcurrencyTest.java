//package com.loan.loan_management;
//
//import com.loan.loan_management.entity.Loan;
//import com.loan.loan_management.repository.LoanRepository;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import com.loan.loan_management.entity.LoanStatus;
//import org.springframework.boot.test.context.SpringBootTest;
//
//import java.time.LocalDate;
//
//import java.math.BigDecimal;
//import java.net.URI;
//import java.net.http.HttpClient;
//import java.net.http.HttpRequest;
//import java.net.http.HttpResponse;
//import java.util.UUID;
//import java.util.concurrent.CountDownLatch;
//import java.util.concurrent.ExecutionException;
//import java.util.concurrent.ExecutorService;
//import java.util.concurrent.Executors;
//import java.util.concurrent.Future;
//
//import static org.junit.jupiter.api.Assertions.assertTrue;
//
//@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
//class DistributedConcurrencyTest {
//
//    @Autowired
//    private LoanRepository loanRepository;
//
//    private final HttpClient httpClient =
//            HttpClient.newBuilder()
//                    .followRedirects(HttpClient.Redirect.NORMAL)
//                    .build();
//
//    @Test
//    void shouldHandleConcurrentApprovalAcrossTwoInstances()
//            throws Exception {
//
//        Loan loan = loanRepository.saveAndFlush(
//                Loan.builder()
//                        .userId(1L)
//                        .loanAmount(new BigDecimal("100000"))
//                        .interestRate(new BigDecimal("8.5"))
//                        .tenureMonths(60)
//                        .emiAmount(new BigDecimal("2050"))
//                        .outstandingAmount(new BigDecimal("100000"))
//                        .status(LoanStatus.PENDING)
//                        .createdDate(LocalDate.now())
//                        .active(true)
//                        .build()
//        );
//
//        Long loanId = loan.getLoanId();
//
//        // Create an independent authenticated session
//        // for each application instance.
//        Session session8082 =
//                login("http://localhost:8082");
//
//        Session session8083 =
//                login("http://localhost:8083");
//
//        System.out.println(
//                "8082 session: " + session8082.sessionCookie()
//        );
//
//        System.out.println(
//                "8083 session: " + session8083.sessionCookie()
//        );
//
//        ExecutorService executor =
//                Executors.newFixedThreadPool(2);
//
//        CountDownLatch startLatch =
//                new CountDownLatch(1);
//
//        Future<HttpResponse<String>> instance8082 =
//                executor.submit(() -> {
//
//                    await(startLatch);
//
//                    return approveLoan(
//                            "http://localhost:8082",
//                            loanId,
//                            session8082
//                    );
//                });
//
//        Future<HttpResponse<String>> instance8083 =
//                executor.submit(() -> {
//
//                    await(startLatch);
//
//                    return approveLoan(
//                            "http://localhost:8083",
//                            loanId,
//                            session8083
//                    );
//                });
//
//        // Release both client threads.
//        startLatch.countDown();
//
//        HttpResponse<String> response8082 =
//                getResult(instance8082);
//
//        HttpResponse<String> response8083 =
//                getResult(instance8083);
//
//        System.out.println(
//                "8082 status: "
//                        + response8082.statusCode()
//        );
//
//        System.out.println(
//                "8082 body: "
//                        + response8082.body()
//        );
//
//        System.out.println(
//                "8083 status: "
//                        + response8083.statusCode()
//        );
//
//        System.out.println(
//                "8083 body: "
//                        + response8083.body()
//        );
//
//        /*
//         * Exactly one request must succeed.
//         *
//         * One instance gets the database lock first:
//         *
//         *     200 → loan approved
//         *
//         * The second instance waits for the lock,
//         * sees APPROVED, and receives:
//         *
//         *     409 → loan already approved
//         */
//        assertTrue(
//                (response8082.statusCode() == 200
//                        && response8083.statusCode() == 409)
//                        ||
//                        (response8082.statusCode() == 409
//                                && response8083.statusCode() == 200)
//        );
//
//        executor.shutdown();
//    }
//
//    /**
//     * Creates an authenticated session for one application instance.
//     *
//     * Flow:
//     *
//     * GET  /auth/csrf
//     *      ↓
//     * obtain XSRF-TOKEN
//     *
//     * POST /auth/login
//     *      ↓
//     * obtain JSESSIONID
//     */
//    private Session login(String baseUrl)
//            throws Exception {
//
//        // -------------------------------------------------
//        // 1. Get CSRF token
//        // -------------------------------------------------
//
//        HttpRequest csrfRequest =
//                HttpRequest.newBuilder()
//                        .uri(
//                                URI.create(
//                                        baseUrl + "/auth/csrf"
//                                )
//                        )
//                        .GET()
//                        .build();
//
//        HttpResponse<String> csrfResponse =
//                httpClient.send(
//                        csrfRequest,
//                        HttpResponse.BodyHandlers.ofString()
//                );
//
//        assertTrue(
//                csrfResponse.statusCode() == 200,
//                "CSRF endpoint failed: "
//                        + csrfResponse.statusCode()
//        );
//
//        /*
//         * Spring returns something similar to:
//         *
//         * {
//         *   "token": "...",
//         *   "parameterName": "_csrf",
//         *   "headerName": "X-XSRF-TOKEN"
//         * }
//         */
//        String csrfToken =
//                extractJsonValue(
//                        csrfResponse.body(),
//                        "token"
//                );
//
//        String xsrfCookie =
//                extractCookie(
//                        csrfResponse,
//                        "XSRF-TOKEN"
//                );
//
//        if (xsrfCookie == null) {
//            throw new IllegalStateException(
//                    "XSRF-TOKEN cookie was not returned by "
//                            + baseUrl + "/auth/csrf"
//            );
//        }
//
//        // -------------------------------------------------
//        // 2. Login
//        // -------------------------------------------------
//
//        String loginBody = """
//                {
//                    "username": "john",
//                    "password": "John@12345"
//                }
//                """;
//
//        HttpRequest loginRequest =
//                HttpRequest.newBuilder()
//                        .uri(
//                                URI.create(
//                                        baseUrl + "/auth/login"
//                                )
//                        )
//                        .header(
//                                "Content-Type",
//                                "application/json"
//                        )
//                        .header(
//                                "X-XSRF-TOKEN",
//                                csrfToken
//                        )
//                        .header(
//                                "Cookie",
//                                "XSRF-TOKEN=" + xsrfCookie
//                        )
//                        .POST(
//                                HttpRequest.BodyPublishers.ofString(
//                                        loginBody
//                                )
//                        )
//                        .build();
//
//        HttpResponse<String> loginResponse =
//                httpClient.send(
//                        loginRequest,
//                        HttpResponse.BodyHandlers.ofString()
//                );
//
//        assertTrue(
//                loginResponse.statusCode() == 204
//                        || loginResponse.statusCode() == 200,
//                "Login failed for "
//                        + baseUrl
//                        + ". Status: "
//                        + loginResponse.statusCode()
//        );
//
//        String sessionId =
//                extractCookie(
//                        loginResponse,
//                        "JSESSIONID"
//                );
//
//        if (sessionId == null) {
//            throw new IllegalStateException(
//                    "JSESSIONID cookie was not returned by "
//                            + baseUrl + "/auth/login"
//            );
//        }
//
//        return new Session(
//                "JSESSIONID=" + sessionId,
//                "XSRF-TOKEN=" + xsrfCookie,
//                csrfToken
//        );
//    }
//
//    private HttpResponse<String> approveLoan(
//            String baseUrl,
//            Long loanId,
//            Session session) throws Exception {
//
//        HttpRequest request =
//                HttpRequest.newBuilder()
//                        .uri(
//                                URI.create(
//                                        baseUrl
//                                                + "/api/loans/"
//                                                + loanId
//                                                + "/approve"
//                                )
//                        )
//                        .header(
//                                "x-fapi-auth-date",
//                                "2026-08-27T13:26:11.214Z"
//                        )
//                        .header(
//                                "x-fapi-customer-ip-address",
//                                "127.0.0.1"
//                        )
//                        .header(
//                                "x-fapi-interaction-id",
//                                UUID.randomUUID().toString()
//                        )
//                        .header(
//                                "X-XSRF-TOKEN",
//                                session.csrfToken()
//                        )
//                        .header(
//                                "Cookie",
//                                session.sessionCookie()
//                                        + "; "
//                                        + session.xsrfCookie()
//                        )
//                        .method(
//                                "PATCH",
//                                HttpRequest.BodyPublishers.noBody()
//                        )
//                        .build();
//
//        return httpClient.send(
//                request,
//                HttpResponse.BodyHandlers.ofString()
//        );
//    }
//
//    private String extractCookie(
//            HttpResponse<?> response,
//            String cookieName) {
//
//        return response.headers()
//                .allValues("Set-Cookie")
//                .stream()
//                .map(cookie -> extractCookieValue(
//                        cookie,
//                        cookieName
//                ))
//                .filter(value -> value != null)
//                .findFirst()
//                .orElse(null);
//    }
//
//    private String extractCookieValue(
//            String cookie,
//            String cookieName) {
//
//        String prefix = cookieName + "=";
//
//        int start = cookie.indexOf(prefix);
//
//        if (start < 0) {
//            return null;
//        }
//
//        start += prefix.length();
//
//        int end = cookie.indexOf(';', start);
//
//        if (end < 0) {
//            end = cookie.length();
//        }
//
//        return cookie.substring(start, end);
//    }
//
//    private String extractJsonValue(
//            String json,
//            String field) {
//
//        String search =
//                "\"" + field + "\":\"";
//
//        int start =
//                json.indexOf(search);
//
//        if (start < 0) {
//            throw new IllegalStateException(
//                    "Could not find field '"
//                            + field
//                            + "' in response: "
//                            + json
//            );
//        }
//
//        start += search.length();
//
//        int end =
//                json.indexOf('"', start);
//
//        return json.substring(start, end);
//    }
//
//    private HttpResponse<String> getResult(
//            Future<HttpResponse<String>> future)
//            throws Exception {
//
//        try {
//            return future.get();
//        } catch (ExecutionException e) {
//
//            throw new RuntimeException(
//                    "Concurrent request failed",
//                    e.getCause()
//            );
//        }
//    }
//
//    private void await(CountDownLatch latch) {
//
//        try {
//            latch.await();
//        } catch (InterruptedException e) {
//
//            Thread.currentThread().interrupt();
//
//            throw new IllegalStateException(
//                    "Test thread interrupted",
//                    e
//            );
//        }
//    }
//
//    private record Session(
//            String sessionCookie,
//            String xsrfCookie,
//            String csrfToken
//    ) {
//    }
//}