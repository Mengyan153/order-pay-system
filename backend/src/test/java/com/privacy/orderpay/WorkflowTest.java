package com.privacy.orderpay;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.privacy.orderpay.common.PrivacyMask;
import com.privacy.orderpay.domain.notify.NotifyRetryService;
import com.privacy.orderpay.mapper.PaymentRecordMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@SpringBootTest(properties = {
        "app.admin-password=PaySafe2026",
        "payment.auto-settle-delay-ms=-1",
        "payment.refund-settle-delay-ms=0"
})
@ActiveProfiles("demo")
@AutoConfigureMockMvc
class WorkflowTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired PaymentRecordMapper payments;
    @Autowired JdbcTemplate db;
    @Autowired NotifyRetryService retries;

    private static final String KEY = "a".repeat(64);
    private MockHttpSession admin;
    private MockHttpSession customer;
    private String customerPhone;

    @org.junit.jupiter.api.BeforeEach
    void login() throws Exception {
        var adminResult = mvc.perform(post("/session/login").contentType("application/json")
                .content(json.writeValueAsBytes(Map.of("password","PaySafe2026")))).andReturn();
        admin = (MockHttpSession) adminResult.getRequest().getSession(false);
        assertThat(admin).isNotNull();

        customerPhone = "139" + String.format("%08d", ThreadLocalRandom.current().nextInt(100_000_000));
        var userResult = mvc.perform(post("/auth/register").contentType("application/json")
                .content(json.writeValueAsBytes(Map.of(
                        "phone", customerPhone,
                        "password", "Passw0rd",
                        "nickname", "测友")))).andReturn();
        assertThat(json.readTree(userResult.getResponse().getContentAsByteArray()).path("code").asInt()).isZero();
        customer = (MockHttpSession) userResult.getRequest().getSession(false);
        assertThat(customer).isNotNull();
    }

    private JsonNode call(String path, Object body) throws Exception {
        var request = body == null ? get(path) : post(path).contentType("application/json")
                .content(json.writeValueAsBytes(body));
        if (path.matches("/(audit|notify)/.*|/pay/page.*|/order/(dashboard|summary).*"))
            request.session(admin).header("X-Portal", "admin");
        else request.session(customer).header("X-Client-Key", KEY);
        var result = mvc.perform(request).andReturn().getResponse();
        assertThat(result.getStatus()).isEqualTo(200);
        return json.readTree(result.getContentAsByteArray());
    }

    private JsonNode ok(String path, Object body) throws Exception {
        JsonNode response = call(path, body);
        assertThat(response.get("code").asInt()).as(response.toString()).isZero();
        return response.get("data");
    }

    private void rejected(String path, Object body) throws Exception {
        assertThat(call(path, body).get("code").asInt()).isNotZero();
    }

    private String create() throws Exception {
        var data = ok("/order/create", Map.of("userPhone", customerPhone, "productKey", "course",
                "originalAmount", 1, "promoRuleId", 4, "expectedPayAmount", 169.15));
        assertThat(data.path("payAmount").asDouble()).isEqualTo(169.15);
        assertThat(data.path("userPhone").asText()).isEqualTo(PrivacyMask.phone(customerPhone));
        return data.get("orderNo").asText();
    }

    @Test
    void registerLoginAndGuestCannotCreate() throws Exception {
        rejected("/auth/login", Map.of("phone", customerPhone, "password", "wrong-pass"));
        var guest = mvc.perform(post("/order/create").contentType("application/json")
                .header("X-Client-Key", KEY)
                .content(json.writeValueAsBytes(Map.of("userPhone", customerPhone, "productKey", "book"))));
        assertThat(json.readTree(guest.andReturn().getResponse().getContentAsByteArray()).path("code").asInt()).isEqualTo(-1);
        var me = ok("/auth/me", null);
        assertThat(me.path("authenticated").asBoolean()).isTrue();
        assertThat(me.path("phone").asText(null)).isNull();
        assertThat(me.path("maskedPhone").asText()).isEqualTo(PrivacyMask.phone(customerPhone));
    }

    @Test
    void invalidCredentialsAndUnownedCallbackCannotChangeOrder() throws Exception {
        rejected("/session/login", Map.of("password", "wrong"));
        String no = create();
        var receipt = ok("/order/pay", Map.of("orderNo", no, "channel", "WECHAT"));
        var result = mvc.perform(post("/pay/callback/mock-success").header("X-Client-Key", "b".repeat(64))
                .contentType("application/json").content(json.writeValueAsBytes(receipt))).andReturn().getResponse();
        assertThat(json.readTree(result.getContentAsByteArray()).path("code").asInt()).isEqualTo(-1);
        assertThat(ok("/order/detail/" + no, null).path("status").asText()).isEqualTo("PAYING");
    }

    @Test
    void portalBoundariesAndDashboard() throws Exception {
        for (var path : List.of("/order/dashboard", "/pay/records", "/notify/logs", "/audit/page", "/promo/list")) {
            assertThat(mvc.perform(get(path).header("X-Portal","admin")).andReturn().getResponse().getStatus()).isEqualTo(401);
        }
        assertThat(mvc.perform(post("/promo/toggle/1").session(admin).contentType("application/json")
                .content("{}")).andReturn().getResponse().getStatus()).isEqualTo(401);
        String no = create();
        var other = "b".repeat(64);
        for (var req : List.of(get("/order/detail/" + no), post("/order/refund/" + no), post("/order/close/" + no),
                post("/order/pay").contentType("application/json").content(json.writeValueAsBytes(Map.of("orderNo", no, "channel","BANK","bankCardNo","6222222222225555"))))) {
            var result = mvc.perform(req.header("X-Client-Key",other)).andReturn().getResponse();
            assertThat(json.readTree(result.getContentAsByteArray()).path("code").asInt()).isEqualTo(-1);
        }
        var page = mvc.perform(get("/order/page?q=" + no).session(admin).header("X-Client-Key",other)).andReturn().getResponse();
        assertThat(json.readTree(page.getContentAsByteArray()).at("/data/total").asInt()).isZero();
        assertThat(ok("/order/detail/" + no, null).path("status").asText()).isEqualTo("PENDING");
        assertThat(ok("/order/dashboard?days=30",null).path("trend").size()).isPositive();
        assertThat(ok("/order/dashboard",null).path("recent").get(0).has("ownerHash")).isFalse();
        rejected("/order/dashboard?days=300",null);
        mvc.perform(post("/session/logout").header("X-Portal","admin").session(admin));
        assertThat(admin.isInvalid()).isTrue();
    }

    @Test
    void catalogAndPriceValidation() throws Exception {
        var products = ok("/order/catalog", null);
        assertThat(products.size()).isEqualTo(6);
        assertThat(products.get(0).path("key").asText()).isEqualTo("course");
        assertThat(products.get(4).at("/offers/0/payAmount").asDouble()).isEqualTo(75.65); // book 89 * 0.85
        // 登录用户创建时强制绑定账号手机号，客户端伪造号码无效
        var bound = ok("/order/create", Map.of("userPhone", "123", "productKey", "course"));
        assertThat(bound.path("userPhone").asText()).isEqualTo(PrivacyMask.phone(customerPhone));
        rejected("/order/create", Map.of("userPhone", customerPhone, "productKey", "vip", "expectedPayAmount", 1));
        rejected("/order/quote", Map.of("originalAmount", 1.999));
        rejected("/order/quote", Map.of("originalAmount", -10));
        assertThat(ok("/order/quote", Map.of("originalAmount", 200, "promoRuleId", 2)).path("payAmount").asInt()).isEqualTo(150);
    }

    @Test
    void lookupAfterRefreshRejectsMismatchedCallbackAndReplayNotifiesOnlyOnce() throws Exception {
        String no = create();
        rejected("/order/pay", Map.of("orderNo", no, "channel", "BANK", "bankCardNo", "123"));
        var paid = ok("/order/pay", Map.of("orderNo", no, "channel", "BANK", "bankCardNo", "6222222222225555"));
        assertThat(payments.latest(no).getBankCardNo()).isEqualTo("6222********5555");
        assertThat(paid.path("bankCardNo").asText()).isEqualTo("6222 **** **** 5555");
        var detail = ok("/order/detail/" + no, null);
        String trade = paid.get("tradeNo").asText();
        assertThat(detail.path("tradeNo").asText()).isEqualTo(trade);
        assertThat(detail.path("userPhone").asText()).isEqualTo(PrivacyMask.phone(customerPhone));
        var callback = Map.of("orderNo", no, "tradeNo", trade, "channel", "BANK");
        rejected("/pay/callback", callback);
        rejected("/pay/callback/mock-success", Map.of("orderNo", no, "tradeNo", "wrong", "channel", "BANK"));
        rejected("/pay/callback/mock-success", Map.of("orderNo", no, "tradeNo", trade, "channel", "WECHAT"));
        assertThat(ok("/pay/callback/mock-success", callback).path("status").asText()).isEqualTo("PAID");
        ok("/pay/callback/mock-success", callback);
        rejected("/order/close/" + no, Map.of());
        assertThat(ok("/order/refund/" + no, Map.of()).path("status").asText()).isIn("REFUNDING", "REFUNDED");
        await().atMost(5, TimeUnit.SECONDS).untilAsserted(() ->
                assertThat(ok("/order/detail/" + no, null).path("status").asText()).isEqualTo("REFUNDED"));
        rejected("/order/refund/" + no, Map.of());
        assertThat(ok("/pay/callback/mock-success", callback).path("status").asText()).isEqualTo("REFUNDED");
        await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> assertThat(db.queryForObject(
                "SELECT COUNT(*) FROM notify_logs WHERE order_no = ? AND status='SUCCESS'", Integer.class, no)).isEqualTo(5));
        assertThat(ok("/pay/page?q=" + no, null).at("/records/0/bankCardNo").asText()).isEqualTo("6222 **** **** 5555");
        assertThat(ok("/pay/secret-hint", null).has("demoSign")).isFalse();
    }

    @Test
    void concurrentPaymentHasOneWinnerAndClosedCannotSettle() throws Exception {
        String no = create();
        var pool = Executors.newFixedThreadPool(2);
        CountDownLatch gate = new CountDownLatch(1);
        try {
            var results = List.of("WECHAT", "DCEP").stream().map(channel -> pool.submit(() -> {
                gate.await();
                return call("/order/pay", Map.of("orderNo", no, "channel", channel)).get("code").asInt();
            })).toList();
            gate.countDown();
            assertThat(List.of(results.get(0).get(5, TimeUnit.SECONDS), results.get(1).get(5, TimeUnit.SECONDS)))
                    .containsExactlyInAnyOrder(0, -1);
            assertThat(ok("/pay/page?q=" + no, null).path("total").asInt()).isEqualTo(1);
            ok("/order/close/" + no, Map.of());
            var detail = ok("/order/detail/" + no, null);
            assertThat(detail.path("payStatus").asText()).isEqualTo("CLOSED");
            rejected("/pay/callback/mock-success", Map.of("orderNo", no, "tradeNo", detail.get("tradeNo"),
                    "channel", detail.get("channel")));
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void pagingSearchAndLegacyShape() throws Exception {
        String no = create();
        assertThat(ok("/order/summary", null).findValuesAsText("status")).contains("PENDING", "PAID");
        var result = ok("/order/page?q=" + no + "&page=1&size=2&status=PENDING", null);
        assertThat(result.path("total").asInt()).isEqualTo(1);
        assertThat(result.at("/records/0/orderNo").asText()).isEqualTo(no);
        assertThat(ok("/order/list", null).isArray()).isTrue();
        assertThat(ok("/order/list?limit=1", null).size()).isOne();
        rejected("/order/list?limit=101", null);
        assertThat(ok("/audit/page?size=2", null).get("records").size()).isEqualTo(2);
        rejected("/order/page?size=101", null);
        rejected("/order/page?page=0", null);
        rejected("/order/page?size=x", null);
    }

    @Test
    void retryHonorsBackoffAndSkipsSuccessfulRecords() throws Exception {
        String no = create();
        String id = ok("/notify/mock-fail?orderNo=" + no, Map.of()).get("id").asText();
        retries.scheduledRetry();
        assertThat(ok("/notify/page?q=" + no, null).at("/records/0/status").asText()).isEqualTo("FAIL");
        assertThat(ok("/notify/retry/" + id, Map.of()).get("retryCount").asInt()).isEqualTo(1);
        rejected("/notify/retry/" + id, Map.of());
    }

    @Test
    void malformedOrPreviouslyMaskedDataNeverLeaks() {
        assertThat(PrivacyMask.phone("123456789")).isEqualTo("****");
        assertThat(PrivacyMask.card("1234********5678")).isEqualTo("1234 **** **** 5678");
        assertThat(PrivacyMask.card("6222021234567890123")).isEqualTo("6222 **** **** 0123");
        assertThat(PrivacyMask.card("invalid")).isEqualTo("****");
        assertThat(PrivacyMask.cardStore("6222021234567890123")).isEqualTo("6222********0123");
    }

    @Test
    void bothBenchmarkPathsStillWork() throws Exception {
        for (String version : List.of("v1", "v2")) {
            var receipt = ok("/order/pay/" + version + "/bench", Map.of());
            assertThat(receipt.path("version").asText()).isEqualTo(version);
            assertThat(receipt.path("status").asText()).isEqualTo("PAID");
            assertThat(receipt.path("userPhone").asText()).isEqualTo("138****8000");
        }
    }
}
