package edu.university.enrollment.service;

import edu.university.enrollment.model.ExternalAuditor;
import edu.university.enrollment.model.GraduateStudent;
import edu.university.enrollment.model.InternationalExchangeStudent;
import edu.university.enrollment.model.RegularUndergrad;
import edu.university.enrollment.model.TeachingAssistant;
import edu.university.enrollment.model.UniversityPerson;
import edu.university.enrollment.model.VisaStatus;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Service layer managing the university person registry and administrative operations.
 * Separates data persistence and lookup logic from console presentation (SRP).
 */
public class UniversityRegistryService {
    private final List<UniversityPerson> records;

    public UniversityRegistryService() {
        this.records = new ArrayList<>();
    }

    /**
     * Populates the registry with the same five initial records as the legacy system.
     */
    public void seedDefaultRecords() {
        register(new RegularUndergrad("2026-001", "Maria Santos", "BS Information Technology"));
        register(new GraduateStudent("2026-002", "Juan Dela Cruz", "AI in Distributed Systems"));
        register(new InternationalExchangeStudent("2026-003", "Kenji Takahashi", "Tokyo Tech", VisaStatus.ACTIVE));
        register(new TeachingAssistant("2026-004", "Elena Reyes", "CS101 - Intro to Programming"));
        register(new ExternalAuditor("2026-005", "Carlos Mendoza", "Department of Science and Tech"));
    }

    public boolean register(UniversityPerson person) {
        if (person == null) {
            throw new IllegalArgumentException("Person cannot be null.");
        }
        if (findById(person.getId()).isPresent()) {
            return false;
        }
        records.add(person);
        return true;
    }

    public List<UniversityPerson> getAllRecords() {
        return Collections.unmodifiableList(records);
    }

    public int getRecordCount() {
        return records.size();
    }

    public Optional<UniversityPerson> findByIndex(int index) {
        if (index < 0 || index >= records.size()) {
            return Optional.empty();
        }
        return Optional.of(records.get(index));
    }

    public Optional<UniversityPerson> findById(String id) {
        if (id == null) return Optional.empty();
        String normalized = id.trim();
        for (UniversityPerson p : records) {
            if (p.getId().equalsIgnoreCase(normalized)) {
                return Optional.of(p);
            }
        }
        return Optional.empty();
    }
}
