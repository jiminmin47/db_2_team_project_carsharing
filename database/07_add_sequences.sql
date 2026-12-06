-- =========================================
-- 07. 대여, 결제, 정비 시퀀스 추가
-- Java 프로그램 연동에 필요한 시퀀스
-- =========================================

-- 대여 번호 자동 생성
CREATE SEQUENCE SEQ_RENTAL
START WITH 7
INCREMENT BY 1
NOCACHE
NOCYCLE;

-- 결제 번호 자동 생성
CREATE SEQUENCE SEQ_PAYMENT
START WITH 7
INCREMENT BY 1
NOCACHE
NOCYCLE;

-- 정비 번호 자동 생성
CREATE SEQUENCE SEQ_MAINTENANCE
START WITH 11
INCREMENT BY 1
NOCACHE
NOCYCLE;