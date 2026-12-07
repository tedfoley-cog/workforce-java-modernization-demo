import com.globex.workforce.model.Employee;
import com.globex.workforce.service.LeaveAccrualService;
import com.globex.workforce.service.PayrollCalculator;
import com.globex.workforce.util.DateUtils;

import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Captures golden-master outputs from the LEGACY (Java 8) business logic so the
 * modern app's JUnit 5 suite can assert behavioural equivalence row-by-row.
 *
 * Compile and run against legacy-app/target/classes with JDK 8 (see capture-golden.sh).
 */
public class LegacyGoldenMaster {

    public static void main(String[] args) throws Exception {
        String outDir = args[0];
        writePayroll(outDir + "/payroll-golden.csv");
        writeTenure(outDir + "/tenure-golden.csv");
    }

    private static void writePayroll(String path) throws Exception {
        PayrollCalculator calc = new PayrollCalculator();
        Set<BigDecimal> salaries = new LinkedHashSet<BigDecimal>();
        for (int s = 0; s <= 400000; s += 250) {
            salaries.add(new BigDecimal(s).setScale(2));
        }
        long[] thresholds = {11000, 44725, 95375, 182100};
        for (long t : thresholds) {
            for (int delta = -48; delta <= 48; delta++) {
                salaries.add(new BigDecimal(t).add(new BigDecimal(delta).movePointLeft(2)).setScale(2));
            }
        }
        Random rnd = new Random(20261207L);
        for (int i = 0; i < 2500; i++) {
            salaries.add(new BigDecimal(rnd.nextInt(40000000)).movePointLeft(2));
        }
        PrintWriter out = writer(path);
        out.println("annual_salary,gross,social_contribution,income_tax,net");
        for (BigDecimal salary : salaries) {
            BigDecimal gross = calc.grossForPeriod(salary);
            out.println(salary.toPlainString() + "," + gross.toPlainString() + ","
                    + calc.socialContribution(gross).toPlainString() + ","
                    + calc.incomeTax(gross).toPlainString() + ","
                    + calc.netForPeriod(salary).toPlainString());
        }
        out.close();
        System.out.println("payroll rows: " + salaries.size());
    }

    private static void writeTenure(String path) throws Exception {
        LeaveAccrualService accrual = new LeaveAccrualService();
        List<String> hires = new ArrayList<String>();
        Calendar c = Calendar.getInstance();
        c.setTime(DateUtils.parseIsoDate("2010-01-01"));
        while (c.get(Calendar.YEAR) < 2027) {
            hires.add(DateUtils.formatIsoDate(c.getTime()));
            c.add(Calendar.DAY_OF_MONTH, 17);
        }
        String[] edgeHires = {"2016-01-31", "2016-02-29", "2019-08-31", "2020-02-29", "2023-03-12", "2024-11-03", "2026-12-07"};
        for (String h : edgeHires) {
            hires.add(h);
        }
        String[] asOfs = {"2024-02-28", "2024-02-29", "2024-03-01", "2024-03-10", "2024-03-31", "2024-11-03",
                "2025-01-31", "2025-02-28", "2026-06-30", "2026-12-07", "2026-12-31", "2009-06-01"};
        PrintWriter out = writer(path);
        out.println("hire_date,as_of,months_of_service,accrued_vacation_days");
        int rows = 0;
        for (String h : hires) {
            Employee e = new Employee();
            Date hire = DateUtils.parseIsoDate(h);
            e.setHireDate(hire);
            for (String a : asOfs) {
                Date asOf = DateUtils.parseIsoDate(a);
                out.println(h + "," + a + "," + DateUtils.monthsOfService(hire, asOf) + ","
                        + accrual.accruedVacationDays(e, asOf));
                rows++;
            }
        }
        out.close();
        System.out.println("tenure rows: " + rows);
    }

    private static PrintWriter writer(String path) throws Exception {
        return new PrintWriter(new OutputStreamWriter(new FileOutputStream(path), StandardCharsets.UTF_8));
    }
}
