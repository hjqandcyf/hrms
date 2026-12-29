-- ============================================================
-- 考勤模块补充数据脚本（最近3个月）
-- 数据库：hrms
-- 作用：为 hr_attendance 补充 2026-06-18 至当前日期中缺失的
--       工作日考勤记录（在职/试用员工），不影响已有记录。
-- 规则与 DataInitializer.seedAttendance() 保持一致：
--   状态分布：正常约85% / 迟到约4% / 早退约4% / 请假约4% / 缺勤约3%
--   迟到：上班 09:01~09:09，下班 17:00~19:59
--   早退：上班 08:20~08:55，下班 16:00~17:40
--   正常：上班 08:20~08:55，下班 17:00~19:59
--   缺勤/请假：无打卡时间；请假备注为“事假”
--   工作时长 = (下班 - 上班) 分钟 / 60，保留1位小数
-- 说明：全部字段先物化到临时表，再计算工作时长，
--       保证同一条记录的打卡时间与工作时长一致。
-- 可重复执行：已存在 (employee_id, date) 的记录会被跳过。
-- ============================================================

SET NAMES utf8mb4;

-- 第1步：生成 员工×工作日 清单并固定随机数
DROP TEMPORARY TABLE IF EXISTS tmp_att_base;
CREATE TEMPORARY TABLE tmp_att_base AS
SELECT
    e.id AS employee_id,
    dt.d,
    RAND() AS r
FROM (
    WITH RECURSIVE dates AS (
        SELECT DATE('2026-06-18') AS d
        UNION ALL
        SELECT DATE_ADD(d, INTERVAL 1 DAY) FROM dates WHERE d < CURDATE()
    )
    SELECT d FROM dates
) dt
JOIN hr_employee e ON e.status IN ('在职', '试用')
WHERE DAYOFWEEK(dt.d) NOT IN (1, 7)
  AND NOT EXISTS (
      SELECT 1 FROM hr_attendance a
      WHERE a.employee_id = e.id AND a.date = dt.d
  );

-- 第2步：根据固定随机数生成考勤字段并物化
DROP TEMPORARY TABLE IF EXISTS tmp_att_full;
CREATE TEMPORARY TABLE tmp_att_full AS
SELECT
    base.employee_id,
    base.d,
    CASE
        WHEN base.r < 0.03 THEN NULL
        WHEN base.r < 0.07 THEN NULL
        WHEN base.r < 0.11 THEN CONCAT('09:0', FLOOR(1 + RAND() * 9))
        WHEN base.r < 0.15 THEN CONCAT('08:', LPAD(FLOOR(20 + RAND() * 36), 2, '0'))
        ELSE CONCAT('08:', LPAD(FLOOR(20 + RAND() * 36), 2, '0'))
    END AS check_in,
    CASE
        WHEN base.r < 0.03 THEN NULL
        WHEN base.r < 0.07 THEN NULL
        WHEN base.r < 0.11 THEN CONCAT(LPAD(FLOOR(17 + RAND() * 3), 2, '0'), ':', LPAD(FLOOR(RAND() * 60), 2, '0'))
        WHEN base.r < 0.15 THEN CONCAT(LPAD(FLOOR(16 + RAND() * 2), 2, '0'), ':', LPAD(FLOOR(RAND() * 41), 2, '0'))
        ELSE CONCAT(LPAD(FLOOR(17 + RAND() * 3), 2, '0'), ':', LPAD(FLOOR(RAND() * 60), 2, '0'))
    END AS check_out,
    CASE
        WHEN base.r < 0.03 THEN '缺勤'
        WHEN base.r < 0.07 THEN '请假'
        WHEN base.r < 0.11 THEN '迟到'
        WHEN base.r < 0.15 THEN '早退'
        ELSE '正常'
    END AS status,
    CASE WHEN base.r >= 0.03 AND base.r < 0.07 THEN '事假' ELSE NULL END AS remark
FROM tmp_att_base base;

-- 第3步：基于物化字段计算工作时长并插入
INSERT INTO hr_attendance (employee_id, date, check_in, check_out, work_hours, status, remark)
SELECT
    employee_id,
    d,
    check_in,
    check_out,
    CASE
        WHEN check_in IS NULL OR check_out IS NULL THEN NULL
        ELSE ROUND(TIMESTAMPDIFF(MINUTE,
            STR_TO_DATE(check_in, '%H:%i'),
            STR_TO_DATE(check_out, '%H:%i')) / 60.0, 1)
    END AS work_hours,
    status,
    remark
FROM tmp_att_full;

DROP TEMPORARY TABLE IF EXISTS tmp_att_full;
DROP TEMPORARY TABLE IF EXISTS tmp_att_base;
