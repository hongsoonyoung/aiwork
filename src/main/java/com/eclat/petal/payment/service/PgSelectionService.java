package com.eclat.petal.payment.service;

import com.eclat.petal.payment.mapper.PaymentMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * PG 선택 서비스 (가중치 기반)
 * @author Claude
 * @version 1.0
 * @since 2025-10-28
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class PgSelectionService {

    private final PaymentMapper paymentMapper;

    /**
     * 가중치 기반 PG 선택
     * @return 선택된 PG 코드 (10: 토스, 20: 이니시스, 30: 나이스페이)
     */
    public String selectPgByWeight() {
        log.debug("PG 가중치 조회 시작");

        // DB에서 PG 가중치 조회 (현재 유효한 가중치)
        List<Map<String, Object>> pgWeights = paymentMapper.selectPgWeights();

        if (pgWeights == null || pgWeights.isEmpty()) {
            log.warn("PG 가중치 정보가 없습니다. 기본값(토스) 사용");
            return "10"; // 기본값: 토스
        }

        // 가중치 합계 계산 (DECIMAL 값을 BigDecimal로 처리)
        BigDecimal totalWeight = pgWeights.stream()
                .map(pg -> new BigDecimal(pg.get("wght").toString()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 랜덤 값 생성 (0.0 ~ totalWeight)
        Random random = new Random();
        double randomValue = random.nextDouble() * totalWeight.doubleValue();

        // 가중치 기반 PG 선택
        BigDecimal cumulativeWeight = BigDecimal.ZERO;
        for (Map<String, Object> pg : pgWeights) {
            BigDecimal weight = new BigDecimal(pg.get("wght").toString());
            cumulativeWeight = cumulativeWeight.add(weight);

            if (randomValue < cumulativeWeight.doubleValue()) {
                String pgCd = pg.get("pgCd").toString();
                String pgNm = pg.get("pgNm").toString();
                log.info("PG 선택 완료: {} ({}), 가중치: {}", pgNm, pgCd, weight);
                return pgCd;
            }
        }

        // 만약 선택되지 않으면 첫 번째 PG 반환
        String defaultPgCd = pgWeights.get(0).get("pgCd").toString();
        log.warn("PG 선택 실패, 첫 번째 PG 사용: {}", defaultPgCd);
        return defaultPgCd;
    }

    /**
     * PG 정보 조회
     * @param pgCd PG 코드
     * @return PG 정보
     */
    public Map<String, Object> getPgInfo(String pgCd) {
        return paymentMapper.selectPgInfo(pgCd);
    }
}
