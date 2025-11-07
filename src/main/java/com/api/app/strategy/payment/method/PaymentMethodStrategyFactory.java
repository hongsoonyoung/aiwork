package com.api.app.strategy.payment.method;

import com.api.app.common.exception.ApiException;
import com.api.app.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 결제수단 전략 Factory
 * 결제방식 코드에 따라 적절한 결제수단 전략을 반환합니다.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class PaymentMethodStrategyFactory {

    private final List<PaymentMethodStrategy> strategies;
    private Map<String, PaymentMethodStrategy> strategyMap;

    /**
     * 전략 맵 초기화
     */
    private void initStrategyMap() {
        if (strategyMap == null) {
            strategyMap = strategies.stream()
                .collect(Collectors.toMap(PaymentMethodStrategy::getPaymentMethodCode, Function.identity()));
        }
    }

    /**
     * 결제방식 코드로 결제수단 전략 선택
     */
    public PaymentMethodStrategy getStrategy(String paymentMethodCode) {
        initStrategyMap();

        PaymentMethodStrategy strategy = strategyMap.get(paymentMethodCode);
        if (strategy == null) {
            throw new ApiException(ErrorCode.INVALID_INPUT_VALUE, "지원하지 않는 결제수단입니다: " + paymentMethodCode);
        }

        log.debug("결제수단 전략 선택: code={}, strategy={}", paymentMethodCode, strategy.getClass().getSimpleName());
        return strategy;
    }
}
