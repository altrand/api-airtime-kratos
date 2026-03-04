package com.kratos.api.ussd;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;




public class USSDReceiver extends BroadcastReceiver {
	
    public USSDReceiver() {

    }

    @Override
    public void onReceive(Context context, Intent intent) {
        String ussd = intent.getExtras().getString(Utils.USSD_TEXTE);
        Log.i(Utils.USSD_TEXTE, ussd);

        ObserverObj.getInstance().updateValue(ussd);
        
     
    }

}
