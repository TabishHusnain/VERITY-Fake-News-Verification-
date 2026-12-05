package com.verity.verity.repositories;

import android.content.Context;
import android.content.SharedPreferences;

import com.verity.verity.models.EvidenceSource;
import com.verity.verity.models.VerificationReport;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ReportRepository {
    private static final String PREF_NAME = "verity_reports_pref";
    private static final String KEY_REPORTS_JSON = "key_reports_json";

    private final SharedPreferences prefs;

    public ReportRepository(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        ensureInitialSeed();
    }

    private void ensureInitialSeed() {
        if (!prefs.contains(KEY_REPORTS_JSON)) {
            List<VerificationReport> seedList = new ArrayList<>();

            // Seed Report 1: 5G Virus Claim (False)
            VerificationReport r1 = new VerificationReport();
            r1.setId("REP-5G-9021");
            r1.setOriginalClaim("5G cellular towers release radio radiation that weakens human immune systems and causes COVID-19 transmission.");
            r1.setNormalizedClaim("5G towers transmit viral infections through radio frequencies");
            r1.setVerdict(VerificationReport.Verdict.FALSE);
            r1.setConfidenceScore(96);
            r1.setCategory("Technology & Telecom");
            r1.setExplanation("5G radio frequencies are non-ionizing and physically incapable of creating or transmitting biological viruses.");
            r1.setVerificationDate(System.currentTimeMillis() - 86400000L);
            r1.setSaved(true);
            r1.setInputTypeStr("TEXT");

            List<EvidenceSource> s1 = new ArrayList<>();
            s1.add(new EvidenceSource("E1", "5G Mobile Networks & Health", "World Health Organization", "https://who.int/news-room/q-a-detail/5g", "2023-01-10", EvidenceSource.Stance.CONTRADICTS, "Radiofrequency signals do not affect biological virus transmission.", "Official Public Health Organization"));
            r1.setContradictingSources(s1);

            List<String> c1 = new ArrayList<>();
            c1.add("Radio waves operate on electromagnetic spectrum, not biological pathogens.");
            r1.setContextCaveats(c1);

            // Seed Report 2: Water Boiling Point (Verified)
            VerificationReport r2 = new VerificationReport();
            r2.setId("REP-H2O-1102");
            r2.setOriginalClaim("Pure water boils at 100 degrees Celsius under standard sea-level atmospheric pressure.");
            r2.setNormalizedClaim("Water boils at 100°C at 1 atm");
            r2.setVerdict(VerificationReport.Verdict.VERIFIED);
            r2.setConfidenceScore(99);
            r2.setCategory("Physics & Chemistry");
            r2.setExplanation("Empirical thermodynamic data confirms standard water boiling point at 1 atm pressure.");
            r2.setVerificationDate(System.currentTimeMillis() - 172800000L);
            r2.setSaved(true);
            r2.setInputTypeStr("TEXT");

            List<EvidenceSource> s2 = new ArrayList<>();
            s2.add(new EvidenceSource("E2", "NIST Physical Constants of H2O", "NIST", "https://nist.gov/water-data", "2024-01-01", EvidenceSource.Stance.SUPPORTS, "NIST physical measurement standard.", "National Laboratory"));
            r2.setSupportingSources(s2);

            seedList.add(r1);
            seedList.add(r2);

            saveAllReports(seedList);
        }
    }

    public synchronized List<VerificationReport> getAllReports() {
        List<VerificationReport> list = new ArrayList<>();
        String jsonStr = prefs.getString(KEY_REPORTS_JSON, "[]");
        try {
            JSONArray arr = new JSONArray(jsonStr);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                list.add(parseReport(obj));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public synchronized void saveReport(VerificationReport report) {
        List<VerificationReport> current = getAllReports();
        for (int i = 0; i < current.size(); i++) {
            if (current.get(i).getId().equals(report.getId())) {
                current.remove(i);
                break;
            }
        }
        current.add(0, report);
        saveAllReports(current);
    }

    public synchronized void deleteReport(String id) {
        List<VerificationReport> current = getAllReports();
        for (int i = 0; i < current.size(); i++) {
            if (current.get(i).getId().equals(id)) {
                current.remove(i);
                break;
            }
        }
        saveAllReports(current);
    }

    public synchronized void toggleSaveStatus(String id) {
        List<VerificationReport> current = getAllReports();
        for (VerificationReport r : current) {
            if (r.getId().equals(id)) {
                r.setSaved(!r.isSaved());
                break;
            }
        }
        saveAllReports(current);
    }

    public List<VerificationReport> searchAndFilter(String query, VerificationReport.Verdict verdictFilter, boolean savedOnly) {
        List<VerificationReport> all = getAllReports();
        List<VerificationReport> filtered = new ArrayList<>();

        String q = (query == null) ? "" : query.trim().toLowerCase();

        for (VerificationReport r : all) {
            boolean matchesVerdict = (verdictFilter == null || r.getVerdict() == verdictFilter);
            boolean matchesSaved = (!savedOnly || r.isSaved());
            boolean matchesQuery = q.isEmpty()
                    || r.getOriginalClaim().toLowerCase().contains(q)
                    || r.getNormalizedClaim().toLowerCase().contains(q)
                    || r.getExplanation().toLowerCase().contains(q)
                    || (r.getCategory() != null && r.getCategory().toLowerCase().contains(q));

            if (matchesVerdict && matchesSaved && matchesQuery) {
                filtered.add(r);
            }
        }
        return filtered;
    }

    private void saveAllReports(List<VerificationReport> list) {
        try {
            JSONArray arr = new JSONArray();
            for (VerificationReport r : list) {
                arr.put(serializeReport(r));
            }
            prefs.edit().putString(KEY_REPORTS_JSON, arr.toString()).apply();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private JSONObject serializeReport(VerificationReport r) throws Exception {
        JSONObject obj = new JSONObject();
        obj.put("id", r.getId());
        obj.put("originalClaim", r.getOriginalClaim());
        obj.put("normalizedClaim", r.getNormalizedClaim());
        obj.put("verdict", r.getVerdict().name());
        obj.put("confidenceScore", r.getConfidenceScore());
        obj.put("explanation", r.getExplanation());
        obj.put("verificationDate", r.getVerificationDate());
        obj.put("isSaved", r.isSaved());
        obj.put("inputTypeStr", r.getInputTypeStr() == null ? "TEXT" : r.getInputTypeStr());
        obj.put("category", r.getCategory() == null ? "General Claim" : r.getCategory());

        JSONArray supArr = new JSONArray();
        if (r.getSupportingSources() != null) {
            for (EvidenceSource s : r.getSupportingSources()) {
                JSONObject sObj = new JSONObject();
                sObj.put("id", s.getId());
                sObj.put("title", s.getTitle());
                sObj.put("publisher", s.getPublisher());
                sObj.put("url", s.getUrl());
                sObj.put("publishedDate", s.getPublishedDate());
                sObj.put("stance", s.getStance().name());
                sObj.put("summary", s.getSummary());
                sObj.put("reliabilityNotes", s.getReliabilityNotes());
                supArr.put(sObj);
            }
        }
        obj.put("supportingSources", supArr);

        JSONArray conArr = new JSONArray();
        if (r.getContradictingSources() != null) {
            for (EvidenceSource s : r.getContradictingSources()) {
                JSONObject sObj = new JSONObject();
                sObj.put("id", s.getId());
                sObj.put("title", s.getTitle());
                sObj.put("publisher", s.getPublisher());
                sObj.put("url", s.getUrl());
                sObj.put("publishedDate", s.getPublishedDate());
                sObj.put("stance", s.getStance().name());
                sObj.put("summary", s.getSummary());
                sObj.put("reliabilityNotes", s.getReliabilityNotes());
                conArr.put(sObj);
            }
        }
        obj.put("contradictingSources", conArr);

        JSONArray cavArr = new JSONArray();
        if (r.getContextCaveats() != null) {
            for (String c : r.getContextCaveats()) {
                cavArr.put(c);
            }
        }
        obj.put("contextCaveats", cavArr);

        return obj;
    }

    private VerificationReport parseReport(JSONObject obj) throws Exception {
        VerificationReport r = new VerificationReport();
        r.setId(obj.getString("id"));
        r.setOriginalClaim(obj.getString("originalClaim"));
        r.setNormalizedClaim(obj.getString("normalizedClaim"));
        r.setVerdict(VerificationReport.Verdict.valueOf(obj.getString("verdict")));
        r.setConfidenceScore(obj.getInt("confidenceScore"));
        r.setExplanation(obj.getString("explanation"));
        r.setVerificationDate(obj.getLong("verificationDate"));
        r.setSaved(obj.optBoolean("isSaved", false));
        r.setInputTypeStr(obj.optString("inputTypeStr", "TEXT"));
        r.setCategory(obj.optString("category", "General Claim"));

        List<EvidenceSource> sup = new ArrayList<>();
        JSONArray supArr = obj.optJSONArray("supportingSources");
        if (supArr != null) {
            for (int i = 0; i < supArr.length(); i++) {
                JSONObject sObj = supArr.getJSONObject(i);
                EvidenceSource s = new EvidenceSource(
                        sObj.optString("id"),
                        sObj.optString("title"),
                        sObj.optString("publisher"),
                        sObj.optString("url"),
                        sObj.optString("publishedDate"),
                        EvidenceSource.Stance.valueOf(sObj.optString("stance", "SUPPORTS")),
                        sObj.optString("summary"),
                        sObj.optString("reliabilityNotes")
                );
                sup.add(s);
            }
        }
        r.setSupportingSources(sup);

        List<EvidenceSource> con = new ArrayList<>();
        JSONArray conArr = obj.optJSONArray("contradictingSources");
        if (conArr != null) {
            for (int i = 0; i < conArr.length(); i++) {
                JSONObject sObj = conArr.getJSONObject(i);
                EvidenceSource s = new EvidenceSource(
                        sObj.optString("id"),
                        sObj.optString("title"),
                        sObj.optString("publisher"),
                        sObj.optString("url"),
                        sObj.optString("publishedDate"),
                        EvidenceSource.Stance.valueOf(sObj.optString("stance", "CONTRADICTS")),
                        sObj.optString("summary"),
                        sObj.optString("reliabilityNotes")
                );
                con.add(s);
            }
        }
        r.setContradictingSources(con);

        List<String> cav = new ArrayList<>();
        JSONArray cavArr = obj.optJSONArray("contextCaveats");
        if (cavArr != null) {
            for (int i = 0; i < cavArr.length(); i++) {
                cav.add(cavArr.getString(i));
            }
        }
        r.setContextCaveats(cav);

        return r;
    }
}
