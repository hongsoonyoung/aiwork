package com.eclat.petal.order.service;

import com.eclat.petal.cart.dto.CartResponse;
import com.eclat.petal.cart.mapper.CartMapper;
import com.eclat.petal.common.exception.ApiException;
import com.eclat.petal.common.exception.ErrorCode;
import com.eclat.petal.member.mapper.MemberMapper;
import com.eclat.petal.order.dto.OrderSheetResponse;
import com.eclat.petal.order.dto.PgSelectionResponse;
import com.eclat.petal.payment.dto.PgWeightResponse;
import com.eclat.petal.payment.mapper.PaymentMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * @author Claude
 * @version 1.0
 * @since 2025-10-28
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class OrderSheetServiceImpl implements OrderSheetService {

    private final MemberMapper memberMapper;
    private final CartMapper cartMapper;
    private final PaymentMapper paymentMapper;

    @Override
    public OrderSheetResponse getOrderSheet(Long mbrNo, List<Long> cartNos) {
        log.debug("주문서 정보 조회 시작: mbrNo={}, cartNos={}", mbrNo, cartNos);

        // 회원 정보 조회
        Map<String, Object> member = memberMapper.findByMbrNo(mbrNo);
        if (member == null) {
            throw new ApiException(ErrorCode.MEMBER_NOT_FOUND);
        }

        // 기본 배송지 조회
        Map<String, Object> address = memberMapper.selectDefaultAddress(mbrNo);

        // 적립금 조회
        Map<String, Object> point = memberMapper.selectMemberPoint(mbrNo);
        BigDecimal availPointAmt = point != null
            ? new BigDecimal(point.get("availPointAmt").toString())
            : BigDecimal.ZERO;

        // 장바구니 상품 조회
         List<CartResponse> cartList = cartMapper.selectCartList(mbrNo);

        // cartNos에 포함된 상품만 필터링
        List<CartResponse> products = cartList.stream()
                .filter(cart -> cartNos.contains(cart.getCartNo()))
                .toList();

        if (products.isEmpty()) {
            throw new ApiException(ErrorCode.CART_NOT_FOUND);
        }

        // 금액 계산
        BigDecimal totalProdAmt = products.stream()
                .map(cart -> cart.getTotalProdAmt())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalDcAmt = products.stream()
                .map(cart -> cart.getTotalDcAmt() != null ? cart.getTotalDcAmt() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalDlvyFee = products.stream()
                .map(cart -> cart.getDlvyFee())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal finalPayAmt = totalProdAmt.subtract(totalDcAmt).add(totalDlvyFee);

        // 주문서 정보 생성
        OrderSheetResponse response = OrderSheetResponse.builder()
                .mbrNo(mbrNo)
                .mbrNm(member.get("mbrNm").toString())
                .dlvyAddr(address != null ? (String) address.get("addrBase") : null)
                .dlvyAddrDtl(address != null ? (String) address.get("addrDtl") : null)
                .dlvyZipCd(address != null ? (String) address.get("addrZip") : null)
                .telNo(member.get("telNo") != null ? member.get("telNo").toString() : null)
                .products(products)
                .availPointAmt(availPointAmt)
                .totalProdAmt(totalProdAmt)
                .totalDcAmt(totalDcAmt)
                .totalDlvyFee(totalDlvyFee)
                .finalPayAmt(finalPayAmt)
                .build();

        log.info("주문서 정보 조회 완료: mbrNo={}, finalPayAmt={}", mbrNo, finalPayAmt);
        return response;
    }

    @Override
    public PgSelectionResponse selectPg(BigDecimal payAmt) {
        log.debug("PG 선택 시작: payAmt={}", payAmt);

        // PG 가중치 조회
        List<PgWeightResponse> pgWeights = paymentMapper.selectPgWeightList();

        if (pgWeights.isEmpty()) {
            throw new ApiException(ErrorCode.PG_ERROR, "사용 가능한 PG가 없습니다.");
        }

        // 가중치 합계 계산
        BigDecimal totalWeight = pgWeights.stream()
                .map(PgWeightResponse::getWghtVal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 랜덤 값 생성 (0 ~ totalWeight)
        Random random = new Random();
        BigDecimal randomValue = BigDecimal.valueOf(random.nextDouble())
                .multiply(totalWeight);

        // 가중치 기반 선택
        BigDecimal cumulativeWeight = BigDecimal.ZERO;
        PgWeightResponse selectedPg = pgWeights.get(0); // 기본값

        for (PgWeightResponse pg : pgWeights) {
            cumulativeWeight = cumulativeWeight.add(pg.getWghtVal());
            if (randomValue.compareTo(cumulativeWeight) <= 0) {
                selectedPg = pg;
                break;
            }
        }

        PgSelectionResponse response = PgSelectionResponse.builder()
                .pgCd(selectedPg.getPgCd())
                .pgNm(selectedPg.getPgNm())
                .pgMrchId(selectedPg.getPgMrchId())
                .pgApiKey(selectedPg.getPgApiKey())
                .build();

        log.info("PG 선택 완료: pgCd={}, pgNm={}", selectedPg.getPgCd(), selectedPg.getPgNm());
        return response;
    }
}
