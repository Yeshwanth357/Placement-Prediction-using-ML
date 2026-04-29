package org.example.placement;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class StudentResponse {

    private Long          id;
    private BigDecimal    cgpa;
    private Integer       internships;
    private Integer       projects;
    private String        branch;
    private Boolean       hasBacklogs;
    private Integer       codingTestScore;
    private Integer       englishTestScore;
    private BigDecimal    probability;
    private String        verdict;
    private LocalDateTime createdAt;

    public StudentResponse() {}

    public StudentResponse(Long id, BigDecimal cgpa, Integer internships, Integer projects,
                           String branch, Boolean hasBacklogs,
                           Integer codingTestScore, Integer englishTestScore,
                           BigDecimal probability, String verdict, LocalDateTime createdAt) {
        this.id = id; this.cgpa = cgpa; this.internships = internships;
        this.projects = projects; this.branch = branch; this.hasBacklogs = hasBacklogs;
        this.codingTestScore = codingTestScore; this.englishTestScore = englishTestScore;
        this.probability = probability; this.verdict = verdict; this.createdAt = createdAt;
    }

    public Long getId()                               { return id; }
    public void setId(Long id)                        { this.id = id; }
    public BigDecimal getCgpa()                       { return cgpa; }
    public void setCgpa(BigDecimal v)                 { this.cgpa = v; }
    public Integer getInternships()                   { return internships; }
    public void setInternships(Integer v)             { this.internships = v; }
    public Integer getProjects()                      { return projects; }
    public void setProjects(Integer v)                { this.projects = v; }
    public String getBranch()                         { return branch; }
    public void setBranch(String v)                   { this.branch = v; }
    public Boolean getHasBacklogs()                   { return hasBacklogs; }
    public void setHasBacklogs(Boolean v)             { this.hasBacklogs = v; }
    public Integer getCodingTestScore()               { return codingTestScore; }
    public void setCodingTestScore(Integer v)         { this.codingTestScore = v; }
    public Integer getEnglishTestScore()              { return englishTestScore; }
    public void setEnglishTestScore(Integer v)        { this.englishTestScore = v; }
    public BigDecimal getProbability()                { return probability; }
    public void setProbability(BigDecimal v)          { this.probability = v; }
    public String getVerdict()                        { return verdict; }
    public void setVerdict(String v)                  { this.verdict = v; }
    public LocalDateTime getCreatedAt()               { return createdAt; }
    public void setCreatedAt(LocalDateTime v)         { this.createdAt = v; }
}
