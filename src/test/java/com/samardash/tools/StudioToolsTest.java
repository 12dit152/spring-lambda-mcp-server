package com.samardash.tools;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StudioToolsTest {
    private final StudioTools tools = new StudioTools();

    @Test void returnsFiveDistinctHexColours() {
        var palette = tools.palette();
        assertEquals(5, palette.colors().stream().distinct().count());
        assertTrue(palette.colors().stream().allMatch(c -> c.matches("#[0-9A-F]{6}")));
    }

    @Test void returnsEveryDieAndTheirSum() {
        var roll = tools.rollDice(12, 100);
        assertEquals(12, roll.rolls().size());
        assertTrue(roll.rolls().stream().allMatch(value -> value >= 1 && value <= 100));
        assertEquals(roll.rolls().stream().mapToInt(Integer::intValue).sum(), roll.total());
    }

    @Test void rejectsOutOfRangeDice() {
        for (int count : new int[]{0, 13}) assertThrows(IllegalArgumentException.class, () -> tools.rollDice(count, 6));
        for (int sides : new int[]{1, 101}) assertThrows(IllegalArgumentException.class, () -> tools.rollDice(2, sides));
    }
}
