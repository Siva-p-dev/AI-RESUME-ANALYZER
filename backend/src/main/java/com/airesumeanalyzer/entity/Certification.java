package com.airesumeanalyzer.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "certifications")
public class Certification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "analysis_id", nullable = false)
    private ResumeAnalysis analysis;

    @Column(name = "certification_name", nullable = false)
    private String certificationName;

    @Column(name = "issuing_organization", length = 200)
    private String issuingOrganization;

    @Column(name = "issue_year", length = 50)
    private String issueYear;

    @Column(name = "is_license", nullable = false)
    private Boolean isLicense = false;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public ResumeAnalysis getAnalysis() { return analysis; }
    public void setAnalysis(ResumeAnalysis analysis) { this.analysis = analysis; }
    public String getCertificationName() { return certificationName; }
    public void setCertificationName(String certificationName) { this.certificationName = certificationName; }
    public String getIssuingOrganization() { return issuingOrganization; }
    public void setIssuingOrganization(String issuingOrganization) { this.issuingOrganization = issuingOrganization; }
    public String getIssueYear() { return issueYear; }
    public void setIssueYear(String issueYear) { this.issueYear = issueYear; }
    public Boolean getIsLicense() { return isLicense; }
    public void setIsLicense(Boolean isLicense) { this.isLicense = isLicense; }
}
