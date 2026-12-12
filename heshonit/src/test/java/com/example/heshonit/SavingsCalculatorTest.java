package com.example.heshonit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.example.heshonit.data.CategoryTotal;
import com.example.heshonit.util.CategoryPercent;
import com.example.heshonit.util.GoalMath;
import com.example.heshonit.util.SavingsCalculator;

import org.junit.Test;
import java.util.ArrayList;
import java.util.List;

public class SavingsCalculatorTest {

    @Test
    public void positiveSavings() {
        SavingsCalculator.Result r = SavingsCalculator.calculate(450000, 198000);
        assertEquals(252000, r.netSavings);
        assertTrue(r.addToGoal);
    }

    @Test
    public void negativeSavingsWarnsAndSkipsGoal() {
        SavingsCalculator.Result r = SavingsCalculator.calculate(100000, 130000);
        assertEquals(-30000, r.netSavings);
        assertFalse(r.addToGoal);
        assertNotNull(r.warning);
    }

    @Test
    public void percentagesSumTo100() {
        List<CategoryTotal> l = new ArrayList<>();
        for (long v : new long[]{100, 100, 100}) {
            CategoryTotal t = new CategoryTotal();
            t.category = "x";
            t.total = v;
            l.add(t);
        }
        int sum = 0;
        for (int p : CategoryPercent.compute(l)) sum += p;
        assertEquals(10000, sum);
    }

    @Test
    public void goalProgressCappedAt100() {
        assertEquals(50, GoalMath.percent(5000, 10000));
        assertEquals(100, GoalMath.percent(20000, 10000));
        assertEquals(0, GoalMath.percent(100, 0));
    }
}
