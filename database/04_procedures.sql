
-- =========================================
-- 04. CARSHARE 저장 프로시저
-- 예약 / 차량 추천 / 통합 차량 검색
-- =========================================


-- =========================================
-- 1. 예약 ID 자동 생성 시퀀스
-- 초기 예약 데이터 RS001 ~ RS015
-- 신규 예약은 RS000016부터 생성
-- =========================================

CREATE SEQUENCE SEQ_RESERVATION
START WITH 16
INCREMENT BY 1
NOCACHE
NOCYCLE;


-- =========================================
-- 2. 차량 예약 저장 프로시저
-- =========================================

CREATE OR REPLACE PROCEDURE SP_RESERVE_VEHICLE
(
    P_MEMBER_ID       IN VARCHAR2,
    P_VEHICLE_ID      IN VARCHAR2,
    P_START_TIME      IN DATE,
    P_END_TIME        IN DATE,
    P_RESERVATION_ID  OUT VARCHAR2,
    P_RESULT_MSG      OUT VARCHAR2
)
AS
    V_MEMBER_COUNT    NUMBER;
    V_VEHICLE_STATUS  VEHICLES.VEHICLE_STATUS%TYPE;
    V_HOURLY_RATE     VEHICLES.HOURLY_RATE%TYPE;
    V_OVERLAP_COUNT   NUMBER;
    V_HOURS           NUMBER;
    V_EXPECTED_FEE    NUMBER(12,2);

BEGIN

    -- 출력값 초기화
    P_RESERVATION_ID := NULL;
    P_RESULT_MSG := NULL;


    --------------------------------------------------
    -- 1. 예약 시간 검사
    --------------------------------------------------

    IF P_START_TIME IS NULL
       OR P_END_TIME IS NULL
       OR P_START_TIME >= P_END_TIME THEN

        P_RESULT_MSG := '예약 시간이 올바르지 않습니다.';
        RETURN;

    END IF;


    --------------------------------------------------
    -- 2. 과거 예약 시작시간 검사
    --------------------------------------------------

    IF P_START_TIME <= SYSDATE THEN

        P_RESULT_MSG := '예약 시작시간은 현재 이후여야 합니다.';
        RETURN;

    END IF;


    --------------------------------------------------
    -- 3. 회원 존재 여부 검사
    --------------------------------------------------

    SELECT COUNT(*)
    INTO V_MEMBER_COUNT
    FROM MEMBERS
    WHERE MEMBER_ID = P_MEMBER_ID
      AND MEMBER_TYPE = 'USER';

    IF V_MEMBER_COUNT = 0 THEN

        P_RESULT_MSG := '존재하지 않는 일반회원입니다.';
        RETURN;

    END IF;


    --------------------------------------------------
    -- 4. 차량 정보 조회 및 행 잠금
    --------------------------------------------------

    SELECT
        VEHICLE_STATUS,
        HOURLY_RATE
    INTO
        V_VEHICLE_STATUS,
        V_HOURLY_RATE
    FROM VEHICLES
    WHERE VEHICLE_ID = P_VEHICLE_ID
    FOR UPDATE;


    --------------------------------------------------
    -- 5. 정비 중인 차량인지 검사
    --------------------------------------------------

    IF V_VEHICLE_STATUS = 'MAINTENANCE' THEN

        P_RESULT_MSG := '정비 중인 차량은 예약할 수 없습니다.';
        RETURN;

    END IF;


    --------------------------------------------------
    -- 6. 예약 시간 중복 검사
    -- 취소된 예약은 중복 검사에서 제외
    --------------------------------------------------

    SELECT COUNT(*)
    INTO V_OVERLAP_COUNT
    FROM RESERVATIONS
    WHERE VEHICLE_ID = P_VEHICLE_ID
      AND RESERVATION_STATUS <> 'CANCELLED'
      AND START_TIME < P_END_TIME
      AND END_TIME > P_START_TIME;

    IF V_OVERLAP_COUNT > 0 THEN

        P_RESULT_MSG := '이미 예약된 시간대입니다.';
        RETURN;

    END IF;


    --------------------------------------------------
    -- 7. 예상 이용 요금 계산
    --------------------------------------------------

    V_HOURS := CEIL(
        (P_END_TIME - P_START_TIME) * 24
    );

    V_EXPECTED_FEE := V_HOURS * V_HOURLY_RATE;


    --------------------------------------------------
    -- 8. 예약 ID 생성
    --------------------------------------------------

    P_RESERVATION_ID :=
        'RS' || LPAD(SEQ_RESERVATION.NEXTVAL, 6, '0');


    --------------------------------------------------
    -- 9. 예약 정보 저장
    --------------------------------------------------

    INSERT INTO RESERVATIONS
    (
        RESERVATION_ID,
        MEMBER_ID,
        VEHICLE_ID,
        RESERVATION_DATE,
        START_TIME,
        END_TIME,
        RESERVATION_STATUS,
        EXPECTED_FEE
    )
    VALUES
    (
        P_RESERVATION_ID,
        P_MEMBER_ID,
        P_VEHICLE_ID,
        SYSDATE,
        P_START_TIME,
        P_END_TIME,
        'RESERVED',
        V_EXPECTED_FEE
    );

    P_RESULT_MSG := '예약 성공';


EXCEPTION

    WHEN NO_DATA_FOUND THEN

        P_RESERVATION_ID := NULL;
        P_RESULT_MSG := '존재하지 않는 차량입니다.';

    WHEN OTHERS THEN

        P_RESERVATION_ID := NULL;
        P_RESULT_MSG := '예약 처리 중 오류: ' || SQLERRM;

END SP_RESERVE_VEHICLE;
/

SHOW ERRORS PROCEDURE SP_RESERVE_VEHICLE;


-- =========================================
-- 3. 맞춤형 차량 추천 프로시저
-- SYS_REFCURSOR 활용
-- =========================================

CREATE OR REPLACE PROCEDURE SP_RECOMMEND_VEHICLES
(
    P_SEAT_CAPACITY  IN NUMBER,
    P_MAX_BUDGET     IN NUMBER,
    P_START_TIME     IN DATE,
    P_END_TIME       IN DATE,
    P_VEHICLE_TYPE   IN VARCHAR2,
    P_REGION_ID      IN VARCHAR2,
    P_MANUFACTURER   IN VARCHAR2,
    P_FUEL_TYPE      IN VARCHAR2,
    P_RESULT         OUT SYS_REFCURSOR
)
AS
    V_HOURS NUMBER;

BEGIN

    --------------------------------------------------
    -- 1. 입력 조건 검사
    --------------------------------------------------

    IF P_SEAT_CAPACITY IS NULL
       OR P_SEAT_CAPACITY <= 0
       OR P_MAX_BUDGET IS NULL
       OR P_MAX_BUDGET < 0
       OR P_START_TIME IS NULL
       OR P_END_TIME IS NULL
       OR P_START_TIME >= P_END_TIME THEN

        RAISE_APPLICATION_ERROR(
            -20001,
            '차량 추천 검색 조건이 올바르지 않습니다.'
        );

    END IF;


    --------------------------------------------------
    -- 2. 예상 이용 시간 계산
    --------------------------------------------------

    V_HOURS := CEIL(
        (P_END_TIME - P_START_TIME) * 24
    );


    --------------------------------------------------
    -- 3. 조건별 차량 추천
    --------------------------------------------------

    OPEN P_RESULT FOR

        SELECT
            V.VEHICLE_ID,
            V.VEHICLE_NUMBER,
            R.REGION_NAME,
            V.VEHICLE_TYPE,
            V.MANUFACTURER,
            V.MODEL_YEAR,
            V.FUEL_TYPE,
            V.SEAT_CAPACITY,
            V.HOURLY_RATE,
            V.HOURLY_RATE * V_HOURS AS EXPECTED_FEE

        FROM VEHICLES V

        JOIN REGIONS R
            ON V.REGION_ID = R.REGION_ID

        WHERE

            -- 탑승 인원 조건
            V.SEAT_CAPACITY >= P_SEAT_CAPACITY

            -- 최대 예산 조건
            AND V.HOURLY_RATE * V_HOURS
                <= P_MAX_BUDGET

            -- 선호 차종
            AND (
                P_VEHICLE_TYPE IS NULL
                OR V.VEHICLE_TYPE = P_VEHICLE_TYPE
            )

            -- 선호 지역
            AND (
                P_REGION_ID IS NULL
                OR V.REGION_ID = P_REGION_ID
            )

            -- 선호 제조사
            AND (
                P_MANUFACTURER IS NULL
                OR V.MANUFACTURER = P_MANUFACTURER
            )

            -- 선호 연료
            AND (
                P_FUEL_TYPE IS NULL
                OR V.FUEL_TYPE = P_FUEL_TYPE
            )

            -- 정비 중인 차량 제외
            AND V.VEHICLE_STATUS = 'AVAILABLE'

            -- 기존 예약과 시간 중복 검사
            AND NOT EXISTS
            (
                SELECT 1
                FROM RESERVATIONS RS
                WHERE RS.VEHICLE_ID = V.VEHICLE_ID
                  AND RS.RESERVATION_STATUS <> 'CANCELLED'
                  AND RS.START_TIME < P_END_TIME
                  AND RS.END_TIME > P_START_TIME
            )

        -- 예상 이용 요금이 낮은 순으로 추천
        ORDER BY
            EXPECTED_FEE ASC,
            V.VEHICLE_ID ASC;


END SP_RECOMMEND_VEHICLES;
/

SHOW ERRORS PROCEDURE SP_RECOMMEND_VEHICLES;


-- =========================================
-- 4. 동적 SQL을 활용한 통합 차량 검색
-- 복합 검색 및 동적 정렬
-- =========================================

CREATE OR REPLACE PROCEDURE SP_SEARCH_VEHICLES
(
    P_REGION_ID       IN VARCHAR2,
    P_VEHICLE_TYPE    IN VARCHAR2,
    P_MANUFACTURER    IN VARCHAR2,
    P_FUEL_TYPE       IN VARCHAR2,
    P_SEAT_CAPACITY   IN NUMBER,
    P_MAX_RATE        IN NUMBER,
    P_START_TIME      IN DATE,
    P_END_TIME        IN DATE,
    P_SORT_TYPE       IN VARCHAR2,
    P_RESULT          OUT SYS_REFCURSOR
)
AS
    V_SQL VARCHAR2(4000);

BEGIN

    --------------------------------------------------
    -- 1. 입력 조건 검사
    --------------------------------------------------

    IF P_SEAT_CAPACITY IS NOT NULL
       AND P_SEAT_CAPACITY <= 0 THEN

        RAISE_APPLICATION_ERROR(
            -20003,
            '탑승 인원은 1명 이상이어야 합니다.'
        );

    END IF;


    IF P_MAX_RATE IS NOT NULL
       AND P_MAX_RATE < 0 THEN

        RAISE_APPLICATION_ERROR(
            -20004,
            '최대 요금은 0 이상이어야 합니다.'
        );

    END IF;


    IF (P_START_TIME IS NULL AND P_END_TIME IS NOT NULL)
       OR (P_START_TIME IS NOT NULL AND P_END_TIME IS NULL) THEN

        RAISE_APPLICATION_ERROR(
            -20002,
            '예약 시작시간과 종료시간을 모두 입력해야 합니다.'
        );

    END IF;


    IF P_START_TIME IS NOT NULL
       AND P_END_TIME IS NOT NULL
       AND P_START_TIME >= P_END_TIME THEN

        RAISE_APPLICATION_ERROR(
            -20005,
            '예약 종료시간은 시작시간보다 늦어야 합니다.'
        );

    END IF;


    --------------------------------------------------
    -- 2. 기본 SQL 구성
    --------------------------------------------------

    V_SQL :=
        'SELECT
             V.VEHICLE_ID,
             V.VEHICLE_NUMBER,
             R.REGION_NAME,
             V.VEHICLE_TYPE,
             V.MANUFACTURER,
             V.MODEL_YEAR,
             V.FUEL_TYPE,
             V.SEAT_CAPACITY,
             V.HOURLY_RATE

         FROM VEHICLES V

         JOIN REGIONS R
             ON V.REGION_ID = R.REGION_ID

         WHERE V.VEHICLE_STATUS = ''AVAILABLE'' ';


    --------------------------------------------------
    -- 3. 선택 조건에 따른 WHERE절 동적 추가
    --------------------------------------------------

    -- 지역 조건
    IF P_REGION_ID IS NOT NULL THEN

        V_SQL := V_SQL ||
            ' AND V.REGION_ID = '''
            || REPLACE(P_REGION_ID, '''', '''''') || '''';

    END IF;


    -- 차종 조건
    IF P_VEHICLE_TYPE IS NOT NULL THEN

        V_SQL := V_SQL ||
            ' AND V.VEHICLE_TYPE = '''
            || REPLACE(P_VEHICLE_TYPE, '''', '''''') || '''';

    END IF;


    -- 제조사 조건
    IF P_MANUFACTURER IS NOT NULL THEN

        V_SQL := V_SQL ||
            ' AND V.MANUFACTURER = '''
            || REPLACE(P_MANUFACTURER, '''', '''''') || '''';

    END IF;


    -- 연료 조건
    IF P_FUEL_TYPE IS NOT NULL THEN

        V_SQL := V_SQL ||
            ' AND V.FUEL_TYPE = '''
            || REPLACE(P_FUEL_TYPE, '''', '''''') || '''';

    END IF;


    -- 최소 탑승 인원 조건
    IF P_SEAT_CAPACITY IS NOT NULL THEN

        V_SQL := V_SQL ||
            ' AND V.SEAT_CAPACITY >= '
            || TO_CHAR(
                P_SEAT_CAPACITY,
                'FM9999999990',
                'NLS_NUMERIC_CHARACTERS = ''.,'''
            );

    END IF;


    -- 최대 시간당 요금 조건
    IF P_MAX_RATE IS NOT NULL THEN

        V_SQL := V_SQL ||
            ' AND V.HOURLY_RATE <= '
            || TO_CHAR(
                P_MAX_RATE,
                'FM999999999999990D99',
                'NLS_NUMERIC_CHARACTERS = ''.,'''
            );

    END IF;


    --------------------------------------------------
    -- 4. 예약 시간 중복 검사
    --------------------------------------------------

    IF P_START_TIME IS NOT NULL
       AND P_END_TIME IS NOT NULL THEN

        V_SQL := V_SQL ||

            ' AND NOT EXISTS
              (
                  SELECT 1
                  FROM RESERVATIONS RS
                  WHERE RS.VEHICLE_ID = V.VEHICLE_ID
                    AND RS.RESERVATION_STATUS <> ''CANCELLED''

                    AND RS.START_TIME < TO_DATE('''
            || TO_CHAR(
                P_END_TIME,
                'YYYY-MM-DD HH24:MI:SS'
            )
            || ''', ''YYYY-MM-DD HH24:MI:SS'')

                    AND RS.END_TIME > TO_DATE('''
            || TO_CHAR(
                P_START_TIME,
                'YYYY-MM-DD HH24:MI:SS'
            )
            || ''', ''YYYY-MM-DD HH24:MI:SS'')

              )';

    END IF;


    --------------------------------------------------
    -- 5. 정렬 조건 동적 선택
    --------------------------------------------------

    CASE UPPER(NVL(P_SORT_TYPE, 'RATE'))

        WHEN 'RATE' THEN

            V_SQL := V_SQL ||
                ' ORDER BY V.HOURLY_RATE ASC, V.VEHICLE_ID ASC';


        WHEN 'YEAR' THEN

            V_SQL := V_SQL ||
                ' ORDER BY V.MODEL_YEAR DESC, V.VEHICLE_ID ASC';


        WHEN 'SEATS' THEN

            V_SQL := V_SQL ||
                ' ORDER BY V.SEAT_CAPACITY DESC, V.VEHICLE_ID ASC';


        ELSE

            RAISE_APPLICATION_ERROR(
                -20006,
                '올바르지 않은 정렬 기준입니다. RATE, YEAR, SEATS 중 선택하세요.'
            );

    END CASE;


    --------------------------------------------------
    -- 6. 동적 SQL 실행
    --------------------------------------------------

    OPEN P_RESULT FOR V_SQL;


END SP_SEARCH_VEHICLES;
/

SHOW ERRORS PROCEDURE SP_SEARCH_VEHICLES;


-- =========================================
-- 5. 프로시저 생성 상태 확인
-- =========================================

SELECT
    OBJECT_NAME,
    OBJECT_TYPE,
    STATUS
FROM USER_OBJECTS
WHERE OBJECT_TYPE = 'PROCEDURE'
  AND OBJECT_NAME IN (
      'SP_RESERVE_VEHICLE',
      'SP_RECOMMEND_VEHICLES',
      'SP_SEARCH_VEHICLES'
  )
ORDER BY OBJECT_NAME;
