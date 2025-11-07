package com.api.app.strategy.payment.pg;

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
 * PG 결제 전략 팩토리
 * PG사 코드에 따라 적절한 PG 전략을 반환합니다.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class PgPaymentStrategyFactory {

    private final List<PgPaymentStrategy> pgStrategies;
    private Map<String, PgPaymentStrategy> strategyMap;

    /**
     * PG 코드로 전략 조회
     */
    public PgPaymentStrategy getStrategy(String pgCd) {
        if (strategyMap == null) {
            strategyMap = pgStrategies.stream()
                .collect(Collectors.toMap(PgPaymentStrategy::getPgCode, Function.identity()));
        }

        PgPaymentStrategy strategy = strategyMap.get(pgCd);
        if (strategy == null) {
            log.error("지원하지 않는 PG사 코드: {}", pgCd);
            throw new ApiException(ErrorCode.INVALID_INPUT_VALUE,
                String.format("지원하지 않는 PG사입니다: %s", pgCd));
        }

        return strategy;
    }
}
