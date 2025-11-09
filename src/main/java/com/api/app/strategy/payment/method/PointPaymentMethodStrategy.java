package com.api.app.strategy.payment.method;

import com.api.app.dto.processing.order.OrderProcessingData;
import com.api.app.dto.request.order.PaymentMethodRequest;
import com.api.app.entity.payment.PaymentBase;
import com.api.app.enums.ORD001;
import com.api.app.enums.PAY002;
import com.api.app.enums.PAY003;
import com.api.app.repository.payment.PaymentRepository;
import com.api.app.repository.member.MemberRepository;
import com.api.app.common.exception.ApiException;
import com.api.app.common.exception.ErrorCode;
import com.api.app.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * 적립금 결제수단 전략
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class PointPaymentMethodStrategy implements PaymentMethodStrategy {

    private final MemberRepository memberRepository;
    private final PaymentRepository paymentRepository;

    @Override
    public String getPaymentMethodCode() {
        return PAY002.POINT.getCode();
    }

    @Override
    public void createPaymentData(OrderProcessingData data, PaymentMethodRequest paymentRequest) {
        log.info("적립금 결제 데이터 생성 시작: ordNo={}, amount={}", data.getOrdNo(), paymentRequest.getAmount());

        // 적립금 결제 정보 생성 (승인 전 상태)
        PaymentBase payment = PaymentBase.builder()
                .ordNo(data.getOrdNo())
                .clmNo(null)
                .ordDtlGbCd(ORD001.ORDER.getCode())
                .payMthCd(PAY002.POINT.getCode())
                .payAmt(paymentRequest.getAmount())
                .payStatCd(PAY003.PAYMENT_WAITING.getCode())  // 결제대기 상태
                .rfdPsbAmt(paymentRequest.getAmount())
                .sysRegId(SecurityUtil.getCurrentMemberNoAsString())
                .sysModId(SecurityUtil.getCurrentMemberNoAsString())
                .build();

        Long payNo = paymentRepository.insertPaymentBase(payment);
        payment.setPayNo(payNo);
        data.addPayment(payment);

        log.info("적립금 결제 데이터 생성 완료: ordNo={}, payNo={}", data.getOrdNo(), payNo);
    }

    @Override
    public void approvePayment(OrderProcessingData data, PaymentMethodRequest paymentRequest) {
        log.info("적립금 결제 승인 시작: ordNo={}, amount={}", data.getOrdNo(), paymentRequest.getAmount());

        Long mbrNo = data.getMbrNo();
        BigDecimal useAmt = paymentRequest.getAmount();

        // 1. 결제 정보 조회
        PaymentBase payment = data.getPayments().stream()
                .filter(p -> PAY002.POINT.getCode().equals(p.getPayMthCd()))
                .findFirst()
                .orElseThrow(() -> new ApiException(ErrorCode.PAYMENT_NOT_FOUND, "결제 정보를 찾을 수 없습니다."));

        // 2. 적립금 보유 확인
        BigDecimal availPoint = memberRepository.selectMemberPoint(mbrNo);
        if (availPoint.compareTo(useAmt) < 0) {
            throw new ApiException(ErrorCode.INSUFFICIENT_POINT,
                String.format("적립금이 부족합니다. (보유: %s, 사용요청: %s)", availPoint, useAmt));
        }

        // 3. 적립금 차감
        int updated = memberRepository.updateMemberPointUse(mbrNo, useAmt);
        if (updated == 0) {
            throw new ApiException(ErrorCode.INTERNAL_SERVER_ERROR, "적립금 사용 처리 실패");
        }

        // 4. 적립금 사용 이력 생성
        memberRepository.insertPointHistory(
            mbrNo,
            useAmt.negate(),
            "주문 적립금 사용",
            data.getOrdNo(),
            SecurityUtil.getCurrentMemberNoAsString()
        );

        // 5. 결제 상태 업데이트
        paymentRepository.updatePaymentStatus(payment.getPayNo(), PAY003.PAYMENT_COMPLETE.getCode(), SecurityUtil.getCurrentMemberNo());

        log.info("적립금 결제 승인 완료: ordNo={}, payNo={}", data.getOrdNo(), payment.getPayNo());
    }

    @Override
    public void cancelPayment(Long payNo, String cancelAmount, String cancelReason) {
        log.info("적립금 환불 처리 시작: payNo={}, amount={}", payNo, cancelAmount);

        // 1. 결제 정보 조회
        PaymentBase payment = paymentRepository.selectPaymentBase(payNo);
        if (payment == null) {
            throw new ApiException(ErrorCode.PAYMENT_NOT_FOUND, "결제 정보를 찾을 수 없습니다.");
        }

        // 2. 회원번호 조회 (ordNo를 통해)
        // TODO: orderRepository.selectOrderBase(payment.getOrdNo()).getMbrNo()
        Long mbrNo = SecurityUtil.getCurrentMemberNo();

        // 3. 적립금 복원
        BigDecimal refundAmt = new BigDecimal(cancelAmount);
        memberRepository.updateMemberPointRefund(mbrNo, refundAmt);

        // 4. 적립금 환불 이력 생성
        memberRepository.insertPointHistory(
            mbrNo,
            refundAmt,
            "주문 취소로 인한 적립금 환불",
            payment.getOrdNo(),
            SecurityUtil.getCurrentMemberNoAsString()
        );

        // 5. 결제 상태 업데이트
        // paymentRepository.updatePaymentStatus(payNo, PAY003.REFUND_COMPLETE.getCode());

        log.info("적립금 환불 처리 완료: payNo={}", payNo);
    }
}
