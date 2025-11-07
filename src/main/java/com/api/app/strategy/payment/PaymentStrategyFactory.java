package com.api.app.strategy.payment;

import com.api.app.enums.PAY005;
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
 * 결제 전략 Factory
 * PG사 코드에 따라 적절한 결제 전략을 반환합니다.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class PaymentStrategyFactory {

    private final List<PaymentStrategy> strategies;
    private Map<String, PaymentStrategy> strategyMap;

    /**
     * 전략 맵 초기화
     */
    private void initStrategyMap() {
        if (strategyMap == null) {
            strategyMap = strategies.stream()
                .collect(Collectors.toMap(PaymentStrategy::getPgCode, Function.identity()));
        }
    }

    /**
     * PG 코드로 결제 전략 선택
     */
    public PaymentStrategy getStrategy(String pgCode) {
        initStrategyMap();

        PaymentStrategy strategy = strategyMap.get(pgCode);
        if (strategy == null) {
            throw new ApiException(ErrorCode.INVALID_INPUT_VALUE, "지원하지 않는 PG사입니다: " + pgCode);
        }

        log.debug("결제 전략 선택: pgCode={}, strategy={}", pgCode, strategy.getClass().getSimpleName());
        return strategy;
    }

    /**
     * 가중치 기반 PG 선택
     */
    public PaymentStrategy selectByWeight() {
        PAY005 selectedPg = PAY005.selectByWeight();
        log.info("가중치 기반 PG 선택: {}", selectedPg.getDescription());
        return getStrategy(selectedPg.getCode());
    }

    /**
     * PG Enum으로 결제 전략 선택
     */
    public PaymentStrategy getStrategy(PAY005 pg) {
        return getStrategy(pg.getCode());
    }
}
