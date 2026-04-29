package org.example.placement;

import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

public class StudentRequest {

    @NotNull @DecimalMin("0.0") @DecimalMax("10.0")
    private BigDecimal cgpa;

    @NotNull @Min(0) @Max(10)
    private Integer internships;

    @NotNull @Min(0) @Max(20)
    private Integer projects;

    @NotBlank
    private String branch;

    @NotNull
    @JsonProperty("hasBacklogs")
    private Boolean hasBacklogs;

    @Min(0) @Max(10)
    private Integer codingTestScore;

    @Min(0) @Max(5)
    private Integer englishTestScore;

    @NotNull @DecimalMin("0.0") @DecimalMax("100.0")
    private BigDecimal probability;

    public BigDecimal getCgpa()                        { return cgpa; }
    public void setCgpa(BigDecimal cgpa)               { this.cgpa = cgpa; }

    public Integer getInternships()                    { return internships; }
    public void setInternships(Integer v)              { this.internships = v; }

    public Integer getProjects()                       { return projects; }
    public void setProjects(Integer v)                 { this.projects = v; }

    public String getBranch()                          { return branch; }
    public void setBranch(String branch)               { this.branch = branch; }

    public Boolean getHasBacklogs()                    { return hasBacklogs; }
    public void setHasBacklogs(Boolean v)              { this.hasBacklogs = v; }

    public Integer getCodingTestScore()                { return codingTestScore; }
    public void setCodingTestScore(Integer v)          { this.codingTestScore = v; }

    public Integer getEnglishTestScore()               { return englishTestScore; }
    public void setEnglishTestScore(Integer v)         { this.englishTestScore = v; }

    public BigDecimal getProbability()                 { return probability; }
    public void setProbability(BigDecimal probability) { this.probability = probability; }
}
