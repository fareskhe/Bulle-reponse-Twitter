package fr.bullereponse;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

/** Écran de réglages : clé API, modèle, consignes de ton, longueur. */
public class MainActivity extends Activity {
    private Prefs prefs;
    private EditText keyField, instructionsField, maxField;
    private Spinner modelSpinner;
    private TextView status;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = new Prefs(this);
        int pad = dp(20);

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(pad, pad, pad, pad);

        TextView title = new TextView(this);
        title.setText("Bulle Réponse");
        title.setTextSize(24);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        col.addView(title);

        status = new TextView(this);
        status.setPadding(0, dp(8), 0, dp(16));
        col.addView(status);

        Button enable = new Button(this);
        enable.setText("Activer la bulle (Accessibilité)");
        enable.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        col.addView(enable);

        col.addView(label("Clé API Anthropic (facultative)"));
        TextView keyHelp = new TextView(this);
        keyHelp.setText("Laisse vide pour passer par l'appli Claude et ton abonnement. "
                + "Avec une clé, la réponse s'insère directement, sans quitter X.");
        col.addView(keyHelp);
        keyField = new EditText(this);
        keyField.setHint("vide = appli Claude");
        keyField.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        keyField.setText(prefs.apiKey());
        col.addView(keyField);

        col.addView(label("Modèle"));
        modelSpinner = new Spinner(this);
        ArrayAdapter<String> ad = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, Prefs.MODEL_LABELS);
        modelSpinner.setAdapter(ad);
        for (int i = 0; i < Prefs.MODELS.length; i++) {
            if (Prefs.MODELS[i].equals(prefs.model())) modelSpinner.setSelection(i);
        }
        col.addView(modelSpinner);

        col.addView(label("Tes consignes (ton, style, sujets à éviter, qui tu es…)"));
        instructionsField = new EditText(this);
        instructionsField.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        instructionsField.setMinLines(5);
        instructionsField.setGravity(Gravity.TOP);
        instructionsField.setText(prefs.instructions());
        col.addView(instructionsField);

        col.addView(label("Longueur max. de la réponse (caractères)"));
        maxField = new EditText(this);
        maxField.setInputType(InputType.TYPE_CLASS_NUMBER);
        maxField.setText(String.valueOf(prefs.maxChars()));
        col.addView(maxField);

        Button save = new Button(this);
        save.setText("Enregistrer");
        save.setOnClickListener(this::save);
        col.addView(save);

        TextView help = new TextView(this);
        help.setPadding(0, dp(16), 0, 0);
        help.setText("Sans clé API (appli Claude) :\n"
                + "1. Dans X, appuie sur « Répondre » sous un post, puis touche la bulle.\n"
                + "2. L'appli Claude s'ouvre avec la demande prête : envoie-la.\n"
                + "3. Copie la réponse de Claude et reviens dans X.\n"
                + "4. Appui long sur la bulle : la réponse se colle dans le champ. Relis et publie.\n\n"
                + "Avec une clé API : touche la bulle, la réponse s'insère directement.\n\n"
                + "Astuce : tape d'abord une idée dans le champ (ex. « pas d'accord, trop cher »), "
                + "la bulle la transformera en réponse.\n\n"
                + "Touche la bulle à nouveau pour obtenir une autre version. Fais-la glisser pour la déplacer.");
        col.addView(help);

        ScrollView sv = new ScrollView(this);
        sv.addView(col);
        setContentView(sv);
    }

    @Override
    protected void onResume() {
        super.onResume();
        boolean on = BubbleService.isRunning();
        status.setText(on ? "✅ Bulle active : elle apparaît dans l'appli X."
                : "⚠️ Bulle inactive : active « Bulle Réponse (X) » dans Accessibilité.");
    }

    private void save(View v) {
        int max;
        try {
            max = Math.max(50, Integer.parseInt(maxField.getText().toString().trim()));
        } catch (NumberFormatException e) {
            max = 280;
        }
        prefs.save(keyField.getText().toString(),
                Prefs.MODELS[modelSpinner.getSelectedItemPosition()],
                instructionsField.getText().toString(), max);
        Toast.makeText(this, "Réglages enregistrés", Toast.LENGTH_SHORT).show();
    }

    private TextView label(String s) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(0, dp(16), 0, dp(4));
        return t;
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
