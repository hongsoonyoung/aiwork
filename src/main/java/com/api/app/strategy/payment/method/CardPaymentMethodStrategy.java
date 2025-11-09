package com.api.app.strategy.payment.method;

import com.api.app.dto.processing.order.OrderProcessingData;
import com.api.app.dto.request.order.PaymentMethodRequest;
import com.api.app.entity.payment.PaymentBase;
import com.api.app.entity.payment.PgTransaction;
import com.api.app.enums.ORD001;
import com.api.app.enums.PAY002;
import com.api.app.enums.PAY003;
import com.api.app.enums.PAY006;
import com.api.app.repository.payment.PaymentRepository;
import com.api.app.strategy.payment.pg.PgPaymentStrategy;
import com.api.app.strategy.payment.pg.PgPaymentStrategyFactory;
import com.api.app.common.exception.ApiException;
import com.api.app.common.exception.ErrorCode;
import com.api.app.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * 카드 결제수단 전략
 * PG사 전략을 내부적으로 사용합니다.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class CardPaymentMethodStrategy implements PaymentMethodStrategy {

    private final PgPaymentStrategyFactory pgStrategyFactory;
    private final PaymentRepository paymentRepository;

    @Override
    public String getPaymentMethodCode() {
        return PAY002.CREDIT_CARD.getCode();
    }

    @Override
    public void createPaymentData(OrderProcessingData data, PaymentMethodRequest paymentRequest) {
        log.info("카드 결제 데이터 생성 시작: ordNo={}, amount={}", data.getOrdNo(), paymentRequest.getAmount());

        // PG 정보 검증
        String pgCd = paymentRequest.getPgCd();
        String paymentKey = paymentRequest.getPaymentKey();
        if (pgCd == null || pgCd.isEmpty() || paymentKey == null || paymentKey.isEmpty()) {
            throw new ApiException(ErrorCode.INVALID_INPUT_VALUE, "카드 결제 시 PG 정보는 필수입니다.");
        }

        // 카드 결제 정보 생성 (승인 전 상태)
        PaymentBase payment = PaymentBase.builder()
                .ordNo(data.getOrdNo())
                .clmNo(null)
                .ordDtlGbCd(ORD001.ORDER.getCode())
                .payMthCd(PAY002.CREDIT_CARD.getCode())
                .payAmt(paymentRequest.getAmount())
                .payStatCd(PAY003.PAYMENT_WAITING.getCode())  // 결제대기 상태
                .rfdPsbAmt(paymentRequest.getAmount())
                .sysRegId(SecurityUtil.getCurrentMemberNoAsString())
                .sysModId(SecurityUtil.getCurrentMemberNoAsString())
                .build();

        Long payNo = paymentRepository.insertPaymentBase(payment);
        payment.setPayNo(payNo);
        data.addPayment(payment);

        log.info("카드 결제 데이터 생성 완료: ordNo={}, payNo={}", data.getOrdNo(), payNo);
    }

    @Override
    public void approvePayment(OrderProcessingData data, PaymentMethodRequest paymentRequest) {
        log.info("카드 결제 승인 시작: ordNo={}, amount={}, pgCd={}",
            data.getOrdNo(), paymentRequest.getAmount(), paymentRequest.getPgCd());

        // 1. 결제 정보 조회
        PaymentBase payment = data.getPayments().stream()
                .filter(p -> PAY002.CREDIT_CARD.getCode().equals(p.getPayMthCd()))
                .findFirst()
                .orElseThrow(() -> new ApiException(ErrorCode.PAYMENT_NOT_FOUND, "결제 정보를 찾을 수 없습니다."));

        // 2. PG 전략 선택 및 승인 처리
        PgPaymentStrategy pgStrategy = pgStrategyFactory.getStrategy(paymentRequest.getPgCd());
        String pgTrxId = pgStrategy.approvePayment(
            data.getOrdNo(),
            paymentRequest.getPaymentKey(),
            paymentRequest.getAmount().toString()
        );

        // 3. 결제 상태 업데이트
        paymentRepository.updatePaymentStatus(payment.getPayNo(), PAY003.PAYMENT_COMPLETE.getCode(), SecurityUtil.getCurrentMemberNo());

        // 4. PG 거래 정보 생성
        PgTransaction pgTrx = PgTransaction.builder()
                .pgTrxId(pgTrxId)
                .payNo(payment.getPayNo())
                .pgCd(paymentRequest.getPgCd())
                .pgTrxAmt(paymentRequest.getAmount())
                .pgAprvNo(pgStrategy.getApprovalNo())
                .pgStatCd(PAY006.APPROVAL_COMPLETE.getCode())
                .sysRegId(SecurityUtil.getCurrentMemberNoAsString())
                .sysModId(SecurityUtil.getCurrentMemberNoAsString())
                .build();

        paymentRepository.insertPgTransaction(pgTrx);

        // 5. 망취소를 위해 PG 정보 저장
        data.addPgInfo(pgTrxId, paymentRequest.getPgCd());

        log.info("카드 결제 승인 완료: ordNo={}, payNo={}, pgTrxId={}",
            data.getOrdNo(), payment.getPayNo(), pgTrxId);
    }

    @Override
    public void cancelPayment(Long payNo, String cancelAmount, String cancelReason) {
        log.info("카드 결제 취소 시작: payNo={}, amount={}", payNo, cancelAmount);

        // 1. 결제 정보 조회
        PaymentBase payment = paymentRepository.selectPaymentBase(payNo);
        if (payment == null) {
            throw new ApiException(ErrorCode.PAYMENT_NOT_FOUND, "결제 정보를 찾을 수 없습니다.");
        }

        // 2. PG 거래 정보 조회
        // TODO: payment에서 pgTrxId 조회 후 PgTransaction 조회
        // PgTransaction pgTrx = paymentRepository.selectPgTransactionByPayNo(payNo);

        // 3. PG 전략 선택 및 취소 처리
        // PgPaymentStrategy pgStrategy = pgStrategyFactory.getStrategy(pgTrx.getPgCd());
        // pgStrategy.cancelPayment(pgTrx.getPgTrxId(), cancelAmount, cancelReason);

        // 4. 결제 상태 업데이트
        // paymentRepository.updatePaymentStatus(payNo, PAY003.REFUND_COMPLETE.getCode());

        log.info("카드 결제 취소 완료: payNo={}", payNo);
    }
}
