-- 토비의 스프링 3.1 학습용 데이터베이스 스키마
-- MySQL 클라이언트에서 실행: mysql -u root -p < schema.sql

-- 스키마(데이터베이스) 생성
CREATE DATABASE IF NOT EXISTS springbook
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE springbook;

-- 기존 테이블 제거 후 재생성
DROP TABLE IF EXISTS users;

-- 1장 ~ 4장에서 사용하는 사용자 테이블
-- 5장에서 level, login, recommend 컬럼이 추가될 예정
CREATE TABLE users (
  id       VARCHAR(10)  NOT NULL COMMENT '사용자 식별자 (PK)',
  name     VARCHAR(20)  NOT NULL COMMENT '사용자 이름',
  password VARCHAR(10)  NOT NULL COMMENT '사용자 비밀번호',
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='사용자 정보';
