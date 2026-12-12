package com.example.heshonit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.example.heshonit.util.Forecast;

import org.junit.Test;

import java.util.Arrays;

public class ForecastTest {

    @Test
    public void linearTrendContinues() {
        Forecast.Model m = Forecast.fit(Arrays.asList(1, 2, 3), Arrays.asList(1000L, 2000L, 3000L));
        assertEquals(4000, m.predict(4));
    }

    @Test
    public void neverNegative() {
        Forecast.Model m = Forecast.fit(Arrays.asList(1, 2), Arrays.asList(5000L, 1000L));
        assertEquals(0, m.predict(5));
    }

    @Test
    public void needsTwoMonths() {
        assertNull(Forecast.fit(Arrays.asList(1), Arrays.asList(1000L)));
    }

    @Test
    public void monthIndexCrossesYears() {
        assertEquals(1, Forecast.monthIndex("2027-01") - Forecast.monthIndex("2026-12"));
    }
}
