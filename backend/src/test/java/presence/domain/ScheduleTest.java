package presence.domain;

import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;

import static java.time.DayOfWeek.*;
import static org.junit.jupiter.api.Assertions.*;

class ScheduleTest {

    private static final LocalDate A_MONDAY = LocalDate.of(2027, 1, 4);
    private static final LocalDate A_SATURDAY = LocalDate.of(2027, 1, 9);

    @Test
    void nightSlotEndsTheNextDay() {
        assertEquals(Duration.ofHours(7), TimeSlot.of("08:00", "15:00").duration());
        assertEquals(Duration.ofHours(10), TimeSlot.of("22:00", "08:00").duration());
        assertEquals(Duration.ofHours(24), TimeSlot.of("08:00", "08:00").duration());
    }

    @Test
    void officeWorksFromMondayToFriday() {
        Schedule office = office(TimeSlot.of("08:00", "15:00"));

        assertEquals(List.of(TimeSlot.of("08:00", "15:00")), office.slotsOn(A_MONDAY));
        assertTrue(office.slotsOn(A_SATURDAY).isEmpty());
    }

    @Test
    void restaurantHasTwoSlotsInOrder() {
        Schedule restaurant = split(Map.of(
                SATURDAY, List.of(TimeSlot.of("20:00", "00:00"), TimeSlot.of("12:00", "16:00"))));

        assertEquals(List.of(TimeSlot.of("12:00", "16:00"), TimeSlot.of("20:00", "00:00")),
                restaurant.slotsOn(A_SATURDAY));
        assertTrue(restaurant.slotsOn(A_MONDAY).isEmpty());
    }

    @Test
    void rejectsOverlappingSlots() {
        assertThrows(IllegalArgumentException.class, () -> split(Map.of(
                MONDAY, List.of(TimeSlot.of("12:00", "16:00"), TimeSlot.of("15:00", "20:00")))));

        // el tramo del domingo acaba el lunes a las 10:00
        assertThrows(IllegalArgumentException.class, () -> split(Map.of(
                SUNDAY, List.of(TimeSlot.of("22:00", "10:00")),
                MONDAY, List.of(TimeSlot.of("09:00", "14:00")))));
    }

    private static Schedule office(TimeSlot slot) {
        Map<DayOfWeek, TimeSlot> week = new EnumMap<>(DayOfWeek.class);
        EnumSet.range(MONDAY, FRIDAY).forEach(day -> week.put(day, slot));
        return new ContinuousSchedule("1", "Oficina", Duration.ofMinutes(10), week);
    }

    private static Schedule split(Map<DayOfWeek, List<TimeSlot>> week) {
        return new SplitSchedule("2", "Restaurante", Duration.ofMinutes(5), week);
    }
}
