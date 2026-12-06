
-- =========================================
-- 05. CARSHARE 트리거
-- 정비 상태 자동 변경 및 차량 상태 이력 관리
-- =========================================


-- =========================================
-- 1차 트리거
-- 정비기록 변경에 따른 차량 상태 자동 변경
--
-- 정비기록 INSERT / UPDATE / DELETE 발생 시
-- 진행 중인 정비기록이 하나라도 존재하면
-- 차량 상태를 MAINTENANCE로 변경
--
-- 모든 정비가 완료되거나 기록이 삭제되면
-- 차량 상태를 AVAILABLE로 변경
-- =========================================

CREATE OR REPLACE TRIGGER TRG_MAINTENANCE_STATUS
AFTER INSERT OR UPDATE OR DELETE
ON MAINTENANCE_RECORDS

BEGIN

    UPDATE VEHICLES V

    SET VEHICLE_STATUS =
        CASE
            WHEN EXISTS (
                SELECT 1
                FROM MAINTENANCE_RECORDS M
                WHERE M.VEHICLE_ID = V.VEHICLE_ID
                  AND M.MAINTENANCE_STATUS = 'IN_PROGRESS'
            )
            THEN 'MAINTENANCE'

            ELSE 'AVAILABLE'
        END

    WHERE V.VEHICLE_STATUS <>
        CASE
            WHEN EXISTS (
                SELECT 1
                FROM MAINTENANCE_RECORDS M
                WHERE M.VEHICLE_ID = V.VEHICLE_ID
                  AND M.MAINTENANCE_STATUS = 'IN_PROGRESS'
            )
            THEN 'MAINTENANCE'

            ELSE 'AVAILABLE'
        END;

END TRG_MAINTENANCE_STATUS;
/


-- =========================================
-- 2차 트리거
-- 차량 상태 변경 이력 자동 저장
--
-- 1차 트리거에 의해 차량 상태가 변경되면
-- 해당 변경 내역을 이력 테이블에 자동 저장
--
-- FOR EACH ROW를 사용하여
-- 변경된 차량 행마다 이력 기록
-- =========================================

CREATE OR REPLACE TRIGGER TRG_VEHICLE_STATUS_HISTORY
AFTER UPDATE OF VEHICLE_STATUS
ON VEHICLES
FOR EACH ROW

WHEN (OLD.VEHICLE_STATUS <> NEW.VEHICLE_STATUS)

BEGIN

    INSERT INTO VEHICLE_STATUS_HISTORY (
        HISTORY_ID,
        VEHICLE_ID,
        OLD_STATUS,
        NEW_STATUS,
        CHANGED_AT,
        CHANGE_REASON
    )

    VALUES (
        SEQ_STATUS_HISTORY.NEXTVAL,
        :NEW.VEHICLE_ID,
        :OLD.VEHICLE_STATUS,
        :NEW.VEHICLE_STATUS,
        SYSDATE,

        CASE
            WHEN :NEW.VEHICLE_STATUS = 'MAINTENANCE'
                THEN '진행 중인 정비 기록 존재'

            ELSE '진행 중인 정비 기록 없음'
        END
    );

END TRG_VEHICLE_STATUS_HISTORY;
/


-- =========================================
-- 3. 트리거 생성 상태 확인
-- =========================================

SELECT
    TRIGGER_NAME,
    STATUS,
    TRIGGERING_EVENT,
    TABLE_NAME
FROM USER_TRIGGERS
WHERE TRIGGER_NAME IN (
    'TRG_MAINTENANCE_STATUS',
    'TRG_VEHICLE_STATUS_HISTORY'
)
ORDER BY TRIGGER_NAME;


-- =========================================
-- 4. 트리거 컴파일 오류 확인
-- =========================================

SELECT
    NAME,
    TYPE,
    LINE,
    POSITION,
    TEXT
FROM USER_ERRORS
WHERE NAME IN (
    'TRG_MAINTENANCE_STATUS',
    'TRG_VEHICLE_STATUS_HISTORY'
)
ORDER BY NAME, SEQUENCE;
