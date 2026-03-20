package com.kratos.api.sms;


import static com.kratos.api.tools.ServiceNotification.URL_CALLBACK_SMS;

import android.content.Context;
import android.os.AsyncTask;
import android.util.Log;
import android.widget.Toast;

import com.kratos.api.Main;

import org.json.JSONObject;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class SendSmsToServerTask extends AsyncTask<String, Void, Integer> {

    private Context context;

    public SendSmsToServerTask(Context context) {
        this.context = context;
    }

    @Override
    protected Integer doInBackground(String... params) {
        String sender = params[0];
        String body = params[1];
        HttpURLConnection conn = null;

        try {
            URL url = new URL(URL_CALLBACK_SMS);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setDoOutput(true);
            conn.setConnectTimeout(10000); // 10 secondes de timeout

            // Construction du JSON identique au DTO Spring Boot
            JSONObject jsonParam = new JSONObject();
            jsonParam.put("sender", sender);
            jsonParam.put("message", body);
            jsonParam.put("android_id", Main.identifiant);

            Log.d("SMS_GATEWAY", "JSON envoyé : " + jsonParam.toString());

            byte[] out = jsonParam.toString().getBytes(StandardCharsets.UTF_8);

            OutputStream os = conn.getOutputStream();
            os.write(out);
            os.flush();
            os.close();

            return conn.getResponseCode();

        } catch (Exception e) {
            Log.e("SMS_GATEWAY", "Erreur HTTP : " + e.getMessage());
            return -1;
        } finally {
            // 🔹 LIBÉRATION CRITIQUE DES RESSOURCES
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    @Override
    protected void onPostExecute(Integer responseCode) {
        // Affichage du Toast sur le thread principal
        if (responseCode == 200 || responseCode == 201) {
            Toast.makeText(context, "✅ SMS transmis au serveur", Toast.LENGTH_SHORT).show();
        } else {
            Log.e("SMS_GATEWAY", "Erreur serveur. Code: " + responseCode);
            Toast.makeText(context, "❌ Erreur serveur (Code: " + responseCode + ")", Toast.LENGTH_LONG).show();
        }
    }
}