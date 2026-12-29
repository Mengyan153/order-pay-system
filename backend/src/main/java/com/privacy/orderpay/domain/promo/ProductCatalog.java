package com.privacy.orderpay.domain.promo;

import com.privacy.orderpay.common.BusinessException;
import com.privacy.orderpay.entity.PromoRule;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

@Component
public class ProductCatalog {
    public record Product(String key, String name, BigDecimal price) {}
    public record Offer(Long id, String ruleName, BigDecimal threshold, BigDecimal payAmount, boolean eligible) {}
    public record Listing(String key, String name, BigDecimal price, List<Offer> offers) {}

    private static final List<Product> PRODUCTS = List.of(
            new Product("course", "软件架构精品课", new BigDecimal("199.00")),
            new Product("java", "Java 企业级开发实战", new BigDecimal("249.00")),
            new Product("security", "隐私与支付安全课", new BigDecimal("179.00")),
            new Product("cloud", "云原生微服务实战", new BigDecimal("299.00")),
            new Product("book", "设计模式实战手册", new BigDecimal("89.00")),
            new Product("vip", "年度会员套餐", new BigDecimal("365.00")));

    private final PromoEngine engine;

    public ProductCatalog(PromoEngine engine) {
        this.engine = engine;
    }

    public Product find(String key) {
        return PRODUCTS.stream().filter(p -> p.key().equals(key)).findFirst()
                .orElseThrow(() -> new BusinessException("商品不存在，请刷新后重试"));
    }

    public List<Listing> listings(List<PromoRule> enabledRules) {
        return PRODUCTS.stream().map(p -> new Listing(p.key(), p.name(), p.price(),
                enabledRules.stream().map(rule -> {
                    BigDecimal pay = engine.apply(p.price(), rule);
                    boolean eligible = rule.getThreshold() == null || p.price().compareTo(rule.getThreshold()) >= 0;
                    return new Offer(rule.getId(), rule.getRuleName(), rule.getThreshold(), pay, eligible);
                }).sorted(Comparator.comparing(Offer::payAmount)).toList())).toList();
    }
}
