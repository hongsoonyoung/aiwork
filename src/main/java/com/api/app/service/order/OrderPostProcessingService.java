package com.api.app.service.order;

import com.api.app.repository.order.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 주문 후처리 Service
 * PRD 요구사항: 주문 후처리는 트랜잭션 분리
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class OrderPostProcessingService {

    private final OrderRepository orderRepository;

    /**
     * 주문 후처리 (트랜잭션 분리)
     * PRD 요구사항: 주문 후처리는 트랜잭션 분리
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void completeOrderPostProcessing(String ordNo, List<Long> cartNos) {
        log.info("주문 후처리 시작 (트랜잭션 분리): ordNo={}", ordNo);

        // 장바구니 주문 완료 처리
        for (Long cartNo : cartNos) {
            orderRepository.updateCartOrdered(cartNo);
        }

        log.info("주문 후처리 완료: ordNo={}", ordNo);
    }
}
