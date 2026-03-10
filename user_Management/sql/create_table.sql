-- =============================================================
-- AIPO User Management - Database Script
-- Schema: CHÍNH XÁC theo new_table.txt
-- MySQL 5.7+ / 8.0+
-- =============================================================

CREATE DATABASE IF NOT EXISTS aipo_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE aipo_db;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS turbine_user;
DROP TABLE IF EXISTS turbine_group;
DROP TABLE IF EXISTS eip_m_post;
DROP TABLE IF EXISTS eip_m_position;
DROP TABLE IF EXISTS eip_m_company;
SET FOREIGN_KEY_CHECKS = 1;

-- =============================================================
-- 1. eip_m_company
-- =============================================================
CREATE TABLE eip_m_company (
  company_id          INT NOT NULL,
  company_name        VARCHAR(64)  NOT NULL,
  company_name_kana   VARCHAR(64),
  zipcode             VARCHAR(8),
  address             VARCHAR(64),
  telephone           VARCHAR(15),
  fax_number          VARCHAR(15),
  url                 VARCHAR(99),
  ipaddress           VARCHAR(99),
  port                INT,
  ipaddress_internal  VARCHAR(99),
  port_internal       INT,
  create_date         DATE,
  update_date         TIMESTAMP NULL,
  PRIMARY KEY (company_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================================
-- 2. turbine_group
-- =============================================================
CREATE TABLE turbine_group (
  group_id          INT NOT NULL,
  group_name        VARCHAR(99) NOT NULL,
  objectdata        BLOB,
  owner_id          INT,
  group_alias_name  VARCHAR(99),
  public_flag       CHAR(1),
  PRIMARY KEY (group_id),
  UNIQUE KEY turbine_group_group_name_key (group_name),
  UNIQUE KEY turbine_group_owner_id_group_alias_name_key (owner_id, group_alias_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================================
-- 3. eip_m_post
-- =============================================================
CREATE TABLE eip_m_post (
  post_id       INT NOT NULL,
  company_id    INT NOT NULL,
  post_name     VARCHAR(64) NOT NULL,
  zipcode       VARCHAR(8),
  address       VARCHAR(64),
  in_telephone  VARCHAR(15),
  out_telephone VARCHAR(15),
  fax_number    VARCHAR(15),
  group_name    VARCHAR(99),
  sort          INT,
  create_date   DATE,
  update_date   TIMESTAMP NULL,
  PRIMARY KEY (post_id),
  UNIQUE KEY eip_m_post_group_name_key (group_name),
  CONSTRAINT fk_post_company FOREIGN KEY (company_id) REFERENCES eip_m_company(company_id),
  CONSTRAINT fk_post_group   FOREIGN KEY (group_name) REFERENCES turbine_group(group_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================================
-- 4. eip_m_position
-- =============================================================
CREATE TABLE eip_m_position (
  position_id   INT NOT NULL,
  position_name VARCHAR(64) NOT NULL,
  sort          INT,
  create_date   DATE,
  update_date   TIMESTAMP NULL,
  PRIMARY KEY (position_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================================
-- 5. turbine_user
-- =============================================================
CREATE TABLE turbine_user (
  user_id                   INT NOT NULL,
  login_name                VARCHAR(32)  NOT NULL,
  password_value            VARCHAR(200) NOT NULL,
  first_name                VARCHAR(99)  NOT NULL,
  last_name                 VARCHAR(99)  NOT NULL,
  email                     VARCHAR(99),
  confirm_value             VARCHAR(99),
  modified                  TIMESTAMP NULL,
  created                   TIMESTAMP NULL,
  last_login                TIMESTAMP NULL,
  disabled                  CHAR(1),
  objectdata                BLOB,
  password_changed          TIMESTAMP NULL,
  company_id                INT,
  position_id               INT,
  in_telephone              VARCHAR(15),
  out_telephone             VARCHAR(15),
  cellular_phone            VARCHAR(15),
  cellular_mail             VARCHAR(99),
  cellular_uid              VARCHAR(99),
  first_name_kana           VARCHAR(99),
  last_name_kana            VARCHAR(99),
  photo                     BLOB,
  has_photo                 VARCHAR(1)   DEFAULT 'F',
  photo_modified            TIMESTAMP NULL,
  photo_smartphone          BLOB,
  has_photo_smartphone      VARCHAR(1)   DEFAULT 'F',
  photo_modified_smartphone TIMESTAMP NULL,
  tutorial_forbid           VARCHAR(1)   DEFAULT 'F',
  migrate_version           INT NOT NULL DEFAULT 0,
  created_user_id           INT,
  updated_user_id           INT,
  PRIMARY KEY (user_id),
  UNIQUE KEY turbine_user_login_name_key (login_name),
  CONSTRAINT fk_user_company  FOREIGN KEY (company_id)  REFERENCES eip_m_company(company_id),
  CONSTRAINT fk_user_position FOREIGN KEY (position_id) REFERENCES eip_m_position(position_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================================
-- SAMPLE DATA
-- =============================================================

-- Công ty
INSERT INTO eip_m_company
  (company_id, company_name, company_name_kana, zipcode, address, telephone, create_date)
VALUES
  (1, 'AIPO Corporation', 'アイポコーポレーション', '100-0001', 'Tokyo, Japan', '03-1234-5678', CURDATE());

-- Nhóm (cần có trước khi insert eip_m_post)
INSERT INTO turbine_group (group_id, group_name, public_flag) VALUES
  (1, 'development', 'T'),
  (2, 'human-resources', 'T'),
  (3, 'sales', 'T'),
  (4, 'management', 'T');

-- Phòng ban
INSERT INTO eip_m_post
  (post_id, company_id, post_name, group_name, sort, create_date)
VALUES
  (1, 1, 'Development Team',  'development',     1, CURDATE()),
  (2, 1, 'Human Resources',   'human-resources', 2, CURDATE()),
  (3, 1, 'Sales Team',        'sales',           3, CURDATE()),
  (4, 1, 'Management',        'management',      4, CURDATE());

-- Chức vụ
INSERT INTO eip_m_position (position_id, position_name, sort, create_date) VALUES
  (1, 'General Employee', 1, CURDATE()),
  (2, 'Team Leader',      2, CURDATE()),
  (3, 'Manager',          3, CURDATE()),
  (4, 'Director',         4, CURDATE()),
  (5, 'CEO',              5, CURDATE());

-- Người dùng mẫu
-- password_value = BCrypt của "password"
-- company_id = 1 (AIPO Corporation) -> user thuộc Development Team (post_id=1)
-- confirm_value = 'ADMIN' -> workaround đánh dấu admin (schema không có is_admin)
INSERT INTO turbine_user
  (user_id, login_name, password_value, first_name, last_name,
   first_name_kana, last_name_kana, email, out_telephone, in_telephone,
   company_id, position_id, disabled, confirm_value,
   has_photo, tutorial_forbid, migrate_version, created, modified)
VALUES
  (1, 'admin',
   '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
   'Admin', 'System', 'アドミン', 'システム',
   'admin@aipo.com', '03-0000-0001', '001',
   1, 3, 'F', 'ADMIN', 'F', 'F', 0, NOW(), NOW()),

  (2, 'tanaka.taro',
   '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
   'Taro', 'Tanaka', 'タロウ', 'タナカ',
   'tanaka@aipo.com', '03-1111-0001', '101',
   1, 2, 'F', NULL, 'F', 'F', 0, NOW(), NOW()),

  (3, 'yamada.hanako',
   '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
   'Hanako', 'Yamada', 'ハナコ', 'ヤマダ',
   'yamada@aipo.com', '03-2222-0001', '201',
   1, 1, 'F', NULL, 'F', 'F', 0, NOW(), NOW()),

  (4, 'sato.ichiro',
   '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
   'Ichiro', 'Sato', 'イチロウ', 'サトウ',
   'sato@aipo.com', '03-3333-0001', '301',
   1, 1, 'T', NULL, 'F', 'F', 0, NOW(), NOW()); -- disabled = 'T'

-- =============================================================
-- Kiểm tra dữ liệu
-- =============================================================
SELECT
    u.user_id,
    u.login_name,
    CONCAT(u.last_name, ' ', u.first_name)  AS full_name,
    p.post_name                              AS department,
    pos.position_name                        AS position,
    u.disabled,
    CASE WHEN u.confirm_value = 'ADMIN' THEN 'Yes' ELSE 'No' END AS is_admin
FROM turbine_user u
LEFT JOIN eip_m_company  c   ON u.company_id  = c.company_id
LEFT JOIN eip_m_post     p   ON c.company_id  = p.company_id AND p.sort = 1
LEFT JOIN eip_m_position pos ON u.position_id = pos.position_id
ORDER BY u.user_id;
