
SET SERVEROUTPUT ON;

-- 테스트 날짜 변수 선언
VARIABLE V_TEST_START VARCHAR2(19);
VARIABLE V_TEST_END VARCHAR2(19);

-- 오늘부터 30일 뒤 오전 10시
EXEC :V_TEST_START := TO_CHAR(TRUNC(SYSDATE) + 30 + 10/24,'YYYY-MM-DD HH24:MI:SS');

-- 종료시간: 시작시간으로부터 3시간 뒤
EXEC :V_TEST_END := TO_CHAR(TO_DATE(:V_TEST_START, 'YYYY-MM-DD HH24:MI:SS') + 3/24,'YYYY-MM-DD HH24:MI:SS');

-- 설정된 날짜 확인
PRINT V_TEST_START;
PRINT V_TEST_END;

-- =========================================
-- 06. CARSHARE 통합 테스트
-- 예약 / 중복 검사 / 정비 / 연쇄 트리거 / 추천
-- 복수 정비기록 / 동적 SQL 검색
-- =========================================


-- =========================================
-- 0. 테스트 시작점 설정
-- =========================================

SAVEPOINT TEST_START;


-- 테스트 전 V009에 진행 중인 정비기록이 있는지 확인
-- 결과가 0이어야 아래 정비 테스트의 예상 결과와 일치함

SELECT COUNT(*) AS EXISTING_IN_PROGRESS
FROM MAINTENANCE_RECORDS
WHERE VEHICLE_ID = 'V009'
  AND MAINTENANCE_STATUS = 'IN_PROGRESS';


-- =========================================
-- 1. 차량 예약 테스트
-- =========================================

DECLARE
    V_ID  VARCHAR2(30);
    V_MSG VARCHAR2(200);

BEGIN

    SP_RESERVE_VEHICLE(
        'M001',
        'V005',
        TO_DATE(:V_TEST_START, 'YYYY-MM-DD HH24:MI:SS'),
        TO_DATE(:V_TEST_END, 'YYYY-MM-DD HH24:MI:SS'),
        V_ID,
        V_MSG
    );

    DBMS_OUTPUT.PUT_LINE('===== 차량 예약 테스트 =====');
    DBMS_OUTPUT.PUT_LINE('예약 ID : ' || V_ID);
    DBMS_OUTPUT.PUT_LINE('처리 결과 : ' || V_MSG);

END;
/

--------------------------------------------------
-- 예약 정보 확인
--------------------------------------------------

SELECT
    RESERVATION_ID,
    MEMBER_ID,
    VEHICLE_ID,
    START_TIME,
    END_TIME,
    EXPECTED_FEE,
    RESERVATION_STATUS
FROM RESERVATIONS
WHERE VEHICLE_ID = 'V005'
ORDER BY RESERVATION_DATE;


-- =========================================
-- 2. 예약 시간 중복 검사
-- =========================================

DECLARE
    V_ID  VARCHAR2(30);
    V_MSG VARCHAR2(200);

BEGIN

    SP_RESERVE_VEHICLE(
        'M002',
        'V005',
        TO_DATE(:V_TEST_START, 'YYYY-MM-DD HH24:MI:SS') + 1/24,
        TO_DATE(:V_TEST_END, 'YYYY-MM-DD HH24:MI:SS') + 1/24,
        V_ID,
        V_MSG
    );

    DBMS_OUTPUT.PUT_LINE('===== 예약 중복 검사 =====');
    DBMS_OUTPUT.PUT_LINE('예약 ID : ' || V_ID);
    DBMS_OUTPUT.PUT_LINE('처리 결과 : ' || V_MSG);

END;
/


-- =========================================
-- 3. 정비기록 등록 테스트
-- =========================================

INSERT INTO MAINTENANCE_RECORDS (
    MAINTENANCE_ID,
    VEHICLE_ID,
    MAINTENANCE_REASON,
    START_DATE,
    MAINTENANCE_STATUS
)
VALUES (
    'MT_SINGLE_20261203',
    'V009',
    '엔진 점검',
    SYSDATE,
    'IN_PROGRESS'
);


--------------------------------------------------
-- 차량 상태 자동 변경 확인
--------------------------------------------------

SELECT
    VEHICLE_ID,
    VEHICLE_STATUS
FROM VEHICLES
WHERE VEHICLE_ID = 'V009';


-- =========================================
-- 4. 차량 상태 변경 이력 확인
-- 2차 트리거 작동 여부 확인
-- =========================================

SELECT
    HISTORY_ID,
    VEHICLE_ID,
    OLD_STATUS,
    NEW_STATUS,
    CHANGED_AT,
    CHANGE_REASON
FROM VEHICLE_STATUS_HISTORY
WHERE VEHICLE_ID = 'V009'
ORDER BY HISTORY_ID DESC;


-- =========================================
-- 5. 정비 차량 예약 차단 테스트
-- =========================================

DECLARE
    V_ID  VARCHAR2(30);
    V_MSG VARCHAR2(200);

BEGIN

    SP_RESERVE_VEHICLE(
        'M003',
        'V009',
        TO_DATE(:V_TEST_START, 'YYYY-MM-DD HH24:MI:SS'),
        TO_DATE(:V_TEST_END, 'YYYY-MM-DD HH24:MI:SS'),
        V_ID,
        V_MSG
    );

    DBMS_OUTPUT.PUT_LINE('===== 정비 차량 예약 테스트 =====');
    DBMS_OUTPUT.PUT_LINE('예약 ID : ' || V_ID);
    DBMS_OUTPUT.PUT_LINE('처리 결과 : ' || V_MSG);

END;
/


-- =========================================
-- 6. 정비 차량 추천 자동 제외 테스트
-- =========================================

VARIABLE V_RESULT REFCURSOR;

BEGIN

    SP_RECOMMEND_VEHICLES(
        5,
        60000,
        TO_DATE(:V_TEST_START, 'YYYY-MM-DD HH24:MI:SS'),
        TO_DATE(:V_TEST_END, 'YYYY-MM-DD HH24:MI:SS'),
        'SUV',
        NULL,
        NULL,
        NULL,
        :V_RESULT
    );

END;
/

PRINT V_RESULT;


-- =========================================
-- 7. 정비 차량 검색 제외 확인
-- 동적 SQL 통합 검색 프로시저
-- =========================================

VARIABLE V_SEARCH REFCURSOR;

BEGIN

    SP_SEARCH_VEHICLES(
        NULL,
        'SUV',
        NULL,
        NULL,
        5,
        20000,
        TO_DATE(:V_TEST_START, 'YYYY-MM-DD HH24:MI:SS'),
        TO_DATE(:V_TEST_END, 'YYYY-MM-DD HH24:MI:SS'),
        'RATE',
        :V_SEARCH
    );

END;
/

PRINT V_SEARCH;


-- =========================================
-- 8. 단일 정비 완료 테스트
-- 복수 정비 테스트를 위한 초기화
-- =========================================

UPDATE MAINTENANCE_RECORDS
SET MAINTENANCE_STATUS = 'COMPLETED',
    COMPLETION_DATE = SYSDATE
WHERE MAINTENANCE_ID = 'MT_SINGLE_20261203';


--------------------------------------------------
-- 단일 정비 완료 후 차량 상태 확인
-- 예상 결과: AVAILABLE
--------------------------------------------------

SELECT
    VEHICLE_ID,
    VEHICLE_STATUS
FROM VEHICLES
WHERE VEHICLE_ID = 'V009';


-- =========================================
-- 9. 복수 정비기록 등록 테스트
-- =========================================

-- 첫 번째 정비기록 등록

INSERT INTO MAINTENANCE_RECORDS (
    MAINTENANCE_ID,
    VEHICLE_ID,
    MAINTENANCE_REASON,
    START_DATE,
    MAINTENANCE_STATUS
)
VALUES (
    'MT_MULTI_20261203_01',
    'V009',
    '엔진 점검',
    SYSDATE,
    'IN_PROGRESS'
);


-- 두 번째 정비기록 등록

INSERT INTO MAINTENANCE_RECORDS (
    MAINTENANCE_ID,
    VEHICLE_ID,
    MAINTENANCE_REASON,
    START_DATE,
    MAINTENANCE_STATUS
)
VALUES (
    'MT_MULTI_20261203_02',
    'V009',
    '브레이크 점검',
    SYSDATE,
    'IN_PROGRESS'
);


--------------------------------------------------
-- 복수 정비 등록 후 차량 상태 확인
-- 예상 결과: MAINTENANCE
--------------------------------------------------

SELECT
    VEHICLE_ID,
    VEHICLE_STATUS
FROM VEHICLES
WHERE VEHICLE_ID = 'V009';


--------------------------------------------------
-- 등록된 정비기록 확인
--------------------------------------------------

SELECT
    MAINTENANCE_ID,
    VEHICLE_ID,
    MAINTENANCE_REASON,
    MAINTENANCE_STATUS
FROM MAINTENANCE_RECORDS
WHERE VEHICLE_ID = 'V009'
ORDER BY MAINTENANCE_ID;


-- =========================================
-- 10. 첫 번째 정비 완료 테스트
-- =========================================

UPDATE MAINTENANCE_RECORDS
SET MAINTENANCE_STATUS = 'COMPLETED',
    COMPLETION_DATE = SYSDATE
WHERE MAINTENANCE_ID = 'MT_MULTI_20261203_01';


--------------------------------------------------
-- 첫 번째 정비 완료 후 차량 상태 확인
-- 두 번째 정비가 진행 중이므로 MAINTENANCE 유지
--------------------------------------------------

SELECT
    VEHICLE_ID,
    VEHICLE_STATUS
FROM VEHICLES
WHERE VEHICLE_ID = 'V009';


-- =========================================
-- 11. 두 번째 정비 완료 테스트
-- =========================================

UPDATE MAINTENANCE_RECORDS
SET MAINTENANCE_STATUS = 'COMPLETED',
    COMPLETION_DATE = SYSDATE
WHERE MAINTENANCE_ID = 'MT_MULTI_20261203_02';


--------------------------------------------------
-- 모든 정비 완료 후 차량 상태 확인
-- 예상 결과: AVAILABLE
--------------------------------------------------

SELECT
    VEHICLE_ID,
    VEHICLE_STATUS
FROM VEHICLES
WHERE VEHICLE_ID = 'V009';


-- =========================================
-- 12. 복수 정비 상태 변경 이력 확인
-- =========================================

SELECT
    HISTORY_ID,
    VEHICLE_ID,
    OLD_STATUS,
    NEW_STATUS,
    CHANGE_REASON,
    CHANGED_AT
FROM VEHICLE_STATUS_HISTORY
WHERE VEHICLE_ID = 'V009'
ORDER BY HISTORY_ID DESC;


-- =========================================
-- 13. 정비기록 최종 상태 확인
-- =========================================

SELECT
    MAINTENANCE_ID,
    MAINTENANCE_REASON,
    MAINTENANCE_STATUS,
    START_DATE,
    COMPLETION_DATE
FROM MAINTENANCE_RECORDS
WHERE VEHICLE_ID = 'V009'
ORDER BY MAINTENANCE_ID;


-- =========================================
-- 14. 테스트 데이터 원상 복구
-- =========================================

ROLLBACK TO TEST_START;


-- =========================================
-- 15. ROLLBACK 결과 확인
-- =========================================

-- 테스트용 정비기록이 남아 있는지 확인
-- 예상 결과: 조회 결과 없음

SELECT *
FROM MAINTENANCE_RECORDS
WHERE MAINTENANCE_ID IN (
    'MT_SINGLE_20261203',
    'MT_MULTI_20261203_01',
    'MT_MULTI_20261203_02'
);


-- 차량 상태 복구 확인
-- 테스트 시작 전 상태로 돌아가야 함

SELECT
    VEHICLE_ID,
    VEHICLE_STATUS
FROM VEHICLES
WHERE VEHICLE_ID = 'V009';


-- 테스트로 생성한 상태 변경 이력도 복구되었는지 확인

SELECT *
FROM VEHICLE_STATUS_HISTORY
WHERE VEHICLE_ID = 'V009'
ORDER BY HISTORY_ID DESC;


-- 예약 테스트 결과도 원상 복구되었는지 확인
SELECT
    RESERVATION_ID,
    MEMBER_ID,
    VEHICLE_ID,
    START_TIME,
    END_TIME
FROM RESERVATIONS
WHERE VEHICLE_ID = 'V005'
  AND MEMBER_ID = 'M001'
  AND START_TIME = TO_DATE(
    :V_TEST_START,
    'YYYY-MM-DD HH24:MI:SS'
    )
  AND END_TIME = TO_DATE(
    :V_TEST_END,
    'YYYY-MM-DD HH24:MI:SS'
    );

--------------------------------------------------
-- 통합 테스트 종료
--------------------------------------------------

