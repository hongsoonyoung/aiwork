-- 기존 클레임 데이터 마이그레이션 스크립트
-- 음수로 저장된 클레임 데이터를 CNCL_QTY, RTN_QTY로 이동

-- 1. 원주문의 CNCL_QTY, RTN_QTY 업데이트 (취소/반품 레코드에서 합산)
UPDATE OP_ORD_DTL AS origin
SET
    CNCL_QTY = COALESCE((
        SELECT SUM(ABS(claim.ORD_QTY))
        FROM OP_ORD_DTL AS claim
        WHERE claim.ORG_ORD_NO = origin.ORD_NO
          AND claim.ORG_ORD_DTL_SEQ = origin.ORD_DTL_SEQ
          AND claim.ORD_DTL_GB_CD = '10'  -- 취소
          AND claim.USE_YN = 'Y'
    ), 0),
    RTN_QTY = COALESCE((
        SELECT SUM(ABS(claim.ORD_QTY))
        FROM OP_ORD_DTL AS claim
        WHERE claim.ORG_ORD_NO = origin.ORD_NO
          AND claim.ORG_ORD_DTL_SEQ = origin.ORD_DTL_SEQ
          AND claim.ORD_DTL_GB_CD = '20'  -- 반품
          AND claim.USE_YN = 'Y'
    ), 0),
    UPD_DTM = NOW()
WHERE origin.ORD_DTL_GB_CD = '10'  -- 원주문만
  AND EXISTS (
      SELECT 1
      FROM OP_ORD_DTL AS claim
      WHERE claim.ORG_ORD_NO = origin.ORD_NO
        AND claim.ORG_ORD_DTL_SEQ = origin.ORD_DTL_SEQ
        AND claim.USE_YN = 'Y'
  );

-- 2. 클레임 레코드의 ORD_QTY를 양수로 변경
UPDATE OP_ORD_DTL
SET
    ORD_QTY = ABS(ORD_QTY),
    ORD_AMT = ABS(ORD_AMT),
    DC_AMT = ABS(DC_AMT),
    PAY_AMT = ABS(PAY_AMT),
    CNCL_QTY = 0,
    RTN_QTY = 0,
    UPD_DTM = NOW()
WHERE ORD_DTL_GB_CD IN ('10', '20', '30')  -- 취소/반품/교환
  AND ORD_QTY < 0;  -- 음수인 경우만

-- 3. 확인 쿼리
SELECT
    o.ORD_NO,
    o.ORD_DTL_SEQ,
    o.ORD_DTL_GB_CD,
    o.PROD_NM,
    o.ORD_QTY,
    o.CNCL_QTY,
    o.RTN_QTY,
    o.ORG_ORD_NO,
    o.ORG_ORD_DTL_SEQ
FROM OP_ORD_DTL o
WHERE o.USE_YN = 'Y'
ORDER BY o.ORD_NO, o.ORD_DTL_SEQ;
