package com.api.app.controller.cart;

import com.api.app.common.dto.ApiResponse;
import com.api.app.dto.request.cart.CartAddRequest;
import com.api.app.dto.request.cart.CartUpdateRequest;
import com.api.app.dto.response.cart.CartResponse;
import com.api.app.service.cart.CartApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 장바구니 Controller
 * PRD 2.3 장바구니 기능 요구사항
 */
@RestController
@RequestMapping("/api/cart")
@Slf4j
@RequiredArgsConstructor
@Tag(name = "장바구니 관리", description = "장바구니 담기 및 조회 API")
public class CartController {

    private final CartApplicationService cartApplicationService;

    @Operation(summary = "장바구니 담기", description = "상품을 장바구니에 담습니다 (PRD 2.3.1)")
    @PostMapping
    public ApiResponse<Map<String, Long>> addToCart(
            @Validated @RequestBody CartAddRequest request
    ) {
        log.info("장바구니 담기 API 호출: prodNo={}, qty={}", request.getProdNo(), request.getQty());
        Long cartNo = cartApplicationService.addToCart(request);

        Map<String, Long> result = new HashMap<>();
        result.put("cartNo", cartNo);
        return ApiResponse.success(result);
    }

    @Operation(summary = "장바구니 목록 조회", description = "장바구니 목록과 결제 예정 금액을 조회합니다 (PRD 2.3.2)")
    @GetMapping
    public ApiResponse<CartResponse> getCartList() {
        log.info("장바구니 목록 조회 API 호출");
        CartResponse response = cartApplicationService.getCartList();
        return ApiResponse.success(response);
    }

    @Operation(summary = "장바구니 수량 수정", description = "장바구니 상품의 수량을 수정합니다")
    @Parameter(name = "cartNo", description = "장바구니번호", required = true, example = "1")
    @PatchMapping("/{cartNo}")
    public ApiResponse<Void> updateCartQty(
            @PathVariable Long cartNo,
            @Validated @RequestBody CartUpdateRequest request
    ) {
        log.info("장바구니 수량 수정 API 호출: cartNo={}, qty={}", cartNo, request.getQty());
        cartApplicationService.updateCartQty(cartNo, request);
        return ApiResponse.success(null);
    }

    @Operation(summary = "장바구니 삭제", description = "장바구니 상품을 삭제합니다")
    @Parameter(name = "cartNo", description = "장바구니번호", required = true, example = "1")
    @DeleteMapping("/{cartNo}")
    public ApiResponse<Void> deleteCart(@PathVariable Long cartNo) {
        log.info("장바구니 삭제 API 호출: cartNo={}", cartNo);
        cartApplicationService.deleteCart(cartNo);
        return ApiResponse.success(null);
    }
}
