package com.privacy.orderpay;

import com.privacy.orderpay.common.BusinessException;
import com.privacy.orderpay.domain.payment.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PaymentFactoryTest {

    @Test
    void factory_returnsAdapters_includingDigitalRmb() {
        PaymentFactory factory = new PaymentFactory(List.of(
                new WechatPaymentAdapter(),
                new AlipayPaymentAdapter(),
                new BankPaymentAdapter(),
                new DigitalRmbPaymentAdapter()
        ));
        assertEquals("WECHAT", factory.getAdapter("WECHAT").channel());
        assertEquals("DCEP", factory.getAdapter("DCEP").channel());
        assertTrue(factory.supportedChannels().contains("DCEP"));
    }

    @Test
    void factory_rejectsUnknownChannel() {
        PaymentFactory factory = new PaymentFactory(List.of(new WechatPaymentAdapter()));
        assertThrows(BusinessException.class, () -> factory.getAdapter("UNKNOWN"));
    }
}
