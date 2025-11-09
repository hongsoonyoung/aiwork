package com.api.app.domain.claim;

import com.api.app.common.exception.ApiException;
import com.api.app.common.exception.ErrorCode;
import com.api.app.dto.processing.claim.ClaimProcessingData;
import com.api.app.dto.request.claim.OrderCancelRequest;
import com.api.app.entity.order.OrderDetail;
import com.api.app.entity.payment.PaymentBase;
import com.api.app.enums.ORD001;
import com.api.app.enums.ORD002;
import com.api.app.enums.PAY001;
import com.api.app.enums.PAY003;
import com.api.app.repository.claim.ClaimRepository;
import com.api.app.repository.payment.PaymentRepository;
import com.api.app.repository.product.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 클레임 Domain Service
 * 클레임 도메인의 핵심 비즈니스 로직을 처리합니다.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ClaimDomainService {

    private final ClaimRepository claimRepository;
    private final PaymentRepository paymentRepository;
    private final ProductRepository productRepository;

    /**
     * 주문 취소 데이터 유효성 검증
     */
    public void validateCancelData(ClaimProcessingData data) {
        log.debug("주문 취소 데이터 유효성 검증 시작: ordNo={}", data.getOrdNo());

        List<OrderCancelRequest.CancelProduct> cancelProducts = data.getRequest().getCancelProducts();

        for (OrderCancelRequest.CancelProduct cancelProduct : cancelProducts) {
            // 1. 주문 상세 조회
            OrderDetail originalDetail = claimRepository.selectOrderDetailForCancel(
                data.getOrdNo(),
                cancelProduct.getOrdGoodsSeq(),
                "1"  // 원주문 처리순번
            );

            if (originalDetail == null) {
                throw new ApiException(ErrorCode.ORDER_NOT_FOUND,
                    "주문 상세 정보를 찾을 수 없습니다.");
            }

            // 2. 주문 내역 구분 확인 (주문만 취소 가능)
            if (!ORD001.ORDER.getCode().equals(originalDetail.getOrdDtlGbCd())) {
                throw new ApiException(ErrorCode.INVALID_INPUT_VALUE,
                    String.format("주문이 아닌 상품은 취소할 수 없습니다. (상품: %s)", originalDetail.getProdNm()));
            }

            // 3. 주문 상태 확인 (주문완료, 결제완료, 상품준비중만 취소 가능)
            if (!ORD002.ORDER_COMPLETE.getCode().equals(originalDetail.getOrdDtlStatCd())
                && !ORD002.PAYMENT_COMPLETE.getCode().equals(originalDetail.getOrdDtlStatCd())
                && !ORD002.PRODUCT_PREPARE.getCode().equals(originalDetail.getOrdDtlStatCd())) {
                throw new ApiException(ErrorCode.INVALID_INPUT_VALUE,
                    String.format("현재 상태에서는 취소할 수 없습니다. (상품: %s, 상태: %s)",
                        originalDetail.getProdNm(), originalDetail.getOrdDtlStatCd()));
            }

            // 4. 취소 가능 수량 확인
            if (!originalDetail.isPartialCancellable(cancelProduct.getCancelQty())) {
                throw new ApiException(ErrorCode.INVALID_INPUT_VALUE,
                    String.format("취소 가능한 수량을 초과했습니다. (상품: %s, 취소가능: %d, 요청: %d)",
                        originalDetail.getProdNm(),
                        originalDetail.getAvailableCancelQty(),
                        cancelProduct.getCancelQty()));
            }

            // 5. 취소 금액 계산
            data.calculateCancelAmount(originalDetail, cancelProduct.getCancelQty());
        }

        log.debug("주문 취소 데이터 유효성 검증 완료: totalCancelAmt={}", data.getTotalCancelAmt());
    }

    /**
     * 원주문 결제 정보 조회 및 환불 금액 계산
     */
    public void prepareRefundPayments(ClaimProcessingData data) {
        log.debug("원주문 결제 정보 조회 및 환불 금액 계산 시작: ordNo={}", data.getOrdNo());

        // 1. 원주문 결제 정보 조회
        List<PaymentBase> originalPayments = paymentRepository.selectPaymentsByOrderNo(data.getOrdNo());
        if (originalPayments == null || originalPayments.isEmpty()) {
            throw new ApiException(ErrorCode.PAYMENT_NOT_FOUND, "원주문 결제 정보를 찾을 수 없습니다.");
        }

        for (PaymentBase payment : originalPayments) {
            data.addOriginalPayment(payment);
        }

        // 2. 최종 환불 금액 계산
        data.calculateTotalRefundAmount();

        // 3. 환불 우선순위별 금액 계산 (카드 -> 적립금)
        data.calculateRefundByPriority();

        log.debug("환불 금액 계산 완료: totalRefundAmt={}, cardRefundAmt={}, pointRefundAmt={}",
            data.getTotalRefundAmt(), data.getCardRefundAmt(), data.getPointRefundAmt());
    }

    /**
     * 클레임 주문 상세 데이터 생성
     */
    public void createClaimOrderDetails(ClaimProcessingData data) {
        log.debug("클레임 주문 상세 데이터 생성 시작: clmNo={}", data.getClmNo());

        List<OrderCancelRequest.CancelProduct> cancelProducts = data.getRequest().getCancelProducts();
        int maxOrdDtlSeq = claimRepository.selectMaxOrdDtlSeq(data.getOrdNo());
        int nextOrdDtlSeq = maxOrdDtlSeq + 1;

        for (OrderCancelRequest.CancelProduct cancelProduct : cancelProducts) {
            // 1. 원주문 상세 조회
            OrderDetail originalDetail = claimRepository.selectOrderDetailForCancel(
                data.getOrdNo(),
                cancelProduct.getOrdGoodsSeq(),
                "1"
            );

            // 2. 원주문 상세 업데이트 (cancel_qty 증가)
            int updated = claimRepository.updateOrderDetailCancelQty(
                data.getOrdNo(),
                cancelProduct.getOrdGoodsSeq(),
                "1",
                cancelProduct.getCancelQty(),
                data.getMbrNo()
            );

            if (updated == 0) {
                throw new ApiException(ErrorCode.INTERNAL_SERVER_ERROR,
                    "주문 상세 업데이트 실패");
            }

            // 3. 최대 주문처리순번 조회 및 증가
            Integer maxOrdProcSeq = claimRepository.selectMaxOrdProcSeq(
                data.getOrdNo(),
                cancelProduct.getOrdGoodsSeq()
            );
            int nextOrdProcSeq = (maxOrdProcSeq != null ? maxOrdProcSeq : 1) + 1;
            log.debug("주문처리순번 계산: ordGoodsSeq={}, maxOrdProcSeq={}, nextOrdProcSeq={}",
                cancelProduct.getOrdGoodsSeq(), maxOrdProcSeq, nextOrdProcSeq);

            // 4. 클레임 주문 상세 생성 (새로운 처리순번)
            OrderDetail claimDetail = OrderDetail.builder()
                .ordNo(data.getOrdNo())
                .ordDtlSeq(nextOrdDtlSeq++)
                .ordGoodsSeq(cancelProduct.getOrdGoodsSeq())
                .ordProcSeq(String.valueOf(nextOrdProcSeq))  // 동적으로 계산된 처리순번
                .clmNo(data.getClmNo())
                .prodNo(originalDetail.getProdNo())
                .prodNm(originalDetail.getProdNm())
                .ordQty(cancelProduct.getCancelQty())
                .cancelQty(0)
                .returnQty(0)
                .ordUprc(originalDetail.getOrdUprc())
                .ordAmt(originalDetail.getOrdUprc().multiply(BigDecimal.valueOf(cancelProduct.getCancelQty())))
                .dcAmt(BigDecimal.ZERO)
                .dlvyFee(BigDecimal.ZERO)
                .payAmt(originalDetail.getOrdUprc().multiply(BigDecimal.valueOf(cancelProduct.getCancelQty())))
                .ordDtlGbCd(ORD001.CANCEL.getCode())
                .ordDtlStatCd(ORD002.CANCEL_COMPLETE.getCode())
                .sysRegId(String.valueOf(data.getMbrNo()))
                .sysModId(String.valueOf(data.getMbrNo()))
                .build();

            int inserted = claimRepository.insertClaimOrderDetail(claimDetail);
            if (inserted == 0) {
                throw new ApiException(ErrorCode.INTERNAL_SERVER_ERROR,
                    "클레임 주문 상세 등록 실패");
            }

            data.addClaimOrderDetail(claimDetail);
        }

        log.debug("클레임 주문 상세 데이터 생성 완료: clmNo={}", data.getClmNo());
    }

    /**
     * 결제 환불 처리
     */
    public void processRefundPayments(ClaimProcessingData data) {
        log.debug("결제 환불 처리 시작: clmNo={}", data.getClmNo());

        BigDecimal remainingRefund = data.getTotalRefundAmt();

        // 1. 카드 환불 우선 처리
        for (PaymentBase originalPayment : data.getOriginalPayments()) {
            if (!"10".equals(originalPayment.getPayMthCd())) continue;  // 카드만
            if (remainingRefund.compareTo(BigDecimal.ZERO) <= 0) break;

            BigDecimal refundableAmt = originalPayment.getRfdPsbAmt();
            if (refundableAmt.compareTo(BigDecimal.ZERO) <= 0) continue;

            BigDecimal refundAmt = remainingRefund.min(refundableAmt);

            // 원결제 환불가능금액 차감
            paymentRepository.updateRefundableAmount(originalPayment.getPayNo(), refundAmt);

            // 클레임 환불 결제 데이터 생성
            PaymentBase refundPayment = PaymentBase.builder()
                .ordNo(data.getOrdNo())
                .clmNo(data.getClmNo())
                .ordDtlGbCd(ORD001.CANCEL.getCode())
                .payMthCd(originalPayment.getPayMthCd())
                .payAmt(refundAmt)
                .payStatCd(PAY003.REFUND_COMPLETE.getCode())
                .rfdPsbAmt(BigDecimal.ZERO)
                .sysRegId(String.valueOf(data.getMbrNo()))
                .sysModId(String.valueOf(data.getMbrNo()))
                .build();

            paymentRepository.insertPaymentBase(refundPayment);
            data.addRefundPayment(refundPayment);

            remainingRefund = remainingRefund.subtract(refundAmt);
        }

        // 2. 적립금 환불
        for (PaymentBase originalPayment : data.getOriginalPayments()) {
            if (!"30".equals(originalPayment.getPayMthCd())) continue;  // 적립금만
            if (remainingRefund.compareTo(BigDecimal.ZERO) <= 0) break;

            BigDecimal refundableAmt = originalPayment.getRfdPsbAmt();
            if (refundableAmt.compareTo(BigDecimal.ZERO) <= 0) continue;

            BigDecimal refundAmt = remainingRefund.min(refundableAmt);

            // 원결제 환불가능금액 차감
            paymentRepository.updateRefundableAmount(originalPayment.getPayNo(), refundAmt);

            // 클레임 환불 결제 데이터 생성
            PaymentBase refundPayment = PaymentBase.builder()
                .ordNo(data.getOrdNo())
                .clmNo(data.getClmNo())
                .ordDtlGbCd(ORD001.CANCEL.getCode())
                .payMthCd(originalPayment.getPayMthCd())
                .payAmt(refundAmt)
                .payStatCd(PAY003.REFUND_COMPLETE.getCode())
                .rfdPsbAmt(BigDecimal.ZERO)
                .sysRegId(String.valueOf(data.getMbrNo()))
                .sysModId(String.valueOf(data.getMbrNo()))
                .build();

            paymentRepository.insertPaymentBase(refundPayment);
            data.addRefundPayment(refundPayment);

            remainingRefund = remainingRefund.subtract(refundAmt);
        }

        log.debug("결제 환불 처리 완료: clmNo={}", data.getClmNo());
    }

    /**
     * 재고 복구
     */
    public void restoreStock(ClaimProcessingData data) {
        log.debug("재고 복구 시작: clmNo={}", data.getClmNo());

        for (OrderDetail claimDetail : data.getClaimOrderDetails()) {
            int restored = productRepository.increaseStock(claimDetail.getProdNo(), claimDetail.getOrdQty());
            if (restored == 0) {
                throw new ApiException(ErrorCode.INTERNAL_SERVER_ERROR,
                    "재고 복구 실패: " + claimDetail.getProdNm());
            }
            log.debug("재고 복구 완료: prodNo={}, qty={}", claimDetail.getProdNo(), claimDetail.getOrdQty());
        }

        log.debug("재고 복구 완료: clmNo={}", data.getClmNo());
    }
}
