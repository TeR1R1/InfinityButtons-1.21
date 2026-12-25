package net.larsmans.infinitybuttons;

import net.larsmans.infinitybuttons.block.custom.emergencybutton.SEBStateEnum;
import net.larsmans.infinitybuttons.block.custom.letterbutton.LetterButtonEnum;
import net.larsmans.infinitybuttons.config.AlarmEnum;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EnumSerializationTest {

    @Test
    void testLetterButtonEnumHas49UniqueNonEmptySerializedNames() {
        LetterButtonEnum[] values = LetterButtonEnum.values();
        assertEquals(49, values.length);

        Set<String> seen = new HashSet<>();
        for (LetterButtonEnum value : values) {
            String serializedName = value.getSerializedName();
            assertNotNull(serializedName);
            assertFalse(serializedName.isBlank(), "Blank serialized name for " + value);
            assertTrue(seen.add(serializedName), "Duplicate serialized name: " + serializedName);
        }
        assertEquals(49, seen.size());
    }

    @Test
    void testSebStateEnumHasUniqueNonEmptySerializedNames() {
        SEBStateEnum[] values = SEBStateEnum.values();
        assertEquals(3, values.length);

        Set<String> seen = new HashSet<>();
        for (SEBStateEnum value : values) {
            String serializedName = value.getSerializedName();
            assertNotNull(serializedName);
            assertFalse(serializedName.isBlank(), "Blank serialized name for " + value);
            assertTrue(seen.add(serializedName), "Duplicate serialized name: " + serializedName);
        }
        assertEquals(Set.of("open", "closed", "pressed"), seen);
    }

    @Test
    void testAlarmEnumHasExpectedConstants() {
        AlarmEnum[] values = AlarmEnum.values();
        assertEquals(2, values.length);

        Set<String> names = new HashSet<>();
        for (AlarmEnum value : values) {
            assertNotNull(value.name());
            assertFalse(value.name().isBlank());
            assertTrue(names.add(value.name()));
        }
        assertEquals(Set.of("RANGE", "GLOBAL"), names);
    }
}
