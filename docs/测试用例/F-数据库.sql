-- 使用应用账号在刚初始化的演示库执行。只读，不输出密码或哈希。
-- 第一组结果应全部“通过”。如有差异，查看第二组部门明细并确认是否修改过演示数据。
SET NAMES utf8mb4;
USE empdb;

WITH dept_stats AS (
    SELECT d.deptno, d.dname, d.loc, COUNT(e.empno) AS people,
           MIN(e.sal) AS low_sal, MAX(e.sal) AS high_sal, SUM(e.sal) AS total
    FROM dept d LEFT JOIN emp e ON e.deptno = d.deptno
    GROUP BY d.deptno, d.dname, d.loc
)
SELECT 'A 管理员' AS 检查项,
       IF(COUNT(*) = 1 AND SUM(user_id = 1 AND username = 'admin' AND status = 1
          AND `role` = 'ADMIN' AND real_name = '系统管理员'
          AND LEFT(password, 4) = '$2a$' AND CHAR_LENGTH(password) = 60) = 1, '通过', '检查数据') AS 结果
FROM sys_user
UNION ALL
SELECT 'B 工号和上下级', IF(MAX(empno) = 7934 AND SUM(mgr = 7566) = 4
       AND SUM(empno = 7566 AND ename = '李强' AND deptno = 20) = 1
       AND SUM(empno = 7369 AND ename = '张三' AND mgr = 7566) = 1, '通过', '检查数据')
FROM emp
UNION ALL
SELECT 'B 工资区间', IF(GROUP_CONCAT(ename ORDER BY empno) = '吴磊,高强', '通过', '检查数据')
FROM emp WHERE sal BETWEEN 10000 AND 16000
UNION ALL
SELECT 'C 部门和人数', IF(COUNT(*) = 4 AND
       GROUP_CONCAT(CONCAT(deptno, dname, loc, people) ORDER BY deptno) =
       '10财务部北京3,20研发部上海5,30销售部广州6,40运营部深圳0', '通过', '检查数据')
FROM dept_stats
UNION ALL
SELECT 'D 工资总览', IF(COUNT(*) = 14 AND COUNT(sal) = 14 AND ROUND(AVG(sal), 2) = 13071.43
       AND MAX(sal) = 35000 AND MIN(sal) = 6000 AND SUM(sal) = 183000, '通过', '检查数据')
FROM emp
UNION ALL
SELECT 'D 各部门工资', IF(COUNT(*) = 4 AND COUNT(CASE
         WHEN deptno = 10 AND total = 60800 AND low_sal = 6800 AND high_sal = 35000 THEN 1
         WHEN deptno = 20 AND total = 61500 AND low_sal = 6000 AND high_sal = 18000 THEN 1
         WHEN deptno = 30 AND total = 60700 AND low_sal = 6200 AND high_sal = 20000 THEN 1
         WHEN deptno = 40 AND people = 0 AND total IS NULL AND low_sal IS NULL AND high_sal IS NULL THEN 1
       END) = 4, '通过', '检查数据')
FROM dept_stats;

SELECT d.deptno, d.dname, d.loc, COUNT(e.empno) AS emp_count,
       ROUND(AVG(e.sal), 2) AS avg_sal, MAX(e.sal) AS max_sal,
       MIN(e.sal) AS min_sal, SUM(e.sal) AS total_sal
FROM dept d LEFT JOIN emp e ON e.deptno = d.deptno
GROUP BY d.deptno, d.dname, d.loc
ORDER BY d.deptno;
