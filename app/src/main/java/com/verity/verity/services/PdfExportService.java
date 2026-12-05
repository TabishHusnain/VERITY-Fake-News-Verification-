package com.verity.verity.services;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.os.Environment;

import com.verity.verity.models.EvidenceSource;
import com.verity.verity.models.VerificationReport;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class PdfExportService {

    public interface PdfExportCallback {
        void onSuccess(File pdfFile);
        void onFailure(Exception e);
    }

    public static void exportReportToPdf(Context context, VerificationReport report, PdfExportCallback callback) {
        new Thread(() -> {
            try {
                PdfDocument pdfDocument = new PdfDocument();
                PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create(); // A4 size
                PdfDocument.Page page = pdfDocument.startPage(pageInfo);
                Canvas canvas = page.getCanvas();

                Paint paint = new Paint();
                paint.setAntiAlias(true);

                // Top Header Gradient Banner
                paint.setColor(Color.parseColor("#10233E"));
                canvas.drawRect(0, 0, 595, 90, paint);

                // Header Title
                paint.setColor(Color.WHITE);
                paint.setTextSize(22);
                paint.setFakeBoldText(true);
                canvas.drawText("VERITY - Claim Verification Report", 30, 45, paint);

                paint.setTextSize(12);
                paint.setFakeBoldText(false);
                canvas.drawText("Know What Is True | Grounded Fact-Check Analysis", 30, 68, paint);

                int y = 120;

                // Date & ID
                paint.setColor(Color.parseColor("#64748B"));
                paint.setTextSize(10);
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
                String dateStr = "Generated: " + sdf.format(new Date(report.getVerificationDate()));
                canvas.drawText(dateStr, 30, y, paint);
                canvas.drawText("Report ID: " + report.getId(), 350, y, paint);

                y += 30;

                // Original Claim Section
                paint.setColor(Color.parseColor("#0F172A"));
                paint.setTextSize(14);
                paint.setFakeBoldText(true);
                canvas.drawText("CLAIM EXAMINED:", 30, y, paint);

                y += 20;
                paint.setColor(Color.parseColor("#1E293B"));
                paint.setTextSize(12);
                paint.setFakeBoldText(false);
                
                String claimText = report.getOriginalClaim();
                if (claimText.length() > 80) claimText = claimText.substring(0, 77) + "...";
                canvas.drawText("\"" + claimText + "\"", 30, y, paint);

                y += 35;

                // Verdict Box
                paint.setColor(getVerdictBgColor(report.getVerdict()));
                canvas.drawRect(30, y, 565, y + 45, paint);

                paint.setColor(getVerdictColor(report.getVerdict()));
                paint.setTextSize(16);
                paint.setFakeBoldText(true);
                canvas.drawText("VERDICT: " + report.getVerdict().name().replace("_", " ") + " (" + report.getConfidenceScore() + "% Evidence Strength)", 45, y + 28, paint);

                y += 65;

                // Detailed Explanation
                paint.setColor(Color.parseColor("#0F172A"));
                paint.setTextSize(13);
                paint.setFakeBoldText(true);
                canvas.drawText("ANALYSIS & REASONING:", 30, y, paint);

                y += 20;
                paint.setColor(Color.parseColor("#334155"));
                paint.setTextSize(10);
                paint.setFakeBoldText(false);

                String[] expLines = wrapText(report.getExplanation(), 85);
                for (String line : expLines) {
                    canvas.drawText(line, 30, y, paint);
                    y += 15;
                }

                y += 15;

                // Supporting Sources
                if (report.getSupportingSources() != null && !report.getSupportingSources().isEmpty()) {
                    paint.setColor(Color.parseColor("#059669"));
                    paint.setTextSize(12);
                    paint.setFakeBoldText(true);
                    canvas.drawText("SUPPORTING EVIDENCE SOURCES:", 30, y, paint);
                    y += 18;

                    paint.setColor(Color.parseColor("#475569"));
                    paint.setTextSize(10);
                    paint.setFakeBoldText(false);
                    for (EvidenceSource src : report.getSupportingSources()) {
                        canvas.drawText("• " + src.getPublisher() + ": " + src.getTitle() + " (" + src.getUrl() + ")", 40, y, paint);
                        y += 16;
                    }
                }

                y += 10;

                // Contradicting Sources
                if (report.getContradictingSources() != null && !report.getContradictingSources().isEmpty()) {
                    paint.setColor(Color.parseColor("#DC2626"));
                    paint.setTextSize(12);
                    paint.setFakeBoldText(true);
                    canvas.drawText("CONTRADICTING EVIDENCE SOURCES:", 30, y, paint);
                    y += 18;

                    paint.setColor(Color.parseColor("#475569"));
                    paint.setTextSize(10);
                    paint.setFakeBoldText(false);
                    for (EvidenceSource src : report.getContradictingSources()) {
                        canvas.drawText("• " + src.getPublisher() + ": " + src.getTitle() + " (" + src.getUrl() + ")", 40, y, paint);
                        y += 16;
                    }
                }

                y += 20;

                // Caveats
                if (report.getContextCaveats() != null && !report.getContextCaveats().isEmpty()) {
                    paint.setColor(Color.parseColor("#D97706"));
                    paint.setTextSize(12);
                    paint.setFakeBoldText(true);
                    canvas.drawText("KEY CONTEXT & CAVEATS:", 30, y, paint);
                    y += 18;

                    paint.setColor(Color.parseColor("#475569"));
                    paint.setTextSize(10);
                    paint.setFakeBoldText(false);
                    for (String caveat : report.getContextCaveats()) {
                        canvas.drawText("• " + caveat, 40, y, paint);
                        y += 16;
                    }
                }

                // Footer Disclaimer
                paint.setColor(Color.parseColor("#94A3B8"));
                paint.setTextSize(8);
                canvas.drawText("VERITY Media Literacy Engine • Grounded Traceable Verification • http://verity.app", 30, 810, paint);

                pdfDocument.finishPage(page);

                File dir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS);
                if (dir == null) dir = context.getCacheDir();
                File pdfFile = new File(dir, "VERITY_Report_" + report.getId() + ".pdf");

                FileOutputStream out = new FileOutputStream(pdfFile);
                pdfDocument.writeTo(out);
                pdfDocument.close();
                out.close();

                callback.onSuccess(pdfFile);
            } catch (Exception e) {
                callback.onFailure(e);
            }
        }).start();
    }

    private static int getVerdictColor(VerificationReport.Verdict verdict) {
        switch (verdict) {
            case VERIFIED: return Color.parseColor("#059669");
            case MOSTLY_TRUE: return Color.parseColor("#0284C7");
            case MISLEADING: return Color.parseColor("#D97706");
            case FALSE: return Color.parseColor("#DC2626");
            case OPINION: return Color.parseColor("#7C3AED");
            default: return Color.parseColor("#6B7280");
        }
    }

    private static int getVerdictBgColor(VerificationReport.Verdict verdict) {
        switch (verdict) {
            case VERIFIED: return Color.parseColor("#ECFDF5");
            case MOSTLY_TRUE: return Color.parseColor("#F0F9FF");
            case MISLEADING: return Color.parseColor("#FFFBEB");
            case FALSE: return Color.parseColor("#FEF2F2");
            case OPINION: return Color.parseColor("#F5F3FF");
            default: return Color.parseColor("#F3F4F6");
        }
    }

    private static String[] wrapText(String text, int maxCharsPerLine) {
        if (text == null) return new String[0];
        return text.split("(?<=\\G.{" + maxCharsPerLine + "})");
    }
}
