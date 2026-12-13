package com.fittrack.workout;

import com.fittrack.common.NotFoundException;
import com.fittrack.exercise.Equipment;
import com.fittrack.exercise.Exercise;
import com.fittrack.exercise.ExerciseCatalog;
import com.fittrack.exercise.ProgressionAdvisor;
import com.fittrack.exercise.SetResult;
import com.fittrack.exercise.SplitDay;
import com.fittrack.exercise.SuggestionService;
import com.fittrack.exercise.WorkoutPlan;
import com.fittrack.profile.ProfileService;
import com.fittrack.profile.WeightUnit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class WorkoutService {

    private final WorkoutSessionRepository sessions;
    private final WorkoutSetRepository sets;
    private final ExerciseCatalog catalog;
    private final SuggestionService suggestions;
    private final ProgressionAdvisor advisor;
    private final ProfileService profiles;

    public WorkoutService(WorkoutSessionRepository sessions, WorkoutSetRepository sets, ExerciseCatalog catalog,
                          SuggestionService suggestions, ProgressionAdvisor advisor, ProfileService profiles) {
        this.sessions = sessions;
        this.sets = sets;
        this.catalog = catalog;
        this.suggestions = suggestions;
        this.advisor = advisor;
        this.profiles = profiles;
    }

    @Transactional
    public WorkoutSession start(StartSessionRequest request) {
        WorkoutSession session = new WorkoutSession();
        session.setDate(request.date() == null ? LocalDate.now() : request.date());
        session.setSplitDay(request.splitDay());
        session.setNotes(request.notes());
        return sessions.save(session);
    }

    @Transactional(readOnly = true)
    public WorkoutSession get(long id) {
        return sessions.findById(id).orElseThrow(() -> new NotFoundException("Workout " + id + " not found"));
    }

    @Transactional(readOnly = true)
    public List<WorkoutSession> list(LocalDate from, LocalDate to) {
        return sessions.findByDateBetweenOrderByDateDescIdDesc(from, to);
    }

    @Transactional
    public WorkoutSet logSet(long sessionId, LogSetRequest request) {
        WorkoutSession session = get(sessionId);
        Exercise exercise = catalog.findById(request.exerciseId())
                .orElseThrow(() -> new IllegalArgumentException("Unknown exercise " + request.exerciseId()));
        WeightUnit unit = profiles.get().getWeightUnit();

        WorkoutSet set = new WorkoutSet();
        set.setExerciseId(exercise.id());
        set.setExerciseName(exercise.name());
        set.setReps(request.reps());
        set.setWeightKg(request.weight() == null ? null : unit.toKg(request.weight()));
        set.setDurationSec(request.durationSec());
        set.setSetNumber((int) session.getSets().stream()
                .filter(s -> s.getExerciseId().equals(exercise.id())).count() + 1);
        session.addSet(set);
        sessions.saveAndFlush(session);
        return set;
    }

    @Transactional
    public void deleteSet(long sessionId, long setId) {
        WorkoutSession session = get(sessionId);
        WorkoutSet target = session.getSets().stream().filter(s -> s.getId() == setId).findFirst()
                .orElseThrow(() -> new NotFoundException("Set " + setId + " not found"));
        session.getSets().remove(target);
        int n = 1;
        for (WorkoutSet s : session.getSets()) {
            if (s.getExerciseId().equals(target.getExerciseId())) {
                s.setSetNumber(n++);
            }
        }
    }

    @Transactional
    public WorkoutSession finish(long id) {
        WorkoutSession session = get(id);
        session.setEndedAt(Instant.now());
        return session;
    }

    @Transactional
    public void delete(long id) {
        sessions.delete(get(id));
    }

    @Transactional(readOnly = true)
    public TodayPlan plan(SplitDay requestedDay, Set<Equipment> equipment) {
        SplitDay last = sessions.findFirstBySplitDayNotNullOrderByDateDescIdDesc()
                .map(WorkoutSession::getSplitDay).orElse(null);
        SplitDay day = requestedDay != null ? requestedDay : SplitDay.next(last);
        WorkoutPlan plan = suggestions.plan(day, equipment);
        WeightUnit unit = profiles.get().getWeightUnit();

        List<PlannedExercise> planned = new ArrayList<>();
        for (Exercise exercise : plan.exercises()) {
            List<WorkoutSet> lastTime = lastSessionSets(exercise.id());
            List<SetResult> results = lastTime.stream()
                    .map(s -> new SetResult(s.getReps(), s.getWeightKg())).toList();
            planned.add(new PlannedExercise(exercise, advisor.advise(exercise, results, unit), lastTime));
        }
        return new TodayPlan(day, day.label(), last, planned, plan.missingRegions());
    }

    @Transactional(readOnly = true)
    public ExerciseHistory history(String exerciseId) {
        if (catalog.findById(exerciseId).isEmpty()) {
            throw new NotFoundException("Exercise " + exerciseId + " not found");
        }
        Map<Long, ExerciseHistory.Day> bySession = new LinkedHashMap<>();
        for (WorkoutSet set : sets.findByExerciseIdOrderBySessionDateDescSessionIdDescSetNumberAsc(exerciseId)) {
            WorkoutSession s = set.getSession();
            bySession.computeIfAbsent(s.getId(), k -> new ExerciseHistory.Day(s.getDate(), s.getId(), new ArrayList<>()))
                    .sets().add(set);
        }
        return new ExerciseHistory(exerciseId, List.copyOf(bySession.values()));
    }

    private List<WorkoutSet> lastSessionSets(String exerciseId) {
        List<ExerciseHistory.Day> days = history(exerciseId).sessions();
        return days.isEmpty() ? List.of() : days.getFirst().sets();
    }

    @Transactional(readOnly = true)
    public long countOn(LocalDate date) {
        return sessions.countByDate(date);
    }
}
