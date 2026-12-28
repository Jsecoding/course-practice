-- 企业人事管理系统 · F 模块 | MySQL 8.4
-- 仅供隔离的课程演示库使用。重跑会删除并重建以下三张表，DDL 不可整体回滚。
-- 执行前核对实例、备份旧数据。已有业务库请按 docs/数据库设计.md 做增量迁移。
SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS empdb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE empdb;

-- 先删除引用方，建表和写数据时保持外键检查开启。
DROP TABLE IF EXISTS emp;
DROP TABLE IF EXISTS dept;
DROP TABLE IF EXISTS sys_user;

CREATE TABLE dept (
    deptno INT NOT NULL COMMENT '部门编号',
    dname  VARCHAR(20) NOT NULL COMMENT '部门名称',
    loc    VARCHAR(20) COMMENT '办公城市',
    PRIMARY KEY (deptno),
    CONSTRAINT chk_dept_no CHECK (deptno > 0),
    CONSTRAINT chk_dept_name CHECK (CHAR_LENGTH(TRIM(dname)) > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='部门';

CREATE TABLE emp (
    empno       INT NOT NULL COMMENT '工号，由员工模块指定或生成',
    ename       VARCHAR(20) NOT NULL COMMENT '姓名',
    job         VARCHAR(20) NOT NULL COMMENT '岗位',
    mgr         INT COMMENT '直属上级工号，无上级时为空',
    hiredate    DATE NOT NULL COMMENT '入职日期',
    sal         DECIMAL(7,2) COMMENT '月薪（元）',
    comm        DECIMAL(7,2) COMMENT '奖金（元）',
    deptno      INT NOT NULL COMMENT '所属部门编号',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (empno),
    KEY idx_emp_deptno (deptno),
    KEY idx_emp_mgr (mgr),
    KEY idx_emp_sal (sal),
    CONSTRAINT fk_emp_dept FOREIGN KEY (deptno) REFERENCES dept (deptno) ON DELETE RESTRICT,
    CONSTRAINT fk_emp_mgr FOREIGN KEY (mgr) REFERENCES emp (empno) ON DELETE RESTRICT,
    CONSTRAINT chk_emp_mgr CHECK (mgr <> empno),
    CONSTRAINT chk_emp_name CHECK (CHAR_LENGTH(TRIM(ename)) > 0),
    CONSTRAINT chk_emp_job CHECK (CHAR_LENGTH(TRIM(job)) > 0),
    CONSTRAINT chk_emp_sal CHECK (sal >= 0),
    CONSTRAINT chk_emp_comm CHECK (comm >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='员工';

CREATE TABLE sys_user (
    user_id     INT NOT NULL AUTO_INCREMENT,
    username    VARCHAR(50) NOT NULL COMMENT '登录名',
    password    VARCHAR(100) NOT NULL COMMENT 'BCrypt 哈希',
    real_name   VARCHAR(50) COMMENT '真实姓名',
    `role`      VARCHAR(20) NOT NULL COMMENT '角色',
    status      TINYINT NOT NULL DEFAULT 1 COMMENT '1 启用，0 禁用',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id),
    UNIQUE KEY uk_sys_user_username (username),
    CONSTRAINT chk_user_status CHECK (status IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统用户';

START TRANSACTION;

INSERT INTO dept (deptno, dname, loc) VALUES
    (10, '财务部', '北京'),
    (20, '研发部', '上海'),
    (30, '销售部', '广州'),
    (40, '运营部', '深圳');

-- 先总裁、再经理、最后下属。40 号部门留空，用于联调人数与空工资统计。
INSERT INTO emp (empno, ename, job, mgr, hiredate, sal, comm, deptno) VALUES
    (7839, '郑建国', '总裁',   NULL, '2018-11-17', 35000.00,    NULL, 10),
    (7566, '李强',   '经理',   7839, '2019-04-02', 18000.00,    NULL, 20),
    (7698, '陈军',   '经理',   7839, '2019-05-01', 20000.00,    NULL, 30),
    (7782, '周敏',   '经理',   7839, '2019-06-09', 19000.00,    NULL, 10),
    (7369, '张三',   '文员',   7566, '2026-01-15',  8000.00, 1000.00, 20),
    (7499, '赵四',   '销售员', 7698, '2021-02-20',  9000.00, 1500.00, 30),
    (7521, '王五',   '销售员', 7698, '2021-02-22',  8000.00, 1200.00, 30),
    (7654, '刘洋',   '销售员', 7698, '2021-09-28',  9500.00, 2000.00, 30),
    (7788, '吴磊',   '分析师', 7566, '2022-04-19', 14500.00,    NULL, 20),
    (7844, '孙悦',   '销售员', 7698, '2022-09-08',  8000.00,    0.00, 30),
    (7876, '胡伟',   '文员',   7566, '2023-05-23',  6000.00,    NULL, 20),
    (7900, '朱婷',   '文员',   7698, '2023-12-03',  6200.00,    NULL, 30),
    (7902, '高强',   '分析师', 7566, '2020-12-03', 15000.00,    NULL, 20),
    (7934, '林娜',   '文员',   7782, '2024-01-23',  6800.00,    NULL, 10);

INSERT INTO sys_user (username, password, real_name, `role`, status) VALUES
    ('admin', '$2a$10$SSLJ0qzL1wuarhAzEBV6YOO6a9wkY1Y3LFogG6NjsLlMMFQsyrK4m', '系统管理员', 'ADMIN', 1);

COMMIT;

-- 本地演示账号使用 MySQL 生成的认证串。Compose 已创建同名账号时保留原密码。
-- 授权只覆盖现有 Mapper 所需操作，不撤销容器或管理员已授予的权限。
CREATE USER IF NOT EXISTS 'emp_user'@'%'
    IDENTIFIED WITH caching_sha2_password AS 0x2441243030352406600517513F260C375E36327A442F4F1F252A04464661416A4151774C454E51673766614C6C3936755467346A462F48654966764F6D625859684B4F577A34;
GRANT SELECT, INSERT, UPDATE, DELETE ON empdb.dept TO 'emp_user'@'%';
GRANT SELECT, INSERT, UPDATE, DELETE ON empdb.emp TO 'emp_user'@'%';
GRANT SELECT ON empdb.sys_user TO 'emp_user'@'%';
