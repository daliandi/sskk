-- H2 测试数据库 Schema（用于 @MybatisTest）
CREATE TABLE IF NOT EXISTS t_uav (
    id              BIGINT       AUTO_INCREMENT PRIMARY KEY,
    uav_code        VARCHAR(64)  NOT NULL UNIQUE,
    model           VARCHAR(100) NOT NULL,
    manufacturer    VARCHAR(100),
    max_payload     DOUBLE,
    max_altitude    INT,
    max_flight_time INT,
    max_speed       DOUBLE,
    wingspan        DOUBLE,
    weight          DOUBLE,
    status          TINYINT      NOT NULL DEFAULT 1,
    remark          VARCHAR(500),
    ai_generated    TINYINT      NOT NULL DEFAULT 0,
    created_at      DATETIME,
    updated_at      DATETIME,
    deleted         TINYINT      NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS t_product (
    id          BIGINT       AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    price       DOUBLE       NOT NULL,
    stock       INT          NOT NULL DEFAULT 0,
    category    VARCHAR(50),
    status      TINYINT      NOT NULL DEFAULT 1,
    created_at  DATETIME,
    updated_at  DATETIME,
    deleted     TINYINT      NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS t_user (
    id          BIGINT       AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(64)  NOT NULL UNIQUE,
    password    VARCHAR(128) NOT NULL,
    nickname    VARCHAR(64),
    role        VARCHAR(32)  NOT NULL DEFAULT 'user',
    created_at  DATETIME,
    deleted     TINYINT      NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS t_order (
    id          BIGINT       AUTO_INCREMENT PRIMARY KEY,
    order_no    VARCHAR(64)  NOT NULL UNIQUE,
    username    VARCHAR(64)  NOT NULL,
    total_price DOUBLE       NOT NULL DEFAULT 0,
    status      TINYINT      NOT NULL DEFAULT 0,
    created_at  DATETIME,
    deleted     TINYINT      NOT NULL DEFAULT 0
);
