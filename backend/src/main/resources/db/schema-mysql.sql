-- AI 面试刷题问答小站 · MySQL 建表脚本
-- 使用前先执行：CREATE DATABASE ai_quiz DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `user` (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username    VARCHAR(50)  NOT NULL COMMENT '登录名',
    password    VARCHAR(100) NOT NULL COMMENT 'BCrypt 密文',
    nickname    VARCHAR(50)           DEFAULT NULL COMMENT '昵称',
    role        VARCHAR(20)  NOT NULL DEFAULT 'USER' COMMENT 'USER / ADMIN',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '1 正常 0 禁用',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='用户表';

CREATE TABLE IF NOT EXISTS category (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    name        VARCHAR(50) NOT NULL COMMENT '分类名，如 Java 基础',
    description VARCHAR(255)         DEFAULT NULL,
    sort_order  INT         NOT NULL DEFAULT 0 COMMENT '排序值，越小越靠前',
    PRIMARY KEY (id),
    UNIQUE KEY uk_name (name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='题目分类';

CREATE TABLE IF NOT EXISTS question (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    category_id BIGINT       NOT NULL COMMENT '所属分类',
    stem        VARCHAR(500) NOT NULL COMMENT '题干',
    option_a    VARCHAR(255) NOT NULL,
    option_b    VARCHAR(255) NOT NULL,
    option_c    VARCHAR(255) NOT NULL,
    option_d    VARCHAR(255) NOT NULL,
    answer      CHAR(1)      NOT NULL COMMENT '正确答案 A/B/C/D',
    analysis    VARCHAR(1000)         DEFAULT NULL COMMENT '答案解析',
    difficulty  TINYINT      NOT NULL DEFAULT 1 COMMENT '1 简单 2 中等 3 困难',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_cat_diff (category_id, difficulty)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='题库';

CREATE TABLE IF NOT EXISTS favorite (
    id          BIGINT   NOT NULL AUTO_INCREMENT,
    user_id     BIGINT   NOT NULL,
    question_id BIGINT   NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_question (user_id, question_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='题目收藏';

CREATE TABLE IF NOT EXISTS practice_record (
    id           BIGINT   NOT NULL AUTO_INCREMENT,
    user_id      BIGINT   NOT NULL,
    question_id  BIGINT   NOT NULL,
    chosen       CHAR(1)  NOT NULL COMMENT '用户所选 A/B/C/D',
    is_correct   TINYINT  NOT NULL COMMENT '1 正确 0 错误',
    cost_seconds INT      NOT NULL DEFAULT 0 COMMENT '本题耗时（秒）',
    create_time  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_user_time (user_id, create_time),
    KEY idx_user_question (user_id, question_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='答题记录';

CREATE TABLE IF NOT EXISTS chat_message (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    user_id     BIGINT      NOT NULL,
    role        VARCHAR(20) NOT NULL COMMENT 'USER / ASSISTANT',
    content     TEXT        NOT NULL,
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_user_time (user_id, create_time)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='AI 对话历史';
