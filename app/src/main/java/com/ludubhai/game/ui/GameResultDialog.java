package com.ludubhai.game.ui;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.Window;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.google.android.material.button.MaterialButton;
import com.ludubhai.game.R;
import com.ludubhai.game.model.Player;

import java.util.List;

public class GameResultDialog extends Dialog {

    public interface GameResultListener {
        void onPlayAgain();
        void onMainMenu();
    }

    private final List<Player> rankedPlayers;
    private final GameResultListener listener;

    public GameResultDialog(@NonNull Context context, List<Player> rankedPlayers, GameResultListener listener) {
        super(context);
        this.rankedPlayers = rankedPlayers;
        this.listener = listener;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_game_result);
        if (getWindow() != null) {
            getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        setCancelable(false);

        TextView tvWinner = findViewById(R.id.tv_winner_announcement);
        TextView tvRankings = findViewById(R.id.tv_rankings);
        MaterialButton btnPlayAgain = findViewById(R.id.btn_play_again);
        MaterialButton btnMainMenu = findViewById(R.id.btn_result_menu);

        if (rankedPlayers != null && !rankedPlayers.isEmpty()) {
            Player winner = rankedPlayers.get(0);
            tvWinner.setText(getContext().getString(R.string.winner_announcement, winner.getName()));

            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < rankedPlayers.size(); i++) {
                Player p = rankedPlayers.get(i);
                if (i == 0) sb.append(getContext().getString(R.string.rank_1st, p.getName())).append("\n");
                else if (i == 1) sb.append(getContext().getString(R.string.rank_2nd, p.getName())).append("\n");
                else if (i == 2) sb.append(getContext().getString(R.string.rank_3rd, p.getName())).append("\n");
            }
            tvRankings.setText(sb.toString().trim());
        }

        btnPlayAgain.setOnClickListener(v -> {
            dismiss();
            if (listener != null) listener.onPlayAgain();
        });

        btnMainMenu.setOnClickListener(v -> {
            dismiss();
            if (listener != null) listener.onMainMenu();
        });
    }
}
