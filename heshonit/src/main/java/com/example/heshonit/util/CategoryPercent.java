package com.example.heshonit.util;

import com.example.heshonit.data.CategoryTotal;

import java.util.List;

/**
 * אלגוריתם 2: אחוזי הקטגוריות לתרשים העוגה.
 * שיטת "השארית הגדולה ביותר" מבטיחה שהסכום הוא בדיוק 100%. הערכים במאיות האחוז (10000 = 100%).
 */
public final class CategoryPercent {
    private CategoryPercent() {}

    public static int[] compute(List<CategoryTotal> totals) {
        int n = totals.size();
        int[] percent = new int[n];
        long sum = 0;
        for (CategoryTotal t : totals) sum += t.total;
        if (sum <= 0) return percent;

        long[] remainder = new long[n];
        int assigned = 0;
        for (int i = 0; i < n; i++) {
            long scaled = totals.get(i).total * 10000;
            percent[i] = (int) (scaled / sum);
            remainder[i] = scaled % sum;
            assigned += percent[i];
        }
        for (int left = 10000 - assigned; left > 0; left--) {
            int best = 0;
            for (int i = 1; i < n; i++) {
                if (remainder[i] > remainder[best]) best = i;
            }
            percent[best]++;
            remainder[best] = -1;
        }
        return percent;
    }
}
