package com.eclat.petal.product.service;

import com.eclat.petal.common.exception.ApiException;
import com.eclat.petal.common.exception.ErrorCode;
import com.eclat.petal.product.dto.ProductResponse;
import com.eclat.petal.product.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author Claude
 * @version 1.0
 * @since 2025-10-28
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductMapper productMapper;

    @Override
    public List<ProductResponse> getProductList() {
        log.debug("상품 목록 조회 시작");
        List<ProductResponse> products = productMapper.selectProductList();
        log.info("상품 목록 조회 완료: {} 건", products.size());
        return products;
    }

    @Override
    public ProductResponse getProductByProdNo(Long prodNo) {
        log.debug("상품 상세 조회 시작: prodNo={}", prodNo);
        ProductResponse product = productMapper.selectProductByProdNo(prodNo);

        if (product == null) {
            log.warn("상품을 찾을 수 없음: prodNo={}", prodNo);
            throw new ApiException(ErrorCode.DATA_NOT_FOUND);
        }

        log.info("상품 상세 조회 완료: prodNo={}", prodNo);
        return product;
    }
}
