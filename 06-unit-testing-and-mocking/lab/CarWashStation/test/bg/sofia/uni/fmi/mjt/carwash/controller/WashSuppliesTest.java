package bg.sofia.uni.fmi.mjt.carwash.controller;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WashSuppliesTest {

    @Test
    void testConstructorWithValidArguments() {
        int waterLitres = 100;
        int shampooMl = 200;
        int waxMl = 50;

        WashSupplies supplies = new WashSupplies(waterLitres, shampooMl, waxMl);

        assertEquals(waterLitres, supplies.waterLitres(), "Water quantity should match the provided value");

        assertEquals(shampooMl, supplies.shampooMl(), "Shampoo quantity should match the provided value");

        assertEquals(waxMl, supplies.waxMl(), "Wax quantity should match the provided value");
    }

    @Test
    void testConstructorWithNegativeWaterLitres() {
        int waterLitres = -1;

        assertThrows(IllegalArgumentException.class, () -> new WashSupplies(waterLitres, 100, 50),
                "Constructor should reject a negative water quantity");
    }

    @Test
    void testConstructorWithNegativeShampooMl() {
        int shampooMl = -1;

        assertThrows(IllegalArgumentException.class, () -> new WashSupplies(50, shampooMl, 50),
                "Constructor should reject a negative shampoo quantity");
    }

    @Test
    void testConstructorWithNegativeWaxMl() {
        int waxMl = -1;

        assertThrows(IllegalArgumentException.class, () -> new WashSupplies(50, 100, waxMl),
                "Constructor should reject a negative wax quantity");
    }

    @Test
    void testConstructorWithAllZeroQuantities() {
        WashSupplies supplies = new WashSupplies(0, 0, 0);

        assertEquals(new WashSupplies(0, 0, 0), supplies,
                "Constructor should accept zero for all supply quantities");
    }

    @Test
    void testSuppliesWithSameComponentsAreEqual() {
        WashSupplies firstSupplies = new WashSupplies(100, 200, 50);
        WashSupplies secondSupplies = new WashSupplies(100, 200, 50);

        assertEquals(firstSupplies, secondSupplies,
                "Wash supplies with identical components should be equal");
    }

    @Test
    void testSuppliesWithDifferentComponentsAreNotEqual() {
        WashSupplies firstSupplies = new WashSupplies(100, 200, 50);
        WashSupplies secondSupplies = new WashSupplies(100, 150, 50);

        assertNotEquals(firstSupplies, secondSupplies,
                "Wash supplies with different quantities should not be equal");
    }
}