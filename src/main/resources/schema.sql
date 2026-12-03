-- Lược đồ HelpDesk (H2 chế độ MySQL). Chạy lại mỗi lần ứng dụng khởi động.
DROP TABLE IF EXISTS tickets;
DROP TABLE IF EXISTS articles;

CREATE TABLE articles (
    id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    title    VARCHAR(200)  NOT NULL,
    category VARCHAR(20)   NOT NULL,
    content  VARCHAR(2000) NOT NULL
);

CREATE TABLE tickets (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_email VARCHAR(150)  NOT NULL,
    subject        VARCHAR(200)  NOT NULL,
    body           VARCHAR(4000) NOT NULL,
    category       VARCHAR(20),
    priority       VARCHAR(10)   NOT NULL,
    status         VARCHAR(15)   NOT NULL,
    assignee       VARCHAR(150),
    created_at     TIMESTAMP     NOT NULL,
    resolved_at    TIMESTAMP
);
