package com.verity.verity.ui;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.widget.EditText;

import androidx.annotation.NonNull;

import com.verity.verity.R;

public class OcrReviewDialog extends Dialog {

    public interface OnOcrConfirmListener {
        void onConfirmed(String editedText);
    }

    private final String initialText;
    private final OnOcrConfirmListener listener;

    public OcrReviewDialog(@NonNull Context context, String initialText, OnOcrConfirmListener listener) {
        super(context);
        this.initialText = initialText;
        this.listener = listener;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_ocr_review);

        EditText etOcrResult = findViewById(R.id.etOcrResult);
        if (initialText != null) {
            etOcrResult.setText(initialText);
        }

        findViewById(R.id.btnOcrCancel).setOnClickListener(v -> dismiss());

        findViewById(R.id.btnOcrConfirm).setOnClickListener(v -> {
            String text = etOcrResult.getText().toString().trim();
            if (listener != null) {
                listener.onConfirmed(text);
            }
            dismiss();
        });
    }
}
