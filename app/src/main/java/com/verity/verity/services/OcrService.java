package com.verity.verity.services;

import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

public class OcrService {

    public interface OcrCallback {
        void onSuccess(String extractedText);
        void onFailure(Exception e);
    }

    private final TextRecognizer recognizer;

    public OcrService() {
        recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
    }

    public void processImage(Context context, Uri imageUri, OcrCallback callback) {
        try {
            InputImage image = InputImage.fromFilePath(context, imageUri);
            recognizer.process(image)
                    .addOnSuccessListener(visionText -> {
                        String result = visionText.getText();
                        if (result == null || result.trim().isEmpty()) {
                            callback.onSuccess("No legible text detected in image.");
                        } else {
                            callback.onSuccess(result.trim());
                        }
                    })
                    .addOnFailureListener(callback::onFailure);
        } catch (Exception e) {
            callback.onFailure(e);
        }
    }

    public void processBitmap(Bitmap bitmap, OcrCallback callback) {
        try {
            InputImage image = InputImage.fromBitmap(bitmap, 0);
            recognizer.process(image)
                    .addOnSuccessListener(visionText -> {
                        String result = visionText.getText();
                        if (result == null || result.trim().isEmpty()) {
                            callback.onSuccess("No legible text detected in image.");
                        } else {
                            callback.onSuccess(result.trim());
                        }
                    })
                    .addOnFailureListener(callback::onFailure);
        } catch (Exception e) {
            callback.onFailure(e);
        }
    }
}
