package org.example.placement;

// ============================================================
//  StudentService.java  — Updated to use Python ML API
//
//  Key change:
//    Before: frontend sends probability, Java just stores it
//    After:  Java asks Python /predict for the real probability,
//            stores that instead (frontend value used as fallback)
// ============================================================

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class StudentService {

    private final StudentRepository  studentRepository;
    private final PredictionService  predictionService;   // calls Python Flask

    @Autowired
    public StudentService(StudentRepository studentRepository,
                          PredictionService predictionService) {
        this.studentRepository = studentRepository;
        this.predictionService = predictionService;
    }

    // ── Verdict helper ────────────────────────────────────────
    public static String toVerdict(double probability) {
        if (probability >= 65.0) return "LIKELY";
        if (probability >= 40.0) return "MODERATE";
        return "LOW CHANCE";
    }

    // ── Save ──────────────────────────────────────────────────
    public StudentResponse saveStudent(StudentRequest req) {

        // 1. Ask the Python ML API for the real trained probability
        double mlProb = predictionService.predict(req);

        // 2. If Flask is not running, fall back to the value sent by the frontend
        BigDecimal finalProb;
        if (mlProb >= 0) {
            // ✅ Flask returned a value — use it
            finalProb = BigDecimal.valueOf(mlProb).setScale(2, RoundingMode.HALF_UP);
        } else {
            // ⚠ Flask unavailable — use probability the frontend computed
            finalProb = req.getProbability() != null
                    ? req.getProbability().setScale(2, RoundingMode.HALF_UP)
                    : BigDecimal.valueOf(50.00);
        }

        // 3. Build and save entity
        Student s = new Student();
        s.setCgpa(req.getCgpa().setScale(2, RoundingMode.HALF_UP));
        s.setInternships(req.getInternships());
        s.setProjects(req.getProjects());
        s.setBranch(req.getBranch());
        s.setHasBacklogs(req.getHasBacklogs());
        s.setCodingTestScore(req.getCodingTestScore());
        s.setEnglishTestScore(req.getEnglishTestScore());
        s.setProbability(finalProb);
        s.setVerdict(toVerdict(finalProb.doubleValue()));

        return toResponse(studentRepository.save(s));
    }

    // ── Read ──────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public List<StudentResponse> getAllStudents() {
        return studentRepository.findAll().stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public StudentResponse getStudentById(Long id) {
        Student s = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found: " + id));
        return toResponse(s);
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> getByBranch(String branch) {
        return studentRepository.findByBranch(branch).stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> getByVerdict(String verdict) {
        return studentRepository.findByVerdictOrderByProbabilityDesc(verdict).stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> getHighProbability(Double threshold) {
        return studentRepository.findByProbabilityGreaterThan(BigDecimal.valueOf(threshold)).stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> getTopStudents(int n) {
        return studentRepository.findTopByProbability(PageRequest.of(0, n)).stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> getTodaySubmissions() {
        return studentRepository.findTodaySubmissions().stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalPredictions",   studentRepository.count());
        stats.put("averageProbability", studentRepository.findAverageProbability());
        stats.put("likelyCount",        studentRepository.countByVerdict("LIKELY"));
        stats.put("moderateCount",      studentRepository.countByVerdict("MODERATE"));
        stats.put("lowChanceCount",     studentRepository.countByVerdict("LOW CHANCE"));
        stats.put("flaskAvailable",     predictionService.isFlaskAvailable());

        List<Object[]> raw = studentRepository.findBranchWiseStats();
        stats.put("branchStats", raw.stream().map(row -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("branch",  row[0]);
            m.put("avgProb", row[1]);
            m.put("count",   row[2]);
            return m;
        }).collect(Collectors.toList()));
        return stats;
    }

    public void deleteStudent(Long id) {
        if (!studentRepository.existsById(id))
            throw new RuntimeException("Student not found: " + id);
        studentRepository.deleteById(id);
    }

    // ── Mapper ────────────────────────────────────────────────
    private StudentResponse toResponse(Student s) {
        return new StudentResponse(
                s.getId(), s.getCgpa(), s.getInternships(), s.getProjects(),
                s.getBranch(), s.getHasBacklogs(),
                s.getCodingTestScore(), s.getEnglishTestScore(),
                s.getProbability(), s.getVerdict(), s.getCreatedAt()
        );
    }
}