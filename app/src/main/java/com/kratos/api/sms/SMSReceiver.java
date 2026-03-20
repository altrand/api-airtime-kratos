package com.kratos.api.sms;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.telephony.SmsMessage;
import android.util.Log;

public class SMSReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent.getAction() != null && intent.getAction().equals("android.provider.Telephony.SMS_RECEIVED")) {
            Bundle bundle = intent.getExtras();
            if (bundle != null) {
                Object[] pdus = (Object[]) bundle.get("pdus");
                if (pdus != null) {
                    for (Object pdu : pdus) {
                        // Utilisation de createFromPdu pour la compatibilité
                        SmsMessage sms = SmsMessage.createFromPdu((byte[]) pdu);
                        if (sms == null) continue;

                        String messageBody = sms.getMessageBody();
                        String sender = sms.getOriginatingAddress();

                        if (messageBody == null) continue;

                        String bodyLower = messageBody.toLowerCase();

                        // Filtrage des SMS d'argent (Orange Money, etc.)
                        if (bodyLower.contains("orange money") ||
                                bodyLower.contains("retrait") ||
                                bodyLower.contains("depot") ||
                                bodyLower.contains("reussi")) {

                            Log.d("SMS_GATEWAY", "SMS reçu de : " + sender);

                            // Lancement de la tâche d'envoi avec le contexte
                            new SendSmsToServerTask(context).execute(sender, messageBody);
                        }
                    }
                }
            }
        }
    }
}