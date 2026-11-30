package com.ludubhai.game.engine;

import android.content.Context;
import android.util.Log;

import com.ludubhai.game.model.AIDifficulty;
import com.ludubhai.game.model.GameMode;
import com.ludubhai.game.model.Player;
import com.ludubhai.game.model.Token;
import com.ludubhai.game.util.GamePreferences;

import org.json.JSONArray;
import org.json.JSONObject;

public class GameStateManager {
    private static final String TAG = "GameStateManager";

    public static void saveGame(Context context, GameEngine engine) {
        if (engine == null || engine.getCurrentState() == GameEngine.State.GAME_OVER) {
            new GamePreferences(context).clearSavedGameState();
            return;
        }

        try {
            JSONObject json = new JSONObject();
            json.put("playerCount", engine.getPlayers().size());
            json.put("currentPlayerIndex", engine.getPlayers().indexOf(engine.getCurrentPlayer()));

            JSONArray playersArray = new JSONArray();
            for (Player p : engine.getPlayers()) {
                JSONObject pObj = new JSONObject();
                pObj.put("name", p.getName());
                pObj.put("isComputer", p.isComputer());
                pObj.put("finished", p.isFinished());
                pObj.put("rank", p.getRank());

                JSONArray tokensArray = new JSONArray();
                for (Token t : p.getTokens()) {
                    JSONObject tObj = new JSONObject();
                    tObj.put("state", t.getState().name());
                    tObj.put("stepPosition", t.getStepPosition());
                    tokensArray.put(tObj);
                }
                pObj.put("tokens", tokensArray);
                playersArray.put(pObj);
            }
            json.put("players", playersArray);

            new GamePreferences(context).saveGameState(json.toString());
        } catch (Exception e) {
            Log.e(TAG, "Error saving game state", e);
        }
    }

    public static boolean hasSavedGame(Context context) {
        String saved = new GamePreferences(context).getSavedGameState();
        return saved != null && !saved.isEmpty();
    }

    public static void clearSavedGame(Context context) {
        new GamePreferences(context).clearSavedGameState();
    }
}
