package com.hrms.common;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 薪资计算工具（简化版）
 * 个税采用月度速算扣除法，社保按（基本+岗位）* 10.5% 简化计算。
 * 真实生产环境需按国家最新社保基数与个税政策计算。
 */
public class SalaryCalculator {

    /** 个税速算扣除表（月度） */
    private static final BigDecimal[][] BRACKETS = {
            {new BigDecimal("3000"), new BigDecimal("0.03"), BigDecimal.ZERO},
            {new BigDecimal("12000"), new BigDecimal("0.10"), new BigDecimal("210")},
            {new BigDecimal("25000"), new BigDecimal("0.20"), new BigDecimal("1410")},
            {new BigDecimal("35000"), new BigDecimal("0.25"), new BigDecimal("2660")},
            {new BigDecimal("55000"), new BigDecimal("0.30"), new BigDecimal("4410")},
            {new BigDecimal("80000"), new BigDecimal("0.35"), new BigDecimal("7160")},
            {new BigDecimal("999999999"), new BigDecimal("0.45"), new BigDecimal("15160")}
    };

    private static final BigDecimal DEDUCTION = new BigDecimal("5000"); // 个税起征点

    /**
     * @param baseSalary     基本工资
     * @param postSalary     岗位工资
     * @param performance    绩效奖金
     * @param overtime       加班费
     * @param allowance      补贴
     * @param bonus          分红/奖金
     * @param otherDeduction 其他扣款
     * @param lateDeduction  迟到/缺勤扣款
     * @return {gross, socialSecurity, tax, otherDeduction, lateDeduction, actual}
     */
    public static Result compute(BigDecimal baseSalary, BigDecimal postSalary, BigDecimal performance,
                                 BigDecimal overtime, BigDecimal allowance, BigDecimal bonus,
                                 BigDecimal otherDeduction, BigDecimal lateDeduction) {
        BigDecimal base = nvl(baseSalary);
        BigDecimal post = nvl(postSalary);
        BigDecimal perf = nvl(performance);
        BigDecimal overtimePay = nvl(overtime);
        BigDecimal allow = nvl(allowance);
        BigDecimal bon = nvl(bonus);
        BigDecimal other = nvl(otherDeduction);
        BigDecimal late = nvl(lateDeduction);

        // 应发 = 基本+岗位+绩效+加班+补贴+分红
        BigDecimal gross = base.add(post).add(perf).add(overtimePay).add(allow).add(bon);
        // 社保按（基本+岗位）*10.5%
        BigDecimal social = base.add(post).multiply(new BigDecimal("0.105")).setScale(2, RoundingMode.HALF_UP);
        // 应纳税所得额 = 应发 - 社保 - 起征点
        BigDecimal taxable = gross.subtract(social).subtract(DEDUCTION);
        BigDecimal tax = BigDecimal.ZERO;
        if (taxable.compareTo(BigDecimal.ZERO) > 0) {
            for (BigDecimal[] b : BRACKETS) {
                if (taxable.compareTo(b[0]) <= 0) {
                    tax = taxable.multiply(b[1]).subtract(b[2]).setScale(2, RoundingMode.HALF_UP);
                    if (tax.compareTo(BigDecimal.ZERO) < 0) tax = BigDecimal.ZERO;
                    break;
                }
            }
        }
        // 实发 = 应发 - 社保 - 个税 - 其他扣款 - 迟到扣款
        BigDecimal actual = gross.subtract(social).subtract(tax).subtract(other).subtract(late);

        Result r = new Result();
        r.gross = gross;
        r.socialSecurity = social;
        r.tax = tax;
        r.otherDeduction = other;
        r.lateDeduction = late;
        r.actual = actual;
        return r;
    }

    private static BigDecimal nvl(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }

    public static class Result {
        public BigDecimal gross;
        public BigDecimal socialSecurity;
        public BigDecimal tax;
        public BigDecimal otherDeduction;
        public BigDecimal lateDeduction;
        public BigDecimal actual;
    }
}
