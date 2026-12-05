package com.verity.verity.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class VerificationReport implements Serializable {
    public enum Verdict { VERIFIED, MOSTLY_TRUE, MISLEADING, FALSE, UNVERIFIED, OPINION }

    private String id;
    private String originalClaim;
    private String normalizedClaim;
    private Verdict verdict;
    private int confidenceScore; // 0 - 100
    private String explanation;
    private List<EvidenceSource> supportingSources;
    private List<EvidenceSource> contradictingSources;
    private List<String> contextCaveats;
    private long verificationDate;
    private boolean isSaved;
    private String inputTypeStr;
    private String category;

    public VerificationReport() {
        supportingSources = new ArrayList<>();
        contradictingSources = new ArrayList<>();
        contextCaveats = new ArrayList<>();
        category = "General Claim";
    }

    public VerificationReport(String id, String originalClaim, String normalizedClaim, Verdict verdict, int confidenceScore, String explanation, List<EvidenceSource> supportingSources, List<EvidenceSource> contradictingSources, List<String> contextCaveats, long verificationDate, boolean isSaved, String inputTypeStr, String category) {
        this.id = id;
        this.originalClaim = originalClaim;
        this.normalizedClaim = normalizedClaim;
        this.verdict = verdict;
        this.confidenceScore = confidenceScore;
        this.explanation = explanation;
        this.supportingSources = supportingSources != null ? supportingSources : new ArrayList<>();
        this.contradictingSources = contradictingSources != null ? contradictingSources : new ArrayList<>();
        this.contextCaveats = contextCaveats != null ? contextCaveats : new ArrayList<>();
        this.verificationDate = verificationDate;
        this.isSaved = isSaved;
        this.inputTypeStr = inputTypeStr;
        this.category = category != null ? category : "General Claim";
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getOriginalClaim() { return originalClaim; }
    public void setOriginalClaim(String originalClaim) { this.originalClaim = originalClaim; }

    public String getNormalizedClaim() { return normalizedClaim; }
    public void setNormalizedClaim(String normalizedClaim) { this.normalizedClaim = normalizedClaim; }

    public Verdict getVerdict() { return verdict; }
    public void setVerdict(Verdict verdict) { this.verdict = verdict; }

    public int getConfidenceScore() { return confidenceScore; }
    public void setConfidenceScore(int confidenceScore) { this.confidenceScore = confidenceScore; }

    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }

    public List<EvidenceSource> getSupportingSources() { return supportingSources; }
    public void setSupportingSources(List<EvidenceSource> supportingSources) { this.supportingSources = supportingSources; }

    public List<EvidenceSource> getContradictingSources() { return contradictingSources; }
    public void setContradictingSources(List<EvidenceSource> contradictingSources) { this.contradictingSources = contradictingSources; }

    public List<String> getContextCaveats() { return contextCaveats; }
    public void setContextCaveats(List<String> contextCaveats) { this.contextCaveats = contextCaveats; }

    public long getVerificationDate() { return verificationDate; }
    public void setVerificationDate(long verificationDate) { this.verificationDate = verificationDate; }

    public boolean isSaved() { return isSaved; }
    public void setSaved(boolean saved) { isSaved = saved; }

    public String getInputTypeStr() { return inputTypeStr; }
    public void setInputTypeStr(String inputTypeStr) { this.inputTypeStr = inputTypeStr; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
}
