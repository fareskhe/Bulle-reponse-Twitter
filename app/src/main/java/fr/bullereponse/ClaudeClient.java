package fr.bullereponse;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/** Appel minimal à l'API Messages d'Anthropic. À lancer hors du thread principal. */
final class ClaudeClient {
    private static final String ENDPOINT = "https://api.anthropic.com/v1/messages";

    static String generate(String apiKey, String model, String system, String userMessage) throws Exception {
        JSONObject body = new JSONObject();
        body.put("model", model);
        body.put("max_tokens", 600);
        body.put("system", system);
        JSONArray messages = new JSONArray();
        messages.put(new JSONObject().put("role", "user").put("content", userMessage));
        body.put("messages", messages);

        HttpURLConnection c = (HttpURLConnection) new URL(ENDPOINT).openConnection();
        c.setRequestMethod("POST");
        c.setConnectTimeout(15000);
        c.setReadTimeout(60000);
        c.setDoOutput(true);
        c.setRequestProperty("content-type", "application/json");
        c.setRequestProperty("x-api-key", apiKey);
        c.setRequestProperty("anthropic-version", "2023-06-01");
        try (OutputStream os = c.getOutputStream()) {
            os.write(body.toString().getBytes(StandardCharsets.UTF_8));
        }

        int code = c.getResponseCode();
        String raw = read(code >= 200 && code < 300 ? c.getInputStream() : c.getErrorStream());
        c.disconnect();

        if (code < 200 || code >= 300) {
            String msg = raw;
            try {
                msg = new JSONObject(raw).getJSONObject("error").getString("message");
            } catch (Exception ignored) { }
            if (code == 401) msg = "clé API invalide";
            throw new Exception("Erreur " + code + " : " + msg);
        }

        JSONArray content = new JSONObject(raw).getJSONArray("content");
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < content.length(); i++) {
            JSONObject block = content.getJSONObject(i);
            if ("text".equals(block.optString("type"))) out.append(block.getString("text"));
        }
        return out.toString();
    }

    private static String read(InputStream in) throws Exception {
        if (in == null) return "";
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) > 0) bos.write(buf, 0, n);
        in.close();
        return bos.toString("UTF-8");
    }
}
