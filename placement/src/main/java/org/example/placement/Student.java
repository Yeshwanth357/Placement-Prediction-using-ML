package org.example.placement;

// ============================================================
//  Student.java
//  Package matches your IntelliJ project: org.example.placement
//  BigDecimal used for cgpa + probability (fixes Hibernate 6.5 error)
// ============================================================

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "students",
        indexes = {
                @Index(name = "idx_branch",      columnList = "branch"),
                @Index(name = "idx_probability", columnList = "probability"),
                @Index(name = "idx_created_at",  columnList = "created_at")
        }
)
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "CGPA is required")
    @DecimalMin(value = "0.0",  message = "CGPA must be >= 0.0")
    @DecimalMax(value = "10.0", message = "CGPA must be <= 10.0")
    @Column(nullable = false, precision = 4, scale = 2)
    private BigDecimal cgpa;

    @NotNull(message = "Internships is required")
    @Min(value = 0)  @Max(value = 10)
    @Column(nullable = false)
    private Integer internships;

    @NotNull(message = "Projects is required")
    @Min(value = 0)  @Max(value = 20)
    @Column(nullable = false)
    private Integer projects;

    @NotBlank(message = "Branch is required")
    @Pattern(regexp = "cse|ece|mech|civil|other",
            message = "Branch must be: cse, ece, mech, civil, or other")
    @Column(nullable = false, length = 10)
    private String branch;

    @NotNull(message = "Backlog status is required")
    @Column(name = "has_backlogs", nullable = false)
    private Boolean hasBacklogs;

    @Min(value = 0)  @Max(value = 10)
    @Column(name = "coding_test_score")
    private Integer codingTestScore;

    @Min(value = 0)  @Max(value = 5)
    @Column(name = "english_test_score")
    private Integer englishTestScore;

    @NotNull(message = "Probability is required")
    @DecimalMin(value = "0.0")
    @DecimalMax(value = "100.0")
    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal probability;

    @NotBlank(message = "Verdict is required")
    @Column(nullable = false, length = 20)
    private String verdict;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public Student() {}

    // Getters & Setters
    public Long getId()                           { return id; }
    public void setId(Long id)                    { this.id = id; }

    public BigDecimal getCgpa()                   { return cgpa; }
    public void setCgpa(BigDecimal cgpa)          { this.cgpa = cgpa; }

    public Integer getInternships()               { return internships; }
    public void setInternships(Integer v)         { this.internships = v; }

    public Integer getProjects()                  { return projects; }
    public void setProjects(Integer v)            { this.projects = v; }

    public String getBranch()                     { return branch; }
    public void setBranch(String branch)          { this.branch = branch; }

    public Boolean getHasBacklogs()               { return hasBacklogs; }
    public void setHasBacklogs(Boolean v)         { this.hasBacklogs = v; }

    public Integer getCodingTestScore()           { return codingTestScore; }
    public void setCodingTestScore(Integer v)     { this.codingTestScore = v; }

    public Integer getEnglishTestScore()          { return englishTestScore; }
    public void setEnglishTestScore(Integer v)    { this.englishTestScore = v; }

    public BigDecimal getProbability()            { return probability; }
    public void setProbability(BigDecimal prob)   { this.probability = prob; }

    public String getVerdict()                    { return verdict; }
    public void setVerdict(String verdict)        { this.verdict = verdict; }

    public String getIpAddress()                  { return ipAddress; }
    public void setIpAddress(String ip)           { this.ipAddress = ip; }

    public LocalDateTime getCreatedAt()           { return createdAt; }
    public void setCreatedAt(LocalDateTime v)     { this.createdAt = v; }
}
