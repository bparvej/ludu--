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

public class PauseDialog extends Dialog {

    public interface PauseDialogListener {
        void onResume();
        void onRestart();
        void onQuit();
    }

    private final PauseDialogListener listener;

    public PauseDialog(@NonNull Context context, PauseDialogListener listener) {
        super(context);
        this.listener = listener;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_pause);
        if (getWindow() != null) {
            getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        MaterialButton btnResume = findViewById(R.id.btn_pause_resume);
        MaterialButton btnRestart = findViewById(R.id.btn_pause_restart);
        MaterialButton btnQuit = findViewById(R.id.btn_pause_quit);

        btnResume.setOnClickListener(v -> {
            dismiss();
            if (listener != null) listener.onResume();
        });

        btnRestart.setOnClickListener(v -> {
            dismiss();
            if (listener != null) listener.onRestart();
        });

        btnQuit.setOnClickListener(v -> {
            dismiss();
            if (listener != null) listener.onQuit();
        });
    }
}
