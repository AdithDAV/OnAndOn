package com.fittrack.food;

import com.fittrack.common.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class FoodService {

    private final FoodEntryRepository repository;

    public FoodService(FoodEntryRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public FoodEntry create(FoodEntry entry) {
        entry.setId(null);
        entry.recalculateFromItems();
        return repository.save(entry);
    }

    @Transactional
    public FoodEntry update(long id, FoodEntry changes) {
        if (!repository.existsById(id)) {
            throw new NotFoundException("Meal " + id + " not found");
        }
        changes.setId(id);
        changes.recalculateFromItems();
        return repository.save(changes);
    }

    @Transactional(readOnly = true)
    public List<FoodEntry> forDate(LocalDate date) {
        return repository.findByDateOrderByIdAsc(date);
    }

    @Transactional
    public void delete(long id) {
        if (!repository.existsById(id)) {
            throw new NotFoundException("Meal " + id + " not found");
        }
        repository.deleteById(id);
    }
}
