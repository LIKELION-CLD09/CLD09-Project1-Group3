CREATE DATABASE IF NOT EXISTS wallet_guardian
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE wallet_guardian;

-- 1. users (회원)
CREATE TABLE users (
                       user_id    BIGINT       NOT NULL AUTO_INCREMENT,
                       login_id   VARCHAR(50)  NOT NULL,
                       password   VARCHAR(255) NOT NULL,
                       nickname   VARCHAR(50)  NOT NULL,
                       role       VARCHAR(20)  NOT NULL,
                       status     VARCHAR(20)  NOT NULL,
                       created_at DATETIME     NOT NULL,
                       updated_at DATETIME     NOT NULL,
                       CONSTRAINT pk_users PRIMARY KEY (user_id),
                       CONSTRAINT uq_users_login_id UNIQUE (login_id),
                       CONSTRAINT chk_users_status CHECK (status IN ('ACTIVE', 'DORMANT', 'DELETED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. accounts (계좌)
CREATE TABLE accounts (
                          account_id     BIGINT         NOT NULL AUTO_INCREMENT,
                          user_id        BIGINT         NOT NULL,
                          bank_name      VARCHAR(50)    NOT NULL,
                          account_number VARCHAR(100)   NOT NULL,
                          account_name   VARCHAR(50)    NULL,
                          balance        DECIMAL(15, 2) NOT NULL DEFAULT 0,
                          status         VARCHAR(20)    NOT NULL,
                          CONSTRAINT pk_accounts PRIMARY KEY (account_id),
                          CONSTRAINT uq_accounts_account_number UNIQUE (account_number),
                          CONSTRAINT chk_accounts_status CHECK (status IN ('ACTIVE', 'INACTIVE', 'DELETED')),
                          CONSTRAINT fk_accounts_user_id_users
                              FOREIGN KEY (user_id) REFERENCES users (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. categories (카테고리)
CREATE TABLE categories (
                            category_id      BIGINT      NOT NULL AUTO_INCREMENT,
                            user_id          BIGINT      NOT NULL,
                            category_name    VARCHAR(50) COLLATE utf8mb4_bin NOT NULL,
                            transaction_type VARCHAR(20) NOT NULL,
                            created_at       DATETIME    NOT NULL,
                            CONSTRAINT pk_categories PRIMARY KEY (category_id),
                            CONSTRAINT uq_categories_user_id_category_name UNIQUE (user_id, category_name),
                            CONSTRAINT fk_categories_user_id_users
                                FOREIGN KEY (user_id) REFERENCES users (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. transfers (송금)
CREATE TABLE transfers (
                           transfer_id     BIGINT         NOT NULL AUTO_INCREMENT,
                           from_account_id BIGINT         NOT NULL,
                           to_account_id   BIGINT         NOT NULL,
                           amount          DECIMAL(15, 2) NOT NULL,
                           memo            VARCHAR(255)   NULL,
                           status          VARCHAR(20)    NOT NULL,
                           CONSTRAINT pk_transfers PRIMARY KEY (transfer_id),
                           CONSTRAINT fk_transfers_from_account_id_accounts
                               FOREIGN KEY (from_account_id) REFERENCES accounts (account_id),
                           CONSTRAINT fk_transfers_to_account_id_accounts
                               FOREIGN KEY (to_account_id) REFERENCES accounts (account_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. transactions (거래 내역)
CREATE TABLE transactions (
                              transaction_id   BIGINT         NOT NULL AUTO_INCREMENT,
                              account_id       BIGINT         NOT NULL,
                              category_id      BIGINT         NULL,
                              transfer_id      BIGINT         NULL,
                              transaction_type VARCHAR(20)    NOT NULL,
                              amount           DECIMAL(15, 2) NOT NULL,
                              memo             VARCHAR(255)   NULL,
                              transaction_at   DATETIME       NOT NULL,
                              is_fixed         BOOLEAN        NOT NULL DEFAULT FALSE,
                              CONSTRAINT pk_transactions PRIMARY KEY (transaction_id),
                              CONSTRAINT fk_transactions_account_id_accounts
                                  FOREIGN KEY (account_id) REFERENCES accounts (account_id),
                              CONSTRAINT fk_transactions_category_id_categories
                                  FOREIGN KEY (category_id) REFERENCES categories (category_id),
                              CONSTRAINT fk_transactions_transfer_id_transfers
                                  FOREIGN KEY (transfer_id) REFERENCES transfers (transfer_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. notices (공지사항)
CREATE TABLE notices (
                         notice_id  BIGINT       NOT NULL AUTO_INCREMENT,
                         admin_id   BIGINT       NOT NULL,
                         title      VARCHAR(200) NOT NULL,
                         content    TEXT         NOT NULL,
                         created_at DATETIME     NOT NULL,
                         updated_at DATETIME     NOT NULL,
                         CONSTRAINT pk_notices PRIMARY KEY (notice_id),
                         CONSTRAINT fk_notices_admin_id_users
                             FOREIGN KEY (admin_id) REFERENCES users (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;