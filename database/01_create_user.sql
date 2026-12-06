
-- =========================================
-- 01. CARSHARE 사용자 생성
-- Oracle 12c 이상
-- =========================================

-- 사용자 생성 관련 설정
ALTER SESSION SET "_ORACLE_SCRIPT" = TRUE;

-- 기존 사용자 삭제
-- 사용자가 존재하지 않는 경우 오류 무시
BEGIN
    EXECUTE IMMEDIATE 'DROP USER CARSHARE CASCADE';
EXCEPTION
    WHEN OTHERS THEN
        IF SQLCODE != -1918 THEN
            RAISE;
        END IF;
END;
/

-- 사용자 생성
CREATE USER CARSHARE IDENTIFIED BY 1234
    DEFAULT TABLESPACE USERS
    TEMPORARY TABLESPACE TEMP;

-- 권한 부여
GRANT CONNECT, RESOURCE, DBA TO CARSHARE;

ALTER USER CARSHARE QUOTA UNLIMITED ON USERS;