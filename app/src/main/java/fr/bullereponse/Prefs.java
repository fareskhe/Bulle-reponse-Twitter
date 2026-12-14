package fr.bullereponse;

import android.content.Context;
import android.content.SharedPreferences;

/** Réglages enregistrés uniquement sur le téléphone. */
final class Prefs {
    static final String[] MODELS = {"claude-sonnet-5-5", "claude-haiku-5-5", "claude-opus-5-5"};
    static final String[] MODEL_LABELS = {
            "Claude Sonnet 5.5 (équilibré, recommandé)",
            "Claude Haiku 5.5 (plus rapide, moins cher)",
            "Claude Opus 5.5 (le plus soigné)"
    };

    static final String DEFAULT_INSTRUCTIONS =
            "Ton : direct, cordial, une pointe d'humour si le post s'y prête.\n"
            + "Pas de hashtags, pas d'emojis.\n"
            + "Apporte une idée, une question ou un avis : jamais de « Super post ! ».";

    private final SharedPreferences sp;

    Prefs(Context c) {
        sp = c.getSharedPreferences("bulle_reponse", Context.MODE_PRIVATE);
    }

    String apiKey() { return sp.getString("api_key", "").trim(); }
    String model() { return sp.getString("model", MODELS[0]); }
    String instructions() { return sp.getString("instructions", DEFAULT_INSTRUCTIONS); }
    int maxChars() { return sp.getInt("max_chars", 280); }
    int bubbleX() { return sp.getInt("bubble_x", -1); }
    int bubbleY() { return sp.getInt("bubble_y", -1); }

    void save(String key, String model, String instructions, int maxChars) {
        sp.edit()
                .putString("api_key", key.trim())
                .putString("model", model)
                .putString("instructions", instructions)
                .putInt("max_chars", maxChars)
                .apply();
    }

    void saveBubblePosition(int x, int y) {
        sp.edit().putInt("bubble_x", x).putInt("bubble_y", y).apply();
    }
}
