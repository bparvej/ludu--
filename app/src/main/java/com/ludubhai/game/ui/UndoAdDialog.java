package com.ludubhai.game.ui;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.Window;

import androidx.annotation.NonNull;

import com.google.android.material.button.MaterialButton;
import com.ludubhai.game.R;

public class UndoAdDialog extends Dialog {

    public interface UndoAdDialogListener {
        void onWatchAd();
        void onCancel();
    }

    private final UndoAdDialogListener listener;

    public UndoAdDialog(@NonNull Context context, UndoAdDialogListener listener) {
        super(context);
        this.listener = listener;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_undo_ad);

        if (getWindow() != null) {
            getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        MaterialButton btnWatchAd = findViewById(R.id.btn_undo_watch_ad);
        MaterialButton btnCancel = findViewById(R.id.btn_undo_cancel);

        btnWatchAd.setOnClickListener(v -> {
            dismiss();
            if (listener != null) listener.onWatchAd();
        });

        btnCancel.setOnClickListener(v -> {
            dismiss();
            if (listener != null) listener.onCancel();
        });
    }
}
