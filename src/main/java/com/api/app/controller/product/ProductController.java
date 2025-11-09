package com.api.app.controller.product;

import com.api.app.common.dto.ApiResponse;
import com.api.app.dto.response.product.ProductListResponse;
import com.api.app.service.product.ProductApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 상품 Controller
 * PRD 2.2 메인페이지 요구사항
 */
@RestController
@RequestMapping("/api/products")
@Slf4j
@RequiredArgsConstructor
@Tag(name = "상품 관리", description = "상품 조회 API")
public class ProductController {

    private final ProductApplicationService productApplicationService;

    @Operation(summary = "상품 목록 조회", description = "메인페이지에 표시할 상품 목록을 조회합니다 (PRD 2.2)")
    @GetMapping
    public ApiResponse<List<ProductListResponse>> getProductList() {
        log.info("상품 목록 조회 API 호출");
        List<ProductListResponse> products = productApplicationService.getProductList();
        return ApiResponse.success(products);
    }

    @Operation(summary = "상품 상세 조회", description = "상품 상세 정보를 조회합니다 (PRD 2.2)")
    @Parameter(name = "prodNo", description = "상품번호", required = true, example = "1")
    @GetMapping("/{prodNo}")
    public ApiResponse<ProductListResponse> getProductDetail(
            @PathVariable Long prodNo
    ) {
        log.info("상품 상세 조회 API 호출: prodNo={}", prodNo);
        ProductListResponse product = productApplicationService.getProductDetail(prodNo);
        return ApiResponse.success(product);
    }
}
