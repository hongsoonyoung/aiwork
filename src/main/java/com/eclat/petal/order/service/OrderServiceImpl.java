package com.eclat.petal.order.service;

import com.eclat.petal.cart.dto.CartResponse;
import com.eclat.petal.cart.mapper.CartMapper;
import com.eclat.petal.common.exception.ApiException;
import com.eclat.petal.common.exception.ErrorCode;
import com.eclat.petal.member.mapper.MemberMapper;
import com.eclat.petal.order.dto.OrderCreateRequest;
import com.eclat.petal.order.dto.OrderCreateResponse;
import com.eclat.petal.order.dto.OrderDetailResponse;
import com.eclat.petal.order.mapper.OrderMapper;
import com.eclat.petal.order.mapper.OrderTrxMapper;
import com.eclat.petal.payment.mapper.PaymentTrxMapper;
import com.eclat.petal.product.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 주문 생성 Service
 * @author Claude
 * @version 1.0
 * @since 2025-10-28
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final CartMapper cartMapper;
    private final MemberMapper memberMapper;
    private final OrderMapper orderMapper;
    private final OrderTrxMapper orderTrxMapper;
    private final PaymentTrxMapper paymentTrxMapper;
    private final ProductMapper productMapper;

    @Override
    public String generateOrderNo() {
        String ordNo = orderTrxMapper.generateOrderNo();
        log.info("주문번호 생성 완료: {}", ordNo);
        return ordNo;
    }

    @Override
    @Transactional
    public OrderCreateResponse createOrder(Long mbrNo, OrderCreateRequest request) {
        log.debug("주문 생성 시작: mbrNo={}, cartNos={}", mbrNo, request.getCartNos());

        // 1. 장바구니 상품 조회
        List<CartResponse> cartList = cartMapper.selectCartList(mbrNo);
        List<CartResponse> orderProducts = cartList.stream()
                .filter(cart -> request.getCartNos().contains(cart.getCartNo()))
                .toList();

        if (orderProducts.isEmpty()) {
            throw new ApiException(ErrorCode.CART_NOT_FOUND);
        }

        // 2. 금액 계산
        BigDecimal totOrdAmt = orderProducts.stream()
                .map(CartResponse::getTotalProdAmt)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totDcAmt = orderProducts.stream()
                .map(cart -> cart.getTotalDcAmt() != null ? cart.getTotalDcAmt() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totDlvyFee = orderProducts.stream()
                .map(CartResponse::getDlvyFee)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal finalPayAmt = totOrdAmt.subtract(totDcAmt).add(totDlvyFee);

        // 적립금 사용 금액 차감
        BigDecimal usePointAmt = request.getUsePointAmt() != null ? request.getUsePointAmt() : BigDecimal.ZERO;
        if (usePointAmt.compareTo(BigDecimal.ZERO) > 0) {
            // 적립금 보유 확인
            Map<String, Object> point = memberMapper.selectMemberPoint(mbrNo);
             BigDecimal availPoint = new BigDecimal(point.get("availPointAmt").toString());
            if (availPoint.compareTo(usePointAmt) < 0) {
                throw new ApiException(ErrorCode.INSUFFICIENT_POINT);
            }
            finalPayAmt = finalPayAmt.subtract(usePointAmt);
        }

        // 3. 주문번호 생성
        String ordNo = orderTrxMapper.generateOrderNo();

        // 4. 주문 기본 정보 등록
        Map<String, Object> orderBase = new HashMap<>();
        orderBase.put("ordNo", ordNo);
        orderBase.put("mbrNo", mbrNo);
        orderBase.put("ordStatCd", "10"); // 주문 완료
        orderBase.put("totOrdAmt", totOrdAmt);
        orderBase.put("totDcAmt", totDcAmt);
        orderBase.put("totDlvyFee", totDlvyFee);
        orderBase.put("finalPayAmt", finalPayAmt);
        orderBase.put("regId", String.valueOf(mbrNo));

        int insertedBase = orderTrxMapper.insertOrderBase(orderBase);
        if (insertedBase == 0) {
            throw new ApiException(ErrorCode.INTERNAL_SERVER_ERROR, "주문 기본 정보 등록 실패");
        }

        // 5. 주문 상세 정보 등록 및 재고 차감 (상품별)
        int ordDtlSeq = 1;
        int ordGoodsSeq = 1;
        for (CartResponse cart : orderProducts) {
            // 재고 체크
            Integer availableStock = productMapper.selectProductStock(cart.getProdNo());
            if (availableStock == null || availableStock < cart.getCartQty()) {
                log.error("재고 부족으로 주문 실패: prodNo={}, 주문수량={}, 가용재고={}",
                    cart.getProdNo(), cart.getCartQty(), availableStock);
                throw new ApiException(ErrorCode.OUT_OF_STOCK);
            }

            Map<String, Object> orderDetail = new HashMap<>();
            orderDetail.put("ordNo", ordNo);
            orderDetail.put("ordDtlSeq", ordDtlSeq++);
            orderDetail.put("ordGoodsSeq", String.valueOf(ordGoodsSeq++));
            orderDetail.put("ordProcSeq", "1");
            orderDetail.put("prodNo", cart.getProdNo());
            orderDetail.put("prodNm", cart.getProdNm());
            orderDetail.put("ordQty", cart.getCartQty());
            orderDetail.put("ordUprc", cart.getSalePrc());
            orderDetail.put("ordAmt", cart.getTotalProdAmt());
            orderDetail.put("dcAmt", cart.getTotalDcAmt() != null ? cart.getTotalDcAmt() : BigDecimal.ZERO);
            orderDetail.put("dlvyFee", cart.getDlvyFee());
            orderDetail.put("payAmt", cart.getTotalProdAmt().subtract(cart.getTotalDcAmt() != null ? cart.getTotalDcAmt() : BigDecimal.ZERO));
            orderDetail.put("ordDtlStatCd", "10");
            orderDetail.put("ordDtlGbCd", "10");// 주문 완료
            orderDetail.put("regId", String.valueOf(mbrNo));

            int insertedDetail = orderTrxMapper.insertOrderDetail(orderDetail);
            if (insertedDetail == 0) {
                throw new ApiException(ErrorCode.INTERNAL_SERVER_ERROR, "주문 상세 정보 등록 실패");
            }

            // 재고 차감
            int decreasedStock = orderTrxMapper.decreaseProductStock(cart.getProdNo(), cart.getCartQty());
            if (decreasedStock == 0) {
                log.error("재고 차감 실패 (동시성 문제 가능성): prodNo={}, 수량={}", cart.getProdNo(), cart.getCartQty());
                throw new ApiException(ErrorCode.OUT_OF_STOCK);
            }
            log.debug("재고 차감 완료: prodNo={}, 차감수량={}", cart.getProdNo(), cart.getCartQty());
        }

        // 6. 주문 배송지 정보 등록
        Map<String, Object> orderDelivery = new HashMap<>();
        orderDelivery.put("ordNo", ordNo);
        orderDelivery.put("dlvySeq", 1);
        orderDelivery.put("rcvrNm", request.getRcvrNm());
        orderDelivery.put("rcvrTelNo", request.getRcvrTelNo());
        orderDelivery.put("dlvyAddr", request.getDlvyAddr());
        orderDelivery.put("dlvyAddrDtl", request.getDlvyAddrDtl());
        orderDelivery.put("dlvyZipCd", request.getDlvyZipCd());
        orderDelivery.put("dlvyMsg", null);
        orderDelivery.put("regId", String.valueOf(mbrNo));

        int insertedDelivery = orderTrxMapper.insertOrderDelivery(orderDelivery);
        if (insertedDelivery == 0) {
            throw new ApiException(ErrorCode.INTERNAL_SERVER_ERROR, "배송지 정보 등록 실패");
        }

        // 7. 적립금 사용 처리
        if (usePointAmt.compareTo(BigDecimal.ZERO) > 0) {
            int updatedPoint = orderTrxMapper.updateMemberPointUse(mbrNo, usePointAmt);
            if (updatedPoint == 0) {
                throw new ApiException(ErrorCode.INTERNAL_SERVER_ERROR, "적립금 사용 처리 실패");
            }

            // 적립금 사용 이력 등록
            Map<String, Object> pointHistory = new HashMap<>();
            pointHistory.put("mbrNo", mbrNo);
            pointHistory.put("pointGbCd", "20"); // 사용
            pointHistory.put("pointAmt", usePointAmt.negate()); // 음수로 저장
            pointHistory.put("pointRsn", "주문 적립금 사용");
            pointHistory.put("ordNo", ordNo);
            pointHistory.put("regId", String.valueOf(mbrNo));

            orderTrxMapper.insertMemberPointHistory(pointHistory);
        }

        // 8. 결제 정보 등록 (카드 결제 금액이 있는 경우)
        BigDecimal cardPayAmt = request.getCardPayAmt() != null ? request.getCardPayAmt() : BigDecimal.ZERO;
        if (cardPayAmt.compareTo(BigDecimal.ZERO) > 0) {
            Map<String, Object> payment = new HashMap<>();
            payment.put("ordNo", ordNo);
            payment.put("claimNo", null);
            payment.put("ordDtlGbCd", "10"); // 주문
            payment.put("payMthCd", "10"); // 신용카드
            payment.put("payAmt", cardPayAmt);
            payment.put("payStatCd", "10"); // 결제 완료
            payment.put("regId", String.valueOf(mbrNo));

            paymentTrxMapper.insertPaymentBase(payment);

            // PG 거래 정보는 실제 PG 연동 후 등록 (현재는 생략)
        }

        // 적립금 전액 결제인 경우에도 결제 정보 등록
        if (usePointAmt.compareTo(BigDecimal.ZERO) > 0) {
            Map<String, Object> payment = new HashMap<>();
            payment.put("ordNo", ordNo);
            payment.put("claimNo", null);
            payment.put("ordDtlGbCd", "10"); // 주문
            payment.put("payMthCd", "30"); // 적립금
            payment.put("payAmt", usePointAmt);
            payment.put("payStatCd", "10"); // 결제 완료
            payment.put("regId", String.valueOf(mbrNo));

            paymentTrxMapper.insertPaymentBase(payment);
        }

        // 9. 장바구니 주문 완료 처리
        for (Long cartNo : request.getCartNos()) {
            orderTrxMapper.updateCartOrdered(cartNo);
        }

        log.info("주문 생성 완료: ordNo={}, finalPayAmt={}", ordNo, finalPayAmt);

        return OrderCreateResponse.builder()
                .ordNo(ordNo)
                .finalPayAmt(finalPayAmt)
                .ordStatCd("10")
                .ordStatNm("주문완료")
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDetailResponse getOrderDetail(String ordNo, Long mbrNo) {
        log.debug("주문 상세 조회 시작: ordNo={}, mbrNo={}", ordNo, mbrNo);

        // 1. 주문 기본 정보 + 배송지 정보 조회
        OrderDetailResponse orderDetail = orderMapper.selectOrderDetail(ordNo, mbrNo);
        if (orderDetail == null) {
            throw new ApiException(ErrorCode.ORDER_NOT_FOUND);
        }

        // 2. 주문 상품 목록 조회
        List<OrderDetailResponse.OrderProductInfo> products = orderMapper.selectOrderProducts(ordNo);

        // 3. 결제 정보 목록 조회 (복수 결제 지원: 카드 + 적립금)
        List<Map<String, Object>> paymentMaps = orderMapper.selectOrderPayments(ordNo);
        List<OrderDetailResponse.PaymentInfo> payments = paymentMaps.stream()
                .map(pm -> OrderDetailResponse.PaymentInfo.builder()
                        .payNo(pm.get("payNo") != null ? ((Number) pm.get("payNo")).longValue() : null)
                        .payMthdCd((String) pm.get("payMthCd"))
                        .payMthdNm((String) pm.get("payMthNm"))
                        .payAmt(pm.get("payAmt") != null ? new BigDecimal(pm.get("payAmt").toString()) : BigDecimal.ZERO)
                        .payStatCd((String) pm.get("payStatCd"))
                        .payStatNm((String) pm.get("payStatNm"))
                        .payDtm(pm.get("payDtm") != null ? java.time.LocalDateTime.parse(pm.get("payDtm").toString().replace(" ", "T")) : null)
                        .pgTrxId((String) pm.get("pgTrxId"))
                        .pgAprvNo((String) pm.get("pgAprvNo"))
                        .build())
                .toList();

        // 하위 호환성: 첫 번째 결제 정보를 단일 payment로 설정
        OrderDetailResponse.PaymentInfo payment = payments.isEmpty() ? null : payments.get(0);

        // 4. 응답 조합
        OrderDetailResponse response = OrderDetailResponse.builder()
                .ordNo(orderDetail.getOrdNo())
                .ordDtm(orderDetail.getOrdDtm())
                .ordStatCd(orderDetail.getOrdStatCd())
                .ordStatNm(orderDetail.getOrdStatNm())
                .totOrdAmt(orderDetail.getTotOrdAmt())
                .totDcAmt(orderDetail.getTotDcAmt())
                .totDlvyFee(orderDetail.getTotDlvyFee())
                .finalPayAmt(orderDetail.getFinalPayAmt())
                .rcvrNm(orderDetail.getRcvrNm())
                .rcvrTelNo(orderDetail.getRcvrTelNo())
                .dlvyAddr(orderDetail.getDlvyAddr())
                .dlvyAddrDtl(orderDetail.getDlvyAddrDtl())
                .dlvyZipCd(orderDetail.getDlvyZipCd())
                .dlvyMsg(orderDetail.getDlvyMsg())
                .products(products)
                .payments(payments)
                .payment(payment)
                .build();

        log.info("주문 상세 조회 완료: ordNo={}, finalPayAmt={}", ordNo, orderDetail.getFinalPayAmt());
        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getOrderList(Long mbrNo) {
        log.debug("주문 목록 조회 시작: mbrNo={}", mbrNo);

        List<Map<String, Object>> orderList = orderMapper.selectOrderList(mbrNo);

        log.info("주문 목록 조회 완료: mbrNo={}, 주문 건수={}", mbrNo, orderList.size());
        return orderList;
    }

    @Override
    @Transactional
    public OrderCreateResponse createOrderWithPgApproval(Long mbrNo, String ordNo, OrderCreateRequest request,
                                                          String pgPaymentKey, String pgApprovalNo, String pgTxId) {
        log.debug("PG 승인 후 주문 생성 시작: mbrNo={}, ordNo={}, cartNos={}", mbrNo, ordNo, request.getCartNos());

        // 1. 장바구니 상품 조회
        List<CartResponse> cartList = cartMapper.selectCartList(mbrNo);
        List<CartResponse> orderProducts = cartList.stream()
                .filter(cart -> request.getCartNos().contains(cart.getCartNo()))
                .toList();

        if (orderProducts.isEmpty()) {
            throw new ApiException(ErrorCode.CART_NOT_FOUND);
        }

        // 2. 금액 계산
        BigDecimal totOrdAmt = orderProducts.stream()
                .map(CartResponse::getTotalProdAmt)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totDcAmt = orderProducts.stream()
                .map(cart -> cart.getTotalDcAmt() != null ? cart.getTotalDcAmt() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totDlvyFee = orderProducts.stream()
                .map(CartResponse::getDlvyFee)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal finalPayAmt = totOrdAmt.subtract(totDcAmt).add(totDlvyFee);

        // 적립금 사용 금액 차감
        BigDecimal usePointAmt = request.getUsePointAmt() != null ? request.getUsePointAmt() : BigDecimal.ZERO;
        if (usePointAmt.compareTo(BigDecimal.ZERO) > 0) {
            // 적립금 보유 확인
            Map<String, Object> point = memberMapper.selectMemberPoint(mbrNo);
            BigDecimal availPoint = new BigDecimal(point.get("availPointAmt").toString());
            if (availPoint.compareTo(usePointAmt) < 0) {
                throw new ApiException(ErrorCode.INSUFFICIENT_POINT);
            }
            finalPayAmt = finalPayAmt.subtract(usePointAmt);
        }

        // 3. 주문 기본 정보 등록 (주문번호는 파라미터로 받은 것 사용)
        Map<String, Object> orderBase = new HashMap<>();
        orderBase.put("ordNo", ordNo);
        orderBase.put("mbrNo", mbrNo);
        orderBase.put("ordStatCd", "10"); // 주문 완료
        orderBase.put("totOrdAmt", totOrdAmt);
        orderBase.put("totDcAmt", totDcAmt);
        orderBase.put("totDlvyFee", totDlvyFee);
        orderBase.put("finalPayAmt", finalPayAmt);
        orderBase.put("regId", String.valueOf(mbrNo));

        int insertedBase = orderTrxMapper.insertOrderBase(orderBase);
        if (insertedBase == 0) {
            throw new ApiException(ErrorCode.INTERNAL_SERVER_ERROR, "주문 기본 정보 등록 실패");
        }

        // 4. 주문 상세 정보 등록 및 재고 차감 (상품별)
        int ordDtlSeq = 1;
        int ordGoodsSeq = 1;
        for (CartResponse cart : orderProducts) {
            // 재고 체크
            Integer availableStock = productMapper.selectProductStock(cart.getProdNo());
            if (availableStock == null || availableStock < cart.getCartQty()) {
                log.error("재고 부족으로 주문 실패: prodNo={}, 주문수량={}, 가용재고={}",
                    cart.getProdNo(), cart.getCartQty(), availableStock);
                throw new ApiException(ErrorCode.OUT_OF_STOCK);
            }

            Map<String, Object> orderDetail = new HashMap<>();
            orderDetail.put("ordNo", ordNo);
            orderDetail.put("ordDtlSeq", ordDtlSeq++);
            orderDetail.put("ordGoodsSeq", String.valueOf(ordGoodsSeq++));
            orderDetail.put("ordProcSeq", "1");
            orderDetail.put("prodNo", cart.getProdNo());
            orderDetail.put("prodNm", cart.getProdNm());
            orderDetail.put("ordQty", cart.getCartQty());
            orderDetail.put("ordUprc", cart.getSalePrc());
            orderDetail.put("ordAmt", cart.getTotalProdAmt());
            orderDetail.put("dcAmt", cart.getTotalDcAmt() != null ? cart.getTotalDcAmt() : BigDecimal.ZERO);
            orderDetail.put("dlvyFee", cart.getDlvyFee());
            orderDetail.put("payAmt", cart.getTotalProdAmt().subtract(cart.getTotalDcAmt() != null ? cart.getTotalDcAmt() : BigDecimal.ZERO));
            orderDetail.put("ordDtlGbCd", "10");
            orderDetail.put("ordDtlStatCd", "10"); // 주문 완료
            orderDetail.put("regId", String.valueOf(mbrNo));

            int insertedDetail = orderTrxMapper.insertOrderDetail(orderDetail);
            if (insertedDetail == 0) {
                throw new ApiException(ErrorCode.INTERNAL_SERVER_ERROR, "주문 상세 정보 등록 실패");
            }

            // 재고 차감
            int decreasedStock = orderTrxMapper.decreaseProductStock(cart.getProdNo(), cart.getCartQty());
            if (decreasedStock == 0) {
                log.error("재고 차감 실패 (동시성 문제 가능성): prodNo={}, 수량={}", cart.getProdNo(), cart.getCartQty());
                throw new ApiException(ErrorCode.OUT_OF_STOCK);
            }
            log.debug("재고 차감 완료: prodNo={}, 차감수량={}", cart.getProdNo(), cart.getCartQty());
        }

        // 5. 주문 배송지 정보 등록
        Map<String, Object> orderDelivery = new HashMap<>();
        orderDelivery.put("ordNo", ordNo);
        orderDelivery.put("dlvySeq", 1);
        orderDelivery.put("rcvrNm", request.getRcvrNm());
        orderDelivery.put("rcvrTelNo", request.getRcvrTelNo());
        orderDelivery.put("dlvyAddr", request.getDlvyAddr());
        orderDelivery.put("dlvyAddrDtl", request.getDlvyAddrDtl());
        orderDelivery.put("dlvyZipCd", request.getDlvyZipCd());
        orderDelivery.put("dlvyMsg", null);
        orderDelivery.put("regId", String.valueOf(mbrNo));

        int insertedDelivery = orderTrxMapper.insertOrderDelivery(orderDelivery);
        if (insertedDelivery == 0) {
            throw new ApiException(ErrorCode.INTERNAL_SERVER_ERROR, "배송지 정보 등록 실패");
        }

        // 6. 적립금 사용 처리
        if (usePointAmt.compareTo(BigDecimal.ZERO) > 0) {
            int updatedPoint = orderTrxMapper.updateMemberPointUse(mbrNo, usePointAmt);
            if (updatedPoint == 0) {
                throw new ApiException(ErrorCode.INTERNAL_SERVER_ERROR, "적립금 사용 처리 실패");
            }

            // 적립금 사용 이력 등록
            Map<String, Object> pointHistory = new HashMap<>();
            pointHistory.put("mbrNo", mbrNo);
            pointHistory.put("pointGbCd", "20"); // 사용
            pointHistory.put("pointAmt", usePointAmt.negate()); // 음수로 저장
            pointHistory.put("pointRsn", "주문 적립금 사용");
            pointHistory.put("ordNo", ordNo);
            pointHistory.put("regId", String.valueOf(mbrNo));

            orderTrxMapper.insertMemberPointHistory(pointHistory);
        }

        // 7. 결제 정보 등록 (카드 결제)
        BigDecimal cardPayAmt = request.getCardPayAmt() != null ? request.getCardPayAmt() : BigDecimal.ZERO;
        if (cardPayAmt.compareTo(BigDecimal.ZERO) > 0) {
            Map<String, Object> payment = new HashMap<>();
            payment.put("ordNo", ordNo);
            payment.put("clmNo", null);
            payment.put("ordDtlGbCd", "10"); // 주문
            payment.put("payMthCd", "10"); // 신용카드
            payment.put("payAmt", cardPayAmt);
            payment.put("payStatCd", "10"); // 결제 완료
            payment.put("regId", String.valueOf(mbrNo));

            paymentTrxMapper.insertPaymentBase(payment);

            // PG 거래 정보 등록
            Long payNo = (Long) payment.get("payNo");
            Map<String, Object> pgTxn = new HashMap<>();
            pgTxn.put("pgTrxId", pgTxId);
            pgTxn.put("payNo", payNo);
            pgTxn.put("pgCd", "10"); // 토스페이먼츠
            pgTxn.put("pgMrchId", null); // 가맹점 ID (추후 PG 정보에서 조회)
            pgTxn.put("pgTrxAmt", cardPayAmt);
            pgTxn.put("pgAprvNo", pgApprovalNo);
            pgTxn.put("pgStatCd", "10"); // 승인 완료
            pgTxn.put("pgReqDtm", null); // 요청 일시 (추후 보완 가능)
            pgTxn.put("pgResDtm", null); // 응답 일시 (추후 보완 가능)
            pgTxn.put("regId", String.valueOf(mbrNo));

            paymentTrxMapper.insertPgTransaction(pgTxn);
            log.debug("PG 거래 정보 등록 완료: payNo={}, pgTxId={}", payNo, pgTxId);
        }

        // 적립금 전액 결제인 경우에도 결제 정보 등록
        if (usePointAmt.compareTo(BigDecimal.ZERO) > 0) {
            Map<String, Object> payment = new HashMap<>();
            payment.put("ordNo", ordNo);
            payment.put("clmNo", null);
            payment.put("ordDtlGbCd", "10"); // 주문
            payment.put("payMthCd", "30"); // 적립금
            payment.put("payAmt", usePointAmt);
            payment.put("payStatCd", "10"); // 결제 완료
            payment.put("regId", String.valueOf(mbrNo));

            paymentTrxMapper.insertPaymentBase(payment);
        }

        // 8. 장바구니 주문 완료 처리
        for (Long cartNo : request.getCartNos()) {
            orderTrxMapper.updateCartOrdered(cartNo);
        }

        log.info("PG 승인 후 주문 생성 완료: ordNo={}, finalPayAmt={}, pgTxId={}", ordNo, finalPayAmt, pgTxId);

        return OrderCreateResponse.builder()
                .ordNo(ordNo)
                .finalPayAmt(finalPayAmt)
                .ordStatCd("10")
                .ordStatNm("주문완료")
                .build();
    }

    @Override
    @Transactional
    public String createClaim(Long mbrNo, String ordNo, String ordGoodsSeq, String ordProcSeq, Integer claimQty, String claimReason, String claimType) {
        log.debug("클레임 신청 시작: ordNo={}, ordGoodsSeq={}, ordProcSeq={}, claimType={}, mbrNo={}",
                 ordNo, ordGoodsSeq, ordProcSeq, claimType, mbrNo);

        // 1. 원주문 상세 조회 및 권한 검증
        Map<String, Object> params = new HashMap<>();
        params.put("ordNo", ordNo);
        params.put("ordGoodsSeq", ordGoodsSeq);
        params.put("ordProcSeq", ordProcSeq);
        params.put("mbrNo", mbrNo);

        Map<String, Object> originalOrder = orderMapper.selectOrderDetailItem(ordNo, ordGoodsSeq, ordProcSeq, mbrNo);
        if (originalOrder == null) {
            throw new ApiException(ErrorCode.ORDER_NOT_FOUND, "주문 내역을 찾을 수 없습니다.");
        }

        // 2. 클레임 가능 상태 검증
        String ordDtlStatCd = (String) originalOrder.get("ordDtlStatCd");
        if ("10".equals(claimType)) {
            // 취소: 주문완료, 상품준비중만 가능
            if (!"10".equals(ordDtlStatCd) && !"20".equals(ordDtlStatCd)) {
                throw new ApiException(ErrorCode.INVALID_PARAMETER, "취소 가능한 상태가 아닙니다.");
            }
        } else if ("20".equals(claimType)) {
            // 반품: 배송중, 배송완료만 가능
            if (!"30".equals(ordDtlStatCd) && !"40".equals(ordDtlStatCd)) {
                throw new ApiException(ErrorCode.INVALID_PARAMETER, "반품 가능한 상태가 아닙니다.");
            }
        }

        Integer ordQty = (Integer) originalOrder.get("ordQty");

        // 3. 클레임번호 생성
        String clmNo = orderTrxMapper.generateClaimNo();

        // 4. 원주문 레코드 업데이트 - cancel_qty 또는 return_qty 증가
        Map<String, Object> updateParams = new HashMap<>();
        updateParams.put("ordNo", ordNo);
        updateParams.put("ordGoodsSeq", ordGoodsSeq);
        updateParams.put("ordProcSeq", ordProcSeq);

        if ("10".equals(claimType)) {
            updateParams.put("cnclQty", claimQty);
            orderTrxMapper.updateOrderDetailCnclQty(updateParams);
        } else if ("20".equals(claimType)) {
            updateParams.put("rtnQty", claimQty);
            orderTrxMapper.updateOrderDetailRtnQty(updateParams);
        }

        // 5. 클레임 상세 데이터 생성 (ord_proc_seq 증가)
        Integer maxSeq = orderTrxMapper.selectMaxOrdDtlSeq(ordNo);
        Integer newOrdDtlSeq = (maxSeq != null ? maxSeq : 0) + 1;
        Integer newOrdProcSeq = Integer.parseInt(ordProcSeq) + 1;

        BigDecimal ordAmt = new BigDecimal(originalOrder.get("ordAmt").toString());
        BigDecimal dcAmt = originalOrder.get("dcAmt") != null ? new BigDecimal(originalOrder.get("dcAmt").toString()) : BigDecimal.ZERO;

        // 부분 클레임인 경우 금액 계산
        BigDecimal claimOrdAmt = ordAmt.divide(new BigDecimal(ordQty), 2, java.math.RoundingMode.HALF_UP).multiply(new BigDecimal(claimQty));
        BigDecimal claimDcAmt = dcAmt.divide(new BigDecimal(ordQty), 2, java.math.RoundingMode.HALF_UP).multiply(new BigDecimal(claimQty));
        BigDecimal claimPayAmt = claimOrdAmt.subtract(claimDcAmt);

        Map<String, Object> claimDetail = new HashMap<>();
        claimDetail.put("ordNo", ordNo);
        claimDetail.put("ordDtlSeq", newOrdDtlSeq);
        claimDetail.put("ordGoodsSeq", ordGoodsSeq);
        claimDetail.put("ordProcSeq", String.valueOf(newOrdProcSeq));
        claimDetail.put("prodNo", originalOrder.get("prodNo"));
        claimDetail.put("prodNm", originalOrder.get("prodNm"));
        claimDetail.put("ordQty", claimQty);
        claimDetail.put("ordUprc", originalOrder.get("ordUprc"));
        claimDetail.put("ordAmt", claimOrdAmt);
        claimDetail.put("dcAmt", claimDcAmt);
        claimDetail.put("dlvyFee", BigDecimal.ZERO);
        claimDetail.put("payAmt", claimPayAmt);
        claimDetail.put("cancelQty", 0);
        claimDetail.put("returnQty", 0);
        claimDetail.put("clmNo", clmNo);
        claimDetail.put("ordDtlGbCd", "20"); // 취소/반품은 모두 20 (클레임)
        claimDetail.put("ordDtlStatCd", "70"); // 취소완료: 70
        claimDetail.put("regId", String.valueOf(mbrNo));

        orderTrxMapper.insertOrderDetail(claimDetail);

        // 6. 환불 처리
        List<Map<String, Object>> payments = orderMapper.selectOrderPayments(ordNo);
        for (Map<String, Object> payment : payments) {
            String payMthCd = (String) payment.get("payMthCd");
            BigDecimal payAmt = new BigDecimal(payment.get("payAmt").toString());

            BigDecimal refundAmt = claimPayAmt.multiply(payAmt).divide(
                new BigDecimal(originalOrder.get("payAmt").toString()), 2, java.math.RoundingMode.HALF_UP
            );

            if ("30".equals(payMthCd)) {
                // 적립금 환불
                orderTrxMapper.updateMemberPointRefund(mbrNo, refundAmt);

                Map<String, Object> pointHistory = new HashMap<>();
                pointHistory.put("mbrNo", mbrNo);
                pointHistory.put("pointGbCd", "10");
                pointHistory.put("pointAmt", refundAmt);
                pointHistory.put("pointRsn", "주문 취소/반품 환불");
                pointHistory.put("ordNo", ordNo);
                pointHistory.put("regId", String.valueOf(mbrNo));
                orderTrxMapper.insertMemberPointHistory(pointHistory);

                Map<String, Object> refundPayment = new HashMap<>();
                refundPayment.put("ordNo", ordNo);
                refundPayment.put("clmNo", clmNo);
                refundPayment.put("ordDtlGbCd", claimType);
                refundPayment.put("payMthCd", payMthCd);
                refundPayment.put("payAmt", refundAmt.negate());
                refundPayment.put("payStatCd", "20");
                refundPayment.put("regId", String.valueOf(mbrNo));
                paymentTrxMapper.insertPaymentBase(refundPayment);
            } else if ("10".equals(payMthCd)) {
                // 카드 환불
                Map<String, Object> refundPayment = new HashMap<>();
                refundPayment.put("ordNo", ordNo);
                refundPayment.put("clmNo", clmNo);
                refundPayment.put("ordDtlGbCd", claimType);
                refundPayment.put("payMthCd", payMthCd);
                refundPayment.put("payAmt", refundAmt.negate());
                refundPayment.put("payStatCd", "20");
                refundPayment.put("regId", String.valueOf(mbrNo));
                paymentTrxMapper.insertPaymentBase(refundPayment);
            }
        }

        // 7. 재고 복원
        if ("10".equals(claimType) || "20".equals(claimType)) {
            Long prodNo = ((Number) originalOrder.get("prodNo")).longValue();
            orderTrxMapper.increaseProductStock(prodNo, claimQty);
            log.debug("재고 복원 완료: prodNo={}, 복원수량={}", prodNo, claimQty);
        }

        log.info("클레임 신청 완료: clmNo={}, ordNo={}, claimType={}", clmNo, ordNo, claimType);
        return clmNo;
    }
}
