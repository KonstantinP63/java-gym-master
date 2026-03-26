package ru.yandex.practicum.gym;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.SortedMap;

import static org.junit.jupiter.api.Assertions.*;

class TimetableTest {
    private Timetable timetable;
    private Coach coach;
    private Coach coach2;
    private Group childGroup; // 60 мин
    private Group adultGroup; // 90 мин

    @BeforeEach
    void setUp() {
        timetable = new Timetable();
        coach = new Coach("Измайлов", "К", "В");
        coach2 = new Coach("Семенов", "В", "К");
        childGroup = new Group("Акробатика дети", Age.CHILD, 60);
        adultGroup = new Group("Йога взрослые", Age.ADULT, 90);
    }

    // --- БЛОК 1: ДОБАВЛЕНИЕ И ПРОВЕРКА НАЛОЖЕНИЙ ---

    @Test
    @DisplayName("Должен успешно добавить тренировку в пустое расписание")
    void shouldAddSessionToEmptyTimetable() {
        TrainingSession session = new TrainingSession(childGroup, coach, DayOfWeek.MONDAY, new TimeOfDay(10, 0));
        timetable.addNewTrainingSession(session);

        List<TrainingSession> found = timetable.getTrainingSessionsForDayAndTime(DayOfWeek.MONDAY, new TimeOfDay(10, 0));
        assertEquals(1, found.size());
        assertEquals(session, found.get(0));
    }

    @Test
    @DisplayName("Не должен добавлять тренировку, если она начинается до окончания предыдущей у того же тренера")
    void shouldNotAddWhenCoachHasNotFinishedPrevious() {
        // 10:00 - 11:00
        timetable.addNewTrainingSession(new TrainingSession(childGroup, coach, DayOfWeek.MONDAY, new TimeOfDay(10, 0)));

        // Попытка в 10:50 (наложение)
        TrainingSession overlapping = new TrainingSession(childGroup, coach, DayOfWeek.MONDAY, new TimeOfDay(10, 50));
        timetable.addNewTrainingSession(overlapping);

        assertTrue(timetable.getTrainingSessionsForDayAndTime(DayOfWeek.MONDAY, new TimeOfDay(10, 50)).isEmpty(),
                "Тренировка не должна была добавиться из-за пересечения с предыдущей");
    }

    @Test
    @DisplayName("Не должен добавлять тренировку, если она заканчивается после начала следующей у того же тренера")
    void shouldNotAddWhenCoachHasSessionRightAfter() {
        // Существующая: 15:00 - 16:00
        timetable.addNewTrainingSession(new TrainingSession(childGroup, coach, DayOfWeek.TUESDAY, new TimeOfDay(15, 0)));

        // Попытка добавить длинную в 14:30 (закончится в 16:00, перекрывает 15:00)
        TrainingSession longSession = new TrainingSession(adultGroup, coach, DayOfWeek.TUESDAY, new TimeOfDay(14, 30));
        timetable.addNewTrainingSession(longSession);

        assertTrue(timetable.getTrainingSessionsForDayAndTime(DayOfWeek.TUESDAY, new TimeOfDay(14, 30)).isEmpty(),
                "Тренировка не должна была добавиться из-за пересечения со следующей");
    }

    @Test
    @DisplayName("Должен разрешать разные тренировки в одно время для РАЗНЫХ тренеров")
    void shouldAllowDifferentCoachesAtSameTime() {
        TimeOfDay time = new TimeOfDay(12, 0);
        timetable.addNewTrainingSession(new TrainingSession(childGroup, coach, DayOfWeek.WEDNESDAY, time));
        timetable.addNewTrainingSession(new TrainingSession(adultGroup, coach2, DayOfWeek.WEDNESDAY, time));

        List<TrainingSession> sessions = timetable.getTrainingSessionsForDayAndTime(DayOfWeek.WEDNESDAY, time);
        assertEquals(2, sessions.size(), "В одно время может быть несколько тренировок у разных тренеров");
    }

    // --- БЛОК 2: ПОЛУЧЕНИЕ ДАННЫХ И СОРТИРОВКА ---

    @Test
    @DisplayName("Тренировки за день должны быть отсортированы хронологически")
    void shouldReturnSessionsSortedByTime() {
        timetable.addNewTrainingSession(new TrainingSession(childGroup, coach, DayOfWeek.FRIDAY, new TimeOfDay(20, 0)));
        timetable.addNewTrainingSession(new TrainingSession(childGroup, coach, DayOfWeek.FRIDAY, new TimeOfDay(8, 0)));
        timetable.addNewTrainingSession(new TrainingSession(childGroup, coach, DayOfWeek.FRIDAY, new TimeOfDay(14, 0)));

        SortedMap<TimeOfDay, List<TrainingSession>> result = timetable.getTrainingSessionsForDay(DayOfWeek.FRIDAY);

        assertEquals(new TimeOfDay(8, 0), result.firstKey());
        assertEquals(new TimeOfDay(20, 0), result.lastKey());
    }

    @Test
    @DisplayName("Метод getTrainingSessionsForDay должен возвращать пустую SortedMap, если занятий нет")
    void shouldReturnEmptyMapWhenNoSessions() {
        SortedMap<TimeOfDay, List<TrainingSession>> result = timetable.getTrainingSessionsForDay(DayOfWeek.SUNDAY);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // --- БЛОК 3: ФИЛЬТРАЦИЯ ПО ВОЗРАСТУ ---

    @Test
    @DisplayName("Должен возвращать только детские тренировки")
    void shouldFilterByChildAge() {
        timetable.addNewTrainingSession(new TrainingSession(childGroup, coach, DayOfWeek.THURSDAY, new TimeOfDay(10, 0)));
        timetable.addNewTrainingSession(new TrainingSession(adultGroup, coach2, DayOfWeek.THURSDAY, new TimeOfDay(11, 0)));

        List<TrainingSession> childrenOnly = timetable.getSessionsByAge(DayOfWeek.THURSDAY, Age.CHILD);

        assertEquals(1, childrenOnly.size());
        assertEquals(Age.CHILD, childrenOnly.get(0).getGroup().getAge());
    }

    // --- БЛОК 4: ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ ---

    @Test
    @DisplayName("Проверка конвертации времени в минуты")
    void testToMinutes() {
        assertEquals(0, timetable.toMinutes(new TimeOfDay(0, 0)));
        assertEquals(60, timetable.toMinutes(new TimeOfDay(1, 0)));
        assertEquals(1439, timetable.toMinutes(new TimeOfDay(23, 59)));
    }
}