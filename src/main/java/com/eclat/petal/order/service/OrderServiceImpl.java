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

        // 3. 클레임번호 생성
        String clmNo = orderTrxMapper.generateClaimNo();

        // 3. 클레임 대상 주문 상품 정보 조회 및 유효성 검사
        Map<String, Object> originalOrderItem = orderMapper.selectOrderDetailForClaim(ordNo, ordGoodsSeq, ordProcSeq);
        if (originalOrderItem == null) {
            throw new ApiException(ErrorCode.ORDER_NOT_FOUND, "클레임 대상 주문 상품을 찾을 수 없습니다.");
        }
        int originalOrdQty = Integer.parseInt(originalOrderItem.get("ordQty").toString());
        int originalCancelQty = originalOrderItem.get("cancelQty") != null ? Integer.parseInt(originalOrderItem.get("cancelQty").toString()) : 0;
        if (claimQty > (originalOrdQty - originalCancelQty)) {
            throw new ApiException(ErrorCode.INVALID_INPUT_VALUE, "취소 가능 수량을 초과했습니다.");
        }

        // 4. 클레임 금액 계산 (취소 상품 기준)
        BigDecimal ordAmt = new BigDecimal(originalOrderItem.get("ordAmt").toString());
        BigDecimal dcAmt = originalOrderItem.get("dcAmt") != null ? new BigDecimal(originalOrderItem.get("dcAmt").toString()) : BigDecimal.ZERO;
        BigDecimal unitPrice = (ordAmt.subtract(dcAmt)).divide(new BigDecimal(originalOrdQty), 2, java.math.RoundingMode.HALF_UP);
        BigDecimal totalRefundAmount = unitPrice.multiply(new BigDecimal(claimQty));

        log.info("클레임 생성 시작: clmNo={}, ordNo={}, ordGoodsSeq={}, claimQty={}, totalRefundAmount={}",
                clmNo, ordNo, ordGoodsSeq, claimQty, totalRefundAmount);

        /* =================================================================
         * 1. 클레임 주문 상세 데이터 관리
         * ================================================================= */

        // 1-1. (UPDATE) 원본 주문 상품의 취소 수량(cancel_qty) 업데이트
        Map<String, Object> updateCancelQtyParam = new HashMap<>();
        updateCancelQtyParam.put("ordNo", ordNo);
        updateCancelQtyParam.put("ordGoodsSeq", ordGoodsSeq);
        updateCancelQtyParam.put("ordProcSeq", ordProcSeq);
        updateCancelQtyParam.put("claimQty", claimQty);
        orderTrxMapper.updateOrderCancelQty(updateCancelQtyParam);
        log.debug("원본 주문 상품 취소 수량 업데이트 완료: ordGoodsSeq={}, 추가된 취소 수량={}", ordGoodsSeq, claimQty);

        // 1-2. (INSERT) 클레임에 대한 새로운 주문 상세 데이터 생성
        Map<String, Object> newClaimOrderDetail = new HashMap<>(originalOrderItem);
        Integer nextOrdProcSeq = orderTrxMapper.selectMaxOrdProcSeq(ordNo, ordGoodsSeq) + 1;
        newClaimOrderDetail.put("clmNo", clmNo);
        newClaimOrderDetail.put("ordProcSeq", String.valueOf(nextOrdProcSeq));
        newClaimOrderDetail.put("ordQty", claimQty); // 취소 수량을 주문 수량으로
        newClaimOrderDetail.put("cancelQty", 0);
        newClaimOrderDetail.put("ordDtlGbCd", claimType); // "10":취소, "20":반품
        newClaimOrderDetail.put("ordDtlStatCd", "70"); // 클레임완료
        newClaimOrderDetail.put("claimReason", claimReason);
        newClaimOrderDetail.put("regId", String.valueOf(mbrNo));
        orderTrxMapper.insertOrderDetail(newClaimOrderDetail);
        log.debug("신규 클레임 주문 상세 데이터 생성 완료: ordGoodsSeq={}, ordProcSeq={}", ordGoodsSeq, nextOrdProcSeq);


        /* =================================================================
         * 2. 클레임 결제 데이터 관리
         * ================================================================= */
        BigDecimal remainingRefundAmount = totalRefundAmount;
        if (remainingRefundAmount.compareTo(BigDecimal.ZERO) <= 0) {
            log.info("환불할 금액이 없어 결제 데이터 처리를 건너뜁니다.");
        } else {
            List<Map<String, Object>> originalPayments = orderMapper.selectOrderPaymentsForUpdate(ordNo);

            // 우선순위: 카드/현금 먼저, 그 다음 적립금
            originalPayments.sort((p1, p2) -> {
                String mthd1 = (String) p1.get("payMthdCd");
                String mthd2 = (String) p2.get("payMthdCd");
                if ("30".equals(mthd1)) return 1; // 적립금은 뒤로
                if ("30".equals(mthd2)) return -1;
                return 0;
            });

            for (Map<String, Object> payment : originalPayments) {
                if (remainingRefundAmount.compareTo(BigDecimal.ZERO) <= 0) break;

                BigDecimal rfdPsbAmt = payment.get("rfdPsbAmt") != null ? new BigDecimal(payment.get("rfdPsbAmt").toString()) : BigDecimal.ZERO;
                if (rfdPsbAmt.compareTo(BigDecimal.ZERO) <= 0) continue;

                String payMthdCd = (String) payment.get("payMthdCd");
                long payNo = Long.parseLong(payment.get("payNo").toString());

                // 실제 환불할 금액 = min(남은 환불 필요 금액, 현재 결제수단의 환불 가능 금액)
                BigDecimal actualRefundAmt = remainingRefundAmount.min(rfdPsbAmt);

                log.debug("결제수단 처리: payNo={}, payMthdCd={}, 환불가능액={}, 실제환불액={}", payNo, payMthdCd, rfdPsbAmt, actualRefundAmt);

                // 2-1. (UPDATE) 원본 결제 데이터의 환불 가능 금액(rfd_psb_amt) 차감
                Map<String, Object> updateRfdPsbAmtParam = new HashMap<>();
                updateRfdPsbAmtParam.put("payNo", payNo);
                updateRfdPsbAmtParam.put("refundAmt", actualRefundAmt);
                paymentTrxMapper.updatePaymentRfdPsbAmt(updateRfdPsbAmtParam);
                log.debug("원본 결제 환불가능액 업데이트 완료: payNo={}, 차감액={}", payNo, actualRefundAmt);

                // 2-2. (INSERT) 클레임에 대한 새로운 결제 데이터 생성
                Map<String, Object> newClaimPayment = new HashMap<>();
                newClaimPayment.put("ordNo", ordNo);
                newClaimPayment.put("clmNo", clmNo);
                newClaimPayment.put("ordDtlGbCd", claimType);
                newClaimPayment.put("payMthdCd", payMthdCd);
                newClaimPayment.put("payAmt", actualRefundAmt.negate()); // 환불이므로 음수
                newClaimPayment.put("payStatCd", "20"); // 환불완료
                newClaimPayment.put("rfdPsbAmt", BigDecimal.ZERO); // 클레임 결제는 환불 불가
                newClaimPayment.put("regId", String.valueOf(mbrNo));
                paymentTrxMapper.insertPaymentBase(newClaimPayment);
                log.debug("신규 클레임 결제 데이터 생성 완료: payMthdCd={}, 환불액={}", payMthdCd, actualRefundAmt);

                // 2-3. 결제 수단별 후처리 (PG 취소, 적립금 복원)
                if ("30".equals(payMthdCd)) { // 적립금
                    orderTrxMapper.updateMemberPointRefund(mbrNo, actualRefundAmt);
                    // ... (적립금 히스토리 생성 로직)
                    log.info("적립금 복원 처리 완료: mbrNo={}, amount={}", mbrNo, actualRefundAmt);
                } else { // 카드 등 PG 결제
                    // TODO: PG사 부분 취소 API 호출
                    // pgService.cancelPayment(payment.get("pgTrxId"), actualRefundAmt, "고객 취소 요청");
                    log.info("PG 부분 취소 API 호출 필요: trxId={}, amount={}", payment.get("pgTrxId"), actualRefundAmt);
                }

                // 남은 환불 필요 금액 차감
                remainingRefundAmount = remainingRefundAmount.subtract(actualRefundAmt);
            }
        }

        // 7. 재고 복원
        if ("10".equals(claimType) || "20".equals(claimType)) {
            Long prodNo = ((Number) originalOrderItem.get("prodNo")).longValue();
            orderTrxMapper.increaseProductStock(prodNo, claimQty);
            log.debug("재고 복원 완료: prodNo={}, 복원수량={}", prodNo, claimQty);
        }

        log.info("클레임 신청 완료: clmNo={}, ordNo={}, claimType={}", clmNo, ordNo, claimType);
        return clmNo;
    }
}

