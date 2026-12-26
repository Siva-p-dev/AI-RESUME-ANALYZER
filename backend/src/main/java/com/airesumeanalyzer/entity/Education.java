package com.airesumeanalyzer.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "education")
public class Education {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "analysis_id", nullable = false)
    private ResumeAnalysis analysis;

    @Column(nullable = false, length = 200)
    private String degree;

    @Column(length = 250)
    private String institution;

    @Column(name = "field_of_study", length = 200)
    private String fieldOfStudy;

    @Column(name = "graduation_year", length = 50)
    private String graduationYear;

    @Column(length = 50)
    private String grade;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public ResumeAnalysis getAnalysis() { return analysis; }
    public void setAnalysis(ResumeAnalysis analysis) { this.analysis = analysis; }
    public String getDegree() { return degree; }
    public void setDegree(String degree) { this.degree = degree; }
    public String getInstitution() { return institution; }
    public void setInstitution(String institution) { this.institution = institution; }
    public String getFieldOfStudy() { return fieldOfStudy; }
    public void setFieldOfStudy(String fieldOfStudy) { this.fieldOfStudy = fieldOfStudy; }
    public String getGraduationYear() { return graduationYear; }
    public void setGraduationYear(String graduationYear) { this.graduationYear = graduationYear; }
    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }
}
