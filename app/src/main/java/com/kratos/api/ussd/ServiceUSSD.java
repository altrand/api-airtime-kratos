package com.kratos.api.ussd;

import java.util.Collections;
import java.util.List;
import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Toast;

import com.kratos.api.Main;


@SuppressLint("NewApi")
public class ServiceUSSD extends AccessibilityService {

    public static String TAG = "XXXX";
    //private static final String  CODE_MOMO                           = "12121";
    private static final String  CODE_MOMO                           = "19140";
    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {

       
        Log.d( "GET USSD","onAccessibilityEvent");

        AccessibilityNodeInfo source = event.getSource();
    /* if (event.getEventType() == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED && !event.getClassName().equals("android.app.AlertDialog")) { // android.app.AlertDialog is the standard but not for all phones  */
        if (event.getEventType() == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED && !String.valueOf(event.getClassName()).contains("AlertDialog")) {
            return;
        }
        if (event.getEventType() == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED && (source == null || !source.getClassName().equals("android.widget.TextView"))) {
            return;
        }
        if (event.getEventType() == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED && TextUtils.isEmpty(source.getText())) {
            return;
        }

        List<CharSequence> eventText;

        if (event.getEventType() == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            eventText = event.getText();
        } else {
            eventText = Collections.singletonList(source.getText());
        }

        String text = processUSSDText(eventText);

        if (TextUtils.isEmpty(text)) return;

        Log.d(TAG, text);

        // Handle USSD response here
        Intent intent = new Intent();
        intent.setAction("com.example.Broadcast");
        intent.putExtra(Utils.USSD_TEXTE, text);
        sendBroadcast(intent);
        
        
      // performGlobalAction(GLOBAL_ACTION_BACK); // Fermeture la réponse USSD - This works on 4.1+ only
        /*
        List<AccessibilityNodeInfo> list_Cancel = source.findAccessibilityNodeInfosByText("Cancel");
        for (AccessibilityNodeInfo node : list_Cancel) {
            node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
        }
        
        List<AccessibilityNodeInfo> list_Annuler = source.findAccessibilityNodeInfosByText("Annuler");
        for (AccessibilityNodeInfo node : list_Annuler) {
            node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
        }
        
        List<AccessibilityNodeInfo> list_ANNULER = source.findAccessibilityNodeInfosByText("ANNULER");
        for (AccessibilityNodeInfo node : list_ANNULER) {
            node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
        }
        
        List<AccessibilityNodeInfo> list_annuler = source.findAccessibilityNodeInfosByText("annuler");
        for (AccessibilityNodeInfo node : list_annuler) {
            node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
        }*/
        
       
      
       /* List<AccessibilityNodeInfo> list_ok = source.findAccessibilityNodeInfosByText("OK");
        for (AccessibilityNodeInfo node : list_ok) {
            node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
        }*/
       
       
        /*
        if (source != null) {
            //capture the EditText simply by using FOCUS_INPUT (since the EditText has the focus), you can probably find it with the viewId input_field
            AccessibilityNodeInfo inputNode = source.findFocus(AccessibilityNodeInfo.FOCUS_INPUT);
            if (inputNode != null) {//prepare you text then fill it using ACTION_SET_TEXT
                Bundle arguments = new Bundle();
                arguments.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,"0");
                inputNode.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, arguments);
            }
            //"Click" the Send button
            List<AccessibilityNodeInfo> list = source.findAccessibilityNodeInfosByText("ENVOYER");
            for (AccessibilityNodeInfo node : list) {
                node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
            }
        }*/
        
       
        if (source != null) {
        	
        	/*
        	 * Gestion USSD ORANGE Transfert
        	 */
        	if (Main.getCodeService().equals("10"))
        	{
        		if (text.contains("Recharge OK")) 
            	{
        			List<AccessibilityNodeInfo> list = source.findAccessibilityNodeInfosByText("OK");
                    for (AccessibilityNodeInfo node : list) {
                        node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
                    }
                    
                    Main.setFinTraitement(true); // Traitement terminé
                    Main.setOkTransaction(true); // Transaction réussie
                }
        		
        		else {
                    //"Click" the Send button
                    List<AccessibilityNodeInfo> list = source.findAccessibilityNodeInfosByText("OK");
                    for (AccessibilityNodeInfo node : list) {
                        node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
                    }
                    
                    Main.setFinTraitement(true); // Traitement terminé
                    Main.setOkTransaction(false);  // Transaction échouée
        		}
        	}

            else if (Main.getCodeService().equals("11"))
            {
                do_om_deposit(text, source);
            }

            else if (Main.getCodeService().equals("12"))
            {
                do_om_withdrawal(text, source);
            }
        	
        	/*
        	 * Gestion USSD MTN MOMO Transfert Crédit
        	 */  
		        else if (Main.getCodeService().equals("20"))
		        	{
		        	   do_mtn_transfert_credit(text, source);
		        	}


        	/*
        	 * Gestion USSD MTN MOMO Money Argent
        	 */
		        else if (Main.getCodeService().equals("21"))
		        	{
		        	  do_mtn_transfert_momo_argent(text, source);
		        	}
           
        }
    }

    private String processUSSDText(List<CharSequence> eventText) {
        for (CharSequence s : eventText) {
            String text = String.valueOf(s);
            // Return text if text is the expected ussd response
            return text;
        }
        return null;
    }
    
    @Override
    public void onInterrupt() {
    }

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        Log.d(TAG, "onServiceConnected");
        AccessibilityServiceInfo info = new AccessibilityServiceInfo();
        info.flags = AccessibilityServiceInfo.DEFAULT;
        info.packageNames = new String[]{"com.android.phone"};
        info.eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED | AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED;
        info.feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC;
        setServiceInfo(info);
    }
    
    /*
     * 
     *   Fonction de traitement du processus de transfert d'argent MOMO vers un abonné MTN Mobile Money : SIM commerciale MOMO
     * 
     */
    private void do_mtn_transfert_momo_argent (String text, AccessibilityNodeInfo source) {
    	
		if (text.startsWith("MTN Mobile Money") && text.contains("1) Depot d argent")) 
    	{
    		 //*126#  ----> 1
            AccessibilityNodeInfo inputNode = source.findFocus(AccessibilityNodeInfo.FOCUS_INPUT);
            if (inputNode != null) {//prepare you text then fill it using ACTION_SET_TEXT
                Bundle arguments = new Bundle();
                arguments.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,"1");
                inputNode.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, arguments);
            }
            //"Click" the ENVOYER button
            List<AccessibilityNodeInfo> list = source.findAccessibilityNodeInfosByText("ENVOYER");
            for (AccessibilityNodeInfo node : list) {
                node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
            }
        } 
		
		//  *126#  ----> 1 --->  Transfert vers un abonné MTN Mobile Money
		
		else if (text.startsWith("Depot d argent") && text.contains("Entrez le numero")) 
    	{
    		
            AccessibilityNodeInfo inputNode = source.findFocus(AccessibilityNodeInfo.FOCUS_INPUT);
            if (inputNode != null) {//prepare you text then fill it using ACTION_SET_TEXT
                Bundle arguments = new Bundle();
                arguments.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,Main.getTelephone()); 
                inputNode.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, arguments);
            }
            //"Click" the Send button
            List<AccessibilityNodeInfo> list = source.findAccessibilityNodeInfosByText("ENVOYER");
            for (AccessibilityNodeInfo node : list) {
                node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
            }         
        }
		
		
		 
		//  *126#  ----> 1 --->  Transfert vers un abonné MTN Mobile Money  --->  Numéro téléphone ---> Montant
		
				else if (text.startsWith("Entez le montant")) 
		    	{
		    		
		            AccessibilityNodeInfo inputNode = source.findFocus(AccessibilityNodeInfo.FOCUS_INPUT);
		            if (inputNode != null) {//prepare you text then fill it using ACTION_SET_TEXT
		                Bundle arguments = new Bundle();
		                arguments.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,Main.getMontant().trim());
		                inputNode.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, arguments);
		            }
		            //"Click" the Send button
		            List<AccessibilityNodeInfo> list = source.findAccessibilityNodeInfosByText("ENVOYER");
		            for (AccessibilityNodeInfo node : list) {
		                node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
		            }         
		        }
		
	      
		
		// Ajout du code PIN *126#  ----> 4 --->   Montant --->  Numéro téléphone ---> Montant ---> Référence ---> code PIN
		

		else if (text.startsWith("Confirmez") && text.contains("code PIN") ) 
    	{
    		 //*126#  ----> 3 ---> 2 ----> Numéro téléphone ----> Montant ----> code
            AccessibilityNodeInfo inputNode = source.findFocus(AccessibilityNodeInfo.FOCUS_INPUT);
            if (inputNode != null) {//prepare you text then fill it using ACTION_SET_TEXT
                Bundle arguments = new Bundle();
                arguments.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,CODE_MOMO);
                inputNode.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, arguments);
            }
            //"Click" the Send button
            List<AccessibilityNodeInfo> list = source.findAccessibilityNodeInfosByText("ENVOYER");
            for (AccessibilityNodeInfo node : list) {
                node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
            }
        }
		
		// Transfert réussi
		
		else if (text.startsWith("Depot effectue") && text.contains("solde"))
            	{
        			List<AccessibilityNodeInfo> list = source.findAccessibilityNodeInfosByText("OK");
                    for (AccessibilityNodeInfo node : list) {
                        node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
                    }
                    
                    Main.setFinTraitement(true); // traitement terminé
                    Main.setOkTransaction(true); // transaction réussie

                }
		
		// Crédit insuffisant
		
		else if (text.startsWith("Desole") && text.contains("Veuillez recharger")) {

            AccessibilityNodeInfo inputNode = source.findFocus(AccessibilityNodeInfo.FOCUS_INPUT);
            if (inputNode != null) {//prepare you text then fill it using ACTION_SET_TEXT
                Bundle arguments = new Bundle();
                arguments.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,"");
                inputNode.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, arguments);
            }
            //"Click" the Send button
            List<AccessibilityNodeInfo> list = source.findAccessibilityNodeInfosByText("ANNULER");
            for (AccessibilityNodeInfo node : list) {
                node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
            }
            
            Main.setFinTraitement(true);   // traitement terminé
            Main.setOkTransaction(false);  // transaction echouée
           
		}
		
		// Crédit insuffisant
        else if (text.startsWith("Votre solde est insuffisant")) {
        			
                    AccessibilityNodeInfo inputNode = source.findFocus(AccessibilityNodeInfo.FOCUS_INPUT);
                    if (inputNode != null) {//prepare you text then fill it using ACTION_SET_TEXT
                        Bundle arguments = new Bundle();
                        arguments.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,"");
                        inputNode.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, arguments);
                    }
                    //"Click" the Send button
                    List<AccessibilityNodeInfo> list = source.findAccessibilityNodeInfosByText("ANNULER");
                    for (AccessibilityNodeInfo node : list) {
                        node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
                    }
                    
                    Main.setFinTraitement(true);   // traitement terminé
                    Main.setOkTransaction(false);  // transaction echouée
        		}
          
		// Si "text" contient un message différent des messages précédents
        else {
        	
        	AccessibilityNodeInfo inputNode = source.findFocus(AccessibilityNodeInfo.FOCUS_INPUT);
            if (inputNode != null) {//prepare you text then fill it using ACTION_SET_TEXT
                Bundle arguments = new Bundle();
                arguments.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,"");
                inputNode.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, arguments);
            }
            //"Click" the Send button
            List<AccessibilityNodeInfo> list = source.findAccessibilityNodeInfosByText("ANNULER");
            for (AccessibilityNodeInfo node : list) {
                node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
            }
            
            List<AccessibilityNodeInfo> list_ok = source.findAccessibilityNodeInfosByText("OK");
            for (AccessibilityNodeInfo node : list_ok) {
                node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
            }
            
            Main.setFinTraitement(true);   // traitement terminé
            Main.setOkTransaction(false);  // transaction echouée
        }
		
    }

    private void do_om_deposit(String text, AccessibilityNodeInfo source) {
        Log.d(TAG, "Analyse Depot - Texte : " + text);

        // 1. Cas : Succès du dépôt
        if (text.contains("Depot effectue") || text.contains("Depot réussi")) {

            List<AccessibilityNodeInfo> listOk = source.findAccessibilityNodeInfosByText("OK");
            if (listOk != null && !listOk.isEmpty()) {
                for (AccessibilityNodeInfo node : listOk) {
                    node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
                }
            } else {
                performGlobalAction(GLOBAL_ACTION_BACK);
            }

            Main.setFinTraitement(true);
            Main.setOkTransaction(true);
        }

        // 2. Cas : Erreur de solde (Le message semble identique au retrait)
        else if (text.contains("solde") && text.contains("insuffisant")) {

            List<AccessibilityNodeInfo> listAnnuler = source.findAccessibilityNodeInfosByText("Annuler");
            if (listAnnuler != null && !listAnnuler.isEmpty()) {
                for (AccessibilityNodeInfo node : listAnnuler) {
                    node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
                }
            } else {
                performGlobalAction(GLOBAL_ACTION_BACK);
            }

            Main.setFinTraitement(true);
            Main.setOkTransaction(false);
        }
    }

    private void do_om_withdrawal(String text, AccessibilityNodeInfo source) {
        if (source == null || text == null) return;

        String cleanText = text.toLowerCase();
        Log.d(TAG, "Analyse Withdrawal : " + cleanText);

        // --- CAS 1 : SUCCÈS DE L'INITIATION ---
        // On garde ta logique : "retrait effectue" ou "orange money"
        if (cleanText.contains("retrait effectue") || cleanText.contains("orange money")) {

            if (!clickButton(source, "OK")) {
                performGlobalAction(GLOBAL_ACTION_BACK);
            }

            Main.setFinTraitement(true);
            Log.d(TAG, "Initiation retrait réussie, attente du SMS...");
        }

        // --- CAS 2 : SOLDE INSUFFISANT ---
        else if (cleanText.contains("solde") && cleanText.contains("insuffisant")) {

            Log.d(TAG, "Erreur detectee : Solde insuffisant");

            if (!clickButton(source, "Annuler")) {
                performGlobalAction(GLOBAL_ACTION_BACK);
            }

            Main.setFinTraitement(true);
            Main.setOkTransaction(false);
        }

        // --- CAS 3 : TRANSACTION IDENTIQUE (Le cas critique de tes captures) ---
        else if (cleanText.contains("identique") || cleanText.contains("poursuivre")) {

            AccessibilityNodeInfo inputNode = source.findFocus(AccessibilityNodeInfo.FOCUS_INPUT);
            if (inputNode != null) {
                Bundle arguments = new Bundle();
                arguments.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, "1");
                inputNode.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, arguments);

                clickButton(source, "Envoyer");
            }
        }

        // --- CAS 4 : SÉCURITÉ INCONNU (Anti-blocage) ---
        else {
            Log.w(TAG, "Message non géré : " + cleanText);
            // On tente de fermer proprement avant de forcer le BACK
            if (!clickButton(source, "Annuler")) {
                clickButton(source, "OK");
                performGlobalAction(GLOBAL_ACTION_BACK);
            }

            // On libère quand même le cycle pour ne pas bloquer le thread principal
            Main.setFinTraitement(true);
        }
    }

    // Fonction utilitaire pour nettoyer le code principal
    private boolean clickButton(AccessibilityNodeInfo source, String btnText) {
        List<AccessibilityNodeInfo> nodes = source.findAccessibilityNodeInfosByText(btnText);
        if (nodes != null && !nodes.isEmpty()) {
            for (AccessibilityNodeInfo node : nodes) {
                node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
            }
            return true;
        }
        return false;
    }
    /*
     * 
     *   Fonction de traitement du processus de transfert de crédit MTN via une SIM commerciale MOMO
     * 
     */
    private void do_mtn_transfert_credit (String text, AccessibilityNodeInfo source) {
    	
		if (text.startsWith("1) Payer") && text.contains("4) Vendre credit MTN")) 
    	{
    		 //*126#  ----> 4
            AccessibilityNodeInfo inputNode = source.findFocus(AccessibilityNodeInfo.FOCUS_INPUT);
            if (inputNode != null) {//prepare you text then fill it using ACTION_SET_TEXT
                Bundle arguments = new Bundle();
                arguments.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,"4");
                inputNode.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, arguments);
            }
            //"Click" the ENVOYER button
            List<AccessibilityNodeInfo> list = source.findAccessibilityNodeInfosByText("ENVOYER");
            for (AccessibilityNodeInfo node : list) {
                node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
            }
        } 
		
		// Ajout du montant *126#  ----> 4 --->   Montant 
		
		else if (text.startsWith("Entrez le montant")) 
    	{
    		
            AccessibilityNodeInfo inputNode = source.findFocus(AccessibilityNodeInfo.FOCUS_INPUT);
            if (inputNode != null) {//prepare you text then fill it using ACTION_SET_TEXT
                Bundle arguments = new Bundle();
                arguments.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,Main.getMontant().trim());
                inputNode.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, arguments);
            }
            //"Click" the Send button
            List<AccessibilityNodeInfo> list = source.findAccessibilityNodeInfosByText("ENVOYER");
            for (AccessibilityNodeInfo node : list) {
                node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
            }         
        }
		
		// Ajout du numéro de téléphone *126#  ----> 4 --->   Montant --->  Numéro téléphone
		
		else if (text.startsWith("Numero Mobile:")) 
    	{
    		
            AccessibilityNodeInfo inputNode = source.findFocus(AccessibilityNodeInfo.FOCUS_INPUT);
            if (inputNode != null) {//prepare you text then fill it using ACTION_SET_TEXT
                Bundle arguments = new Bundle();
                arguments.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,Main.getTelephone());
                inputNode.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, arguments);
            }
            //"Click" the Send button
            List<AccessibilityNodeInfo> list = source.findAccessibilityNodeInfosByText("ENVOYER");
            for (AccessibilityNodeInfo node : list) {
                node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
            }
        }
		
		// Ajout du code PIN *126#  ----> 4 --->   Montant --->  Numéro téléphone ---> code PIN
		

		else if (text.startsWith("Entrez votre code PIN") && text.contains("achat de credit") ) 
    	{
    		 //*126#  ----> 3 ---> 2 ----> Numéro téléphone ----> Montant ----> code
            AccessibilityNodeInfo inputNode = source.findFocus(AccessibilityNodeInfo.FOCUS_INPUT);
            if (inputNode != null) {//prepare you text then fill it using ACTION_SET_TEXT
                Bundle arguments = new Bundle();
                arguments.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,CODE_MOMO);
                inputNode.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, arguments);
            }
            //"Click" the Send button
            List<AccessibilityNodeInfo> list = source.findAccessibilityNodeInfosByText("ENVOYER");
            for (AccessibilityNodeInfo node : list) {
                node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
            }
        }
		
		// Transfert réussi
		
		else if (text.startsWith("Achat de"))
            	{
        			List<AccessibilityNodeInfo> list = source.findAccessibilityNodeInfosByText("OK");
                    for (AccessibilityNodeInfo node : list) {
                        node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
                    }
                    
                    Main.setFinTraitement(true); // traitement terminé
                    Main.setOkTransaction(true); // transaction réussie

                }
		
		// Crédit insuffisant
		
		else if (text.startsWith("Desole") && text.contains("Veuillez recharger")) {

            AccessibilityNodeInfo inputNode = source.findFocus(AccessibilityNodeInfo.FOCUS_INPUT);
            if (inputNode != null) {//prepare you text then fill it using ACTION_SET_TEXT
                Bundle arguments = new Bundle();
                arguments.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,"");
                inputNode.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, arguments);
            }
            //"Click" the Send button
            List<AccessibilityNodeInfo> list = source.findAccessibilityNodeInfosByText("ANNULER");
            for (AccessibilityNodeInfo node : list) {
                node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
            }
            
            Main.setFinTraitement(true);   // traitement terminé
            Main.setOkTransaction(false);  // transaction echouée

		}
		
		// Crédit insuffisant
        else if (text.startsWith("Votre solde est insuffisant")) {
        			
                    AccessibilityNodeInfo inputNode = source.findFocus(AccessibilityNodeInfo.FOCUS_INPUT);
                    if (inputNode != null) {//prepare you text then fill it using ACTION_SET_TEXT
                        Bundle arguments = new Bundle();
                        arguments.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,"");
                        inputNode.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, arguments);
                    }
                    //"Click" the Send button
                    List<AccessibilityNodeInfo> list = source.findAccessibilityNodeInfosByText("ANNULER");
                    for (AccessibilityNodeInfo node : list) {
                        node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
                    }
                    
                    Main.setFinTraitement(true);   // traitement terminé
                    Main.setOkTransaction(false);  // transaction echouée
        		}
          
		// Si "text" contient un message différent des messages précédents
        else {
        	
        	AccessibilityNodeInfo inputNode = source.findFocus(AccessibilityNodeInfo.FOCUS_INPUT);
            if (inputNode != null) {//prepare you text then fill it using ACTION_SET_TEXT
                Bundle arguments = new Bundle();
                arguments.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,"");
                inputNode.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, arguments);
            }
            //"Click" the Send button
            List<AccessibilityNodeInfo> list = source.findAccessibilityNodeInfosByText("ANNULER");
            for (AccessibilityNodeInfo node : list) {
                node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
            }
            
            List<AccessibilityNodeInfo> list_ok = source.findAccessibilityNodeInfosByText("OK");
            for (AccessibilityNodeInfo node : list_ok) {
                node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
            }
            
            Main.setFinTraitement(true);   // traitement terminé
            Main.setOkTransaction(false);  // transaction echouée
        }
		
    }
    
    /*
     * 
     *   Fonction consultation Solde MTN MOMO
     * 
     */
    private void get_mtn_solde_momo (String text, AccessibilityNodeInfo source) {
    	
		if (text.startsWith("1) Payer") && text.contains("4) Vendre credit MTN")) 
    	{
    		 //*126#  ----> 4
            AccessibilityNodeInfo inputNode = source.findFocus(AccessibilityNodeInfo.FOCUS_INPUT);
            if (inputNode != null) {//prepare you text then fill it using ACTION_SET_TEXT
                Bundle arguments = new Bundle();
                arguments.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,"6");
                inputNode.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, arguments);
            }
            //"Click" the ENVOYER button
            List<AccessibilityNodeInfo> list = source.findAccessibilityNodeInfosByText("ENVOYER");
            for (AccessibilityNodeInfo node : list) {
                node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
            }
        } 

		// Ajout du code PIN *126#  ----> 6 ---> code PIN
		

		else if (text.startsWith("Entrez le code PIN")) 
    	{
    		 
            AccessibilityNodeInfo inputNode = source.findFocus(AccessibilityNodeInfo.FOCUS_INPUT);
            if (inputNode != null) {//prepare you text then fill it using ACTION_SET_TEXT
                Bundle arguments = new Bundle();
                arguments.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,CODE_MOMO);
                inputNode.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, arguments);
            }
            //"Click" the Send button
            List<AccessibilityNodeInfo> list = source.findAccessibilityNodeInfosByText("ENVOYER");
            for (AccessibilityNodeInfo node : list) {
                node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
            }
        }
		
		// Transfert réussi
		
		else if (text.startsWith("Current Balance:") && text.contains("XAF") )
            	{
        			List<AccessibilityNodeInfo> list = source.findAccessibilityNodeInfosByText("OK");
                    for (AccessibilityNodeInfo node : list) {
                        node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
                    }
                    
                    Main.setFinTraitement(true); // traitement terminé
                    Main.setOkTransaction(true); // transaction réussie

                }

		// Si "text" contient un message différent des messages précédents
        else {
        	
        	AccessibilityNodeInfo inputNode = source.findFocus(AccessibilityNodeInfo.FOCUS_INPUT);
            if (inputNode != null) {//prepare you text then fill it using ACTION_SET_TEXT
                Bundle arguments = new Bundle();
                arguments.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,"");
                inputNode.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, arguments);
            }
            //"Click" the Send button
            List<AccessibilityNodeInfo> list = source.findAccessibilityNodeInfosByText("ANNULER");
            for (AccessibilityNodeInfo node : list) {
                node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
            }
            
            List<AccessibilityNodeInfo> list_ok = source.findAccessibilityNodeInfosByText("OK");
            for (AccessibilityNodeInfo node : list_ok) {
                node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
            }
            
            Main.setFinTraitement(true);   // traitement terminé
            Main.setOkTransaction(false);  // transaction echouée
        }
		
    }
}