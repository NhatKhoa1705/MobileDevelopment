package com.example.talent_k24411;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class BmiCalculatorTest {

    @Test
    public void calculateBmi_metric_returnsExpectedValue() {
        double bmi = MainActivity.calculateBmi(70.0, 175.0, true);
        assertEquals(22.86, bmi, 0.01);
    }

    @Test
    public void calculateBmi_imperial_returnsExpectedValue() {
        double bmi = MainActivity.calculateBmi(154.0, 69.0, false);
        assertEquals(22.74, bmi, 0.01);
    }

    @Test
    public void calculateBmi_nonPositive_throwsIllegalArgument() {
        assertThrows(IllegalArgumentException.class,
                () -> MainActivity.calculateBmi(0.0, 170.0, true));
        assertThrows(IllegalArgumentException.class,
                () -> MainActivity.calculateBmi(65.0, -10.0, false));
    }

    @Test
    public void classifyBmi_boundaries_matchExpectedCategories() {
        assertEquals(MainActivity.BmiCategory.UNDERWEIGHT, MainActivity.classifyBmi(18.4));
        assertEquals(MainActivity.BmiCategory.NORMAL, MainActivity.classifyBmi(18.5));
        assertEquals(MainActivity.BmiCategory.NORMAL, MainActivity.classifyBmi(24.9));
        assertEquals(MainActivity.BmiCategory.OVERWEIGHT, MainActivity.classifyBmi(25.0));
        assertEquals(MainActivity.BmiCategory.OVERWEIGHT, MainActivity.classifyBmi(29.9));
        assertEquals(MainActivity.BmiCategory.OBESE, MainActivity.classifyBmi(30.0));
    }

    @Test
    public void calculateHealthyWeight_metricAndImperial_returnsExpectedRange() {
        double minKg = MainActivity.calculateHealthyWeight(18.5, 175.0, true);
        double maxKg = MainActivity.calculateHealthyWeight(24.9, 175.0, true);
        assertEquals(56.66, minKg, 0.01);
        assertEquals(76.26, maxKg, 0.01);

        double minLbs = MainActivity.calculateHealthyWeight(18.5, 69.0, false);
        assertEquals(125.29, minLbs, 0.05);
    }

    @Test
    public void computeProgress_clampsWithinRange() {
        assertEquals(0, MainActivity.computeProgress(10.0));
        assertEquals(0, MainActivity.computeProgress(15.0));
        assertEquals(100, MainActivity.computeProgress(40.0));
        assertEquals(100, MainActivity.computeProgress(55.0));
    }
}
