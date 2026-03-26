package ru.yandex.practicum.gym;

import java.util.*;

public class Timetable {

    //Расписание тренировок
    private final Map <DayOfWeek, SortedMap<TimeOfDay, List<TrainingSession>>> timetable =
              new EnumMap<>(DayOfWeek.class);

    //Добавление новой тренировки в расписание.
    public void addNewTrainingSession(TrainingSession newSession) {
        Coach coachDay = newSession.getCoach();
        Group groupDay = newSession.getGroup();
        DayOfWeek dayOfWeek = newSession.getDayOfWeek();
        TimeOfDay newTimeOfDay = newSession.getTimeOfDay();

        //Получаем список тренировок в определённый день или создаём его.
        SortedMap<TimeOfDay, List<TrainingSession>> daySchedule =
        timetable.computeIfAbsent(dayOfWeek, d -> new TreeMap<>());

        //Получаем ключ меньший чем у входящей тренировки.
        TimeOfDay smallerKey = ((TreeMap<TimeOfDay, List<TrainingSession>>) daySchedule).floorKey(newTimeOfDay);
        if (smallerKey != null) {
            for (TrainingSession smallerTraining : daySchedule.get(smallerKey)) {
                //Если тренер найден, проверяем, успеет ди он закончить предыдущую тренировку до начала новой.
                int smallerTrainingEnd = toMinutes(smallerKey) + smallerTraining.getGroup().getDuration();
                if (smallerTraining.getCoach().equals(coachDay) && smallerTrainingEnd > toMinutes(newTimeOfDay)) {
                    System.out.println("Предыдущее занятие тренера заканчивается позже, чем начинается новое.");
                    return;
                }
            }
        }
        //Получаем ключ больший чем у входящей тренировки
        TimeOfDay largerKey = ((TreeMap<TimeOfDay, List<TrainingSession>>) daySchedule).higherKey(newTimeOfDay);
        if (largerKey != null) {
            for (TrainingSession largerTraining : daySchedule.get(largerKey)) {
                int newTimeOfDayEnd = toMinutes(newTimeOfDay) + groupDay.getDuration();
                if (largerTraining.getCoach().equals(coachDay) &&
                        toMinutes(largerTraining.getTimeOfDay()) < newTimeOfDayEnd) {
                    System.out.println("Следующее занятие тренера начинается раньше, чем заканчивается новое.");
                    return;
                }
            }
        }

        //При соблюдении условий добавляем тренировку.
                //Получаем список тренировок в определённое время или создаём его
                daySchedule.computeIfAbsent(newTimeOfDay, t -> new ArrayList<>()).add(newSession);
    }

    //Получение всех тренировок за конкретный день недели, упорядоченных по времени начала.
    public SortedMap<TimeOfDay, List<TrainingSession>> getTrainingSessionsForDay(DayOfWeek dayOfWeek) {
        //как реализовать, тоже непонятно, но сложность должна быть О(1)
        return timetable.getOrDefault(dayOfWeek, Collections.emptySortedMap());
    }

    //Получение всех тренировок за конкретный день недели в зависимости от возраста.
    public List<TrainingSession> getSessionsByAge(DayOfWeek dayOfWeek, Age requiredAge) {
        return getTrainingSessionsForDay(dayOfWeek).values().stream()
                .flatMap(List::stream)
                .filter(s -> s.getGroup().getAge() == requiredAge)
                .toList();
    }

    //Получение всех тренировок за конкретный день недели, начинающихся в конкретное время.
    public List<TrainingSession> getTrainingSessionsForDayAndTime(DayOfWeek dayOfWeek, TimeOfDay timeOfDay) {
        //как реализовать, тоже непонятно, но сложность должна быть О(1)
        return timetable.getOrDefault(dayOfWeek, Collections.emptySortedMap())
                .getOrDefault(timeOfDay, Collections.emptyList());
    }

    //Получение начала тренировки в минутах
    public int toMinutes(TimeOfDay time) {
        return time.getHours() * 60 + time.getMinutes();
    }

    //Подсчёт занятий тренеров в неделю
    public List<CounterOfTrainings> getCountByCoaches() {
        Map<Coach, Integer> counts = new HashMap<>();

        // Собираем все тренировки из всех дней недели
        for (SortedMap<TimeOfDay, List<TrainingSession>> daySchedule : timetable.values()) {
            for (List<TrainingSession> sessions : daySchedule.values()) {
                for (TrainingSession session : sessions) {
                    Coach coach = session.getCoach();
                    // Увеличиваем счетчик для тренера
                    counts.put(coach, counts.getOrDefault(coach, 0) + 1);
                }
            }
        }

        // 2. Создаем список объектов для сортировки
        List<CounterOfTrainings> result = new ArrayList<>();
        for (Map.Entry<Coach, Integer> entry : counts.entrySet()) {
            result.add(new CounterOfTrainings(entry.getKey(), entry.getValue()));
        }

        // 3. Сортируем (используя Comparable внутри CounterOfTrainings)
        Collections.sort(result);

        return result;
    }
}
