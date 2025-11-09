package com.api.app.service.product;

import com.api.app.dto.response.product.ProductListResponse;
import com.api.app.repository.product.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 상품 Application Service
 * PRD 2.2 메인페이지 요구사항
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ProductApplicationService {

    private final ProductRepository productRepository;

    /**
     * 상품 목록 조회 (메인페이지)
     */
    public List<ProductListResponse> getProductList() {
        log.info("상품 목록 조회 시작");
        List<ProductListResponse> products = productRepository.selectProductList();
        log.info("상품 목록 조회 완료: count={}", products.size());
        return products;
    }

    /**
     * 상품 상세 조회
     */
    public ProductListResponse getProductDetail(Long prodNo) {
        log.info("상품 상세 조회 시작: prodNo={}", prodNo);
        ProductListResponse product = productRepository.selectProductDetail(prodNo);

        if (product == null) {
            throw new com.api.app.common.exception.ApiException(
                com.api.app.common.exception.ErrorCode.PRODUCT_NOT_FOUND,
                "상품을 찾을 수 없습니다."
            );
        }

        log.info("상품 상세 조회 완료: prodNo={}", prodNo);
        return product;
    }
}
