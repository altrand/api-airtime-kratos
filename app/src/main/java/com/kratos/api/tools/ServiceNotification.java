package com.kratos.api.tools;

import java.util.ArrayList;
import java.util.List;
import java.util.Observable;
import java.util.Observer;
import java.util.Timer;
import java.util.TimerTask;

import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;

import org.json.JSONException;
import org.json.JSONObject;



import android.app.ProgressDialog;
import android.app.Service;

import android.content.Intent;

import android.net.Uri;
import android.os.AsyncTask;

import android.os.Handler;
import android.os.IBinder;

import android.util.Log;
import android.widget.Toast;

import com.kratos.api.Main;
import com.kratos.api.ussd.ObserverObj;


public class ServiceNotification extends Service implements  Observer{
    private String                response;
    /*private static final String URL_GET_TRANSACTION = "http://10.10.20.203:8080/api/v1/android/getTransaction";
    private static final String URL_UPDATE_TRANSACTION = "http://10.10.20.203:8080/api/v1/android/updateTransaction";
    private static final String URL_CREER_SOLDE_SIM = "http://10.10.20.203:8080/api/v1/android/updateSoldeSim";
    public static final String URL_CALLBACK_SMS = "https://10.10.20.203:8080/api/v1/android/callbackSms";
*/


        private static final String URL_GET_TRANSACTION = "https://kratosgateway.kpaymoney.com/api/v1/android/getTransaction";
        private static final String URL_UPDATE_TRANSACTION = "https://kratosgateway.kpaymoney.com/api/v1/android/updateTransaction";
        private static final String URL_CREER_SOLDE_SIM = "https://kratosgateway.kpaymoney.com/api/v1/android/updateSoldeSim";

        public static final String URL_CALLBACK_SMS = "https://kratosgateway.kpaymoney.com/api/v1/android/callbackSms";

    private static final String TAG = "BackgroundAPIService";
    private Timer                                timer;
    private TimerTask                            task;
    private ProgressDialog        pDialog;
    private boolean               ok = true;
    private static final String  CODE_ORANGE_TRANSFERT                           = "0107";
    //Builder                       builder;
   
    
    private String                        density, login, password;

    private String                        temps_restant;
    private Handler handler;
	//private String identifiant ="";
	private String solde ="";
	private String solde_serveur ="10000", telephone_serveur, service_serveur, montant_serveur;
    @Override
    public void onCreate()
    {
        /*SharedPreferences prefs = getSharedPreferences( "file_user", Context.MODE_PRIVATE );

        login = prefs.getString( "login", " " );
        password = prefs.getString( "password", " " );*/

        super.onCreate();
        ObserverObj.getInstance().addObserver(this);
        
        /*
         *  Configuration du timer des requetes vers le serveur
         */
        timer = new Timer();
        final Handler handler = new Handler();
        task = new TimerTask() {
            public void run() {
                handler.post( new Runnable() {

                    public void run() {
                    	new GetTransactionServeur().execute();
                    }

                } );
            }
        };

    }

    @Override
    public int onStartCommand( Intent intent, int flags, int startId )
    {
       // new GetTransactionServeur().execute();

    	timer.schedule( task, 0, Long.parseLong(Main.getFrequence()));
    	
    	//Toast.makeText(getApplicationContext(), " frequence = " +Main.getFrequence(), Toast.LENGTH_SHORT).show();
        return super.onStartCommand( intent, flags, startId );
    }

    @Override
    public IBinder onBind( Intent arg0 ) {
        // TODO Auto-generated method stub
        return null;
    }
 
    public void onStop() {
        Log.i(TAG, "onStop()");
    }
    public void onPause() {
        Log.i(TAG, "onPause()");
}
    

    class GetTransactionServeur extends AsyncTask<String, String, String> {
    	
    	

        private String resultat;

		@Override
        protected void onPreExecute() {
            super.onPreExecute();

            pDialog = new ProgressDialog( ServiceNotification.this );
            pDialog.setMessage( "en cours" );
            pDialog.setIndeterminate( false );
            pDialog.setCancelable( false );
            //pDialog.show();
        }

        @Override
        protected String doInBackground( String... args ) {

            List<NameValuePair> params = new ArrayList<NameValuePair>();

            params.add( new BasicNameValuePair( "entreprise",  Main.getEntreprise()) ); // orange ou mtn
            params.add( new BasicNameValuePair( "code_operation", Main.getCodeService() ) ); // code = 501 : pour la lecture d'une transaction
            params.add( new BasicNameValuePair( "id_android", Main.getIdentifiant() ) );
            
            try {
                String etat = "";
                JSONObject json_response = new JSONObject();
                Log.d( "GET USSD", params.toString() );

                response = BusinessInterface.makeHttpRequest( URL_GET_TRANSACTION, "POST", params );

                Log.d( "reponse du serveur", response );

                try {
                    json_response = new JSONObject( response );

                    etat = json_response.getString( "etat" );

                } catch ( JSONException e ) {
                    //Log.e( "log_tag", "Error parsing data " + e.toString() );
                   
                    Log.d( "reponse du serveur", response );
                     }

                if ( etat.equals( "ok" ) ) {
                    ok = true;
                   // JSONArray jArray = json_response.getJSONArray( "transaction" );
                    Main.setIdentifiant_transaction(json_response.getString( "identifiant" ));
                    
                    if (Main.getIdentifiant_transaction().equals("-1")) {
                    	ok = false;
                    	resultat = "Aucune Transaction !";
                    }
                    
                    else {
                    	montant_serveur = json_response.getString( "montant" );
                    	telephone_serveur = json_response.getString( "telephone" );
                    	solde_serveur = json_response.getString( "solde" );
                    	service_serveur = json_response.getString( "service" );
                    	
                    	// Enregistrement des données
                    	Main.setTelephone(telephone_serveur);
                    	Main.setMontant(montant_serveur);
                        Main.setServiceServeur(service_serveur);
                    	
                    }
                    	
                    
                } else if ( etat.equals( "nok" ) ) {

                    ok = false;
                   
                    //JSONObject json_data = json_response.getJSONObject( "erreur" );
                    
                    resultat = json_response.getString( "erreur" );
                }

                else {

                    ok = false;
                    resultat = "Echec connexion serveur : Vérifier votre connexion internet";
                      }

            } catch ( Exception e ) {

                ok = false;
                resultat = "Erreur parsing donnees";
                Log.e( "log_tag", "Error 4 " + e.toString() );
               }

            return null;
        }

        @Override
        protected void onPostExecute( String args ) {

            pDialog.dismiss();
            Intent dialogIntent = null ;
            // String message = "";

            if ( ok ) {// connection with server is correct
               
            	if (service_serveur.equals("10")) { // Orange - Airtime
            		
            		
		                	 String ussdCode = Uri.encode("#") + "189" + Uri.encode("*") + "1" + Uri.encode("*") + 
		                			                                                     telephone_serveur + Uri.encode("*") +
		                			                                                     montant_serveur + Uri.encode("*") + 
		                			                                                     CODE_ORANGE_TRANSFERT + Uri.encode("#");
		         			dialogIntent = new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + ussdCode));
		         			dialogIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
		         			startActivity(dialogIntent);
		               
            		
            	}
            	else if (service_serveur.equals("11")) { // Orange - Deposit
                    String ussdCode = Uri.encode("#") + "149" + Uri.encode("*") + "1" + Uri.encode("*") +
                            montant_serveur + Uri.encode("*") +
                            telephone_serveur + Uri.encode("*") +
                            CODE_ORANGE_TRANSFERT + Uri.encode("#");
                    dialogIntent = new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + ussdCode));
                    dialogIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(dialogIntent);
            		
            	}
                else if (service_serveur.equals("12")) { // Orange - Withdrawal
                    String ussdCode = Uri.encode("#") + "149" + Uri.encode("*") + "21" + Uri.encode("*") +
                            montant_serveur + Uri.encode("*") +
                            telephone_serveur + Uri.encode("*") +
                            CODE_ORANGE_TRANSFERT + Uri.encode("#");
                    dialogIntent = new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + ussdCode));
                    dialogIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(dialogIntent);
                }
                else if (service_serveur.equals("20")) // MTN - Airtime
	                { 	
		               
                	String ussdCode = "*" + "126" + Uri.encode("#");
		         			dialogIntent = new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + ussdCode));
		         			dialogIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
		         			startActivity(dialogIntent);
		               
	            	}
                else if (service_serveur.equals("21")) { // MTN - Mobile Money
                	
                	String ussdCode = "*" + "126" + Uri.encode("#");
	         			dialogIntent = new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + ussdCode));
	         			dialogIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
	         			startActivity(dialogIntent);
            	}
            	
            	
            	


            } else {// connection with server is incorrect

            	Toast.makeText(getApplicationContext(), resultat , Toast.LENGTH_SHORT).show();
            	
            	
            	//dialogIntent.ACTION_CLOSE_SYSTEM_DIALOGS;
            	

            }
          /*
            new Handler().postDelayed( new
                    Runnable() {
                        public void run() {
                        	new GetTransactionServeur().execute();}
                    }, Integer.parseInt(Main.getFrequence()) );*/
            

            
            
            
        }

    }

   


    
/*
	@Override
	public void update(Observable observable, Object data) {
		// TODO Auto-generated method stub
		
		String message = String.valueOf(data);
		Toast.makeText(getApplicationContext(), "message = " +  message, Toast.LENGTH_SHORT).show();
		new UpdateTransaction(identifiant, message).execute();
		
		Log.d("MESSAGE", message);
	}*/
	
    @Override
	public void update(Observable observable, Object data) {
		// TODO Auto-generated method stub
		String message = String.valueOf(data);
		String etat_transaction = "";
		
		//Toast.makeText(getApplicationContext(), "message = " +  message, Toast.LENGTH_SHORT).show();

		Log.d("MESSAGE", message);
		
		
		
		/*
		 *  Interprétation de la reponse USSD
		 */
		
		    /*
		     *  Orange Transfert crédit -- OKKKKKKKK
		     */
		if (Main.getCodeService().equals("10"))
		{
			if (Main.isOkTransaction()) {
				etat_transaction = "true";
				//message.s
			}
           else etat_transaction = "false";
			
			if (Main.isFinTraitement())
			 {
				new UpdateTransaction(etat_transaction, message).execute();
				
				Main.setOkTransaction(false);
				Main.setFinTraitement(false);
				
			 }
		} 
			 /*
		     *  Orange Mobile Money -- depot
		     */
		else if (Main.getCodeService().equals("11"))	
        {
            if (Main.isOkTransaction()) {
                etat_transaction = "true";
            }
            else etat_transaction = "false";

            if (Main.isFinTraitement())
            {
                new UpdateTransaction(etat_transaction,message).execute();

                Main.setOkTransaction(false);
                Main.setFinTraitement(false);
            }
		}

        /*
         *  Orange Mobile Money -- retrait
         */
        else if (Main.getCodeService().equals("12"))
        {

        }
        /*
		     *  MTN Transfert crédit
		     */
		else if (Main.getCodeService().equals("20"))
		{
			
			if (Main.isOkTransaction()) {
				etat_transaction = "true";
				//message.s
			}
           else etat_transaction = "false";
			
			if (Main.isFinTraitement())
			 {
				new UpdateTransaction(etat_transaction,message).execute();
				
				Main.setOkTransaction(false);
				Main.setFinTraitement(false);
				//Main.setSuiviUSSD(0);
			 }
		} 
			 /*
		     *  MTN - Mobile Money
		     */
		else if (Main.getCodeService().equals("21"))
		{
			if (Main.isOkTransaction()) {
				etat_transaction = "true";
				//message.s
			}
           else etat_transaction = "false";
			
			if (Main.isFinTraitement())
			 {
				new UpdateTransaction(etat_transaction,message).execute();
				
				Main.setOkTransaction(false);
				Main.setFinTraitement(false);
				//Main.setSuiviUSSD(0);
			 }
		} //else message = "false";

		
		
		
		
		/*
		 * Fermeture de l'USSD Dialog ouvert
		 */
		//Intent closeDialog = new Intent(Intent.ACTION_CLOSE_SYSTEM_DIALOGS);
       // sendBroadcast(closeDialog);

		
	}
   
  
    
	class UpdateTransaction extends AsyncTask<String, String, String> {

        
		private String etat_transaction;
		private String myIdentifiant;
		private String message;

		public UpdateTransaction(String etat_transaction, String message) {
			// TODO Auto-generated constructor stub
			
			this.etat_transaction = etat_transaction;
			this.myIdentifiant = Main.getIdentifiant_transaction();
			this.message = message;
		}

		@Override
        protected void onPreExecute() {
            super.onPreExecute();

            pDialog = new ProgressDialog( ServiceNotification.this );
            pDialog.setMessage( "en cours" );
            pDialog.setIndeterminate( false );
            pDialog.setCancelable( false );
            //pDialog.show();
        }

        @Override
        protected String doInBackground( String... args ) {

            List<NameValuePair> params = new ArrayList<NameValuePair>();

            
            params.add( new BasicNameValuePair( "identifiant_transaction",  myIdentifiant ));
            //params.add( new BasicNameValuePair( "code_operation", "502" ) );
            params.add( new BasicNameValuePair( "id_android", Main.getIdentifiant() ) );
            params.add( new BasicNameValuePair( "etat_transaction", etat_transaction ) );
            //params.add( new BasicNameValuePair( "solde", solde_serveur ) );
            
            
            
            
            
            try {
                String etat = "";
                JSONObject json_response = new JSONObject();
                JSONObject json_resultat = new JSONObject();
                Log.d( "Update Transation", params.toString() );

                response = BusinessInterface.makeHttpRequest( URL_UPDATE_TRANSACTION, "POST", params );

                Log.d( "reponse du serveur", response );

                try {
                    json_response = new JSONObject( response );
                    
                    json_resultat = json_response.getJSONObject("resultat");

                    etat = json_resultat.getString( "etat" );
                    
                    

                } catch ( JSONException e ) {
                    Log.e( "log_tag", "Error parsing data " + e.toString() );
                   // System.out.println("error 1 ");
                   // Log.d( "reponse du serveur", response );
                     }

                if ( etat.equals( "ok" ) ) {
                    ok = true;
                   // JSONArray jArray = json_response.getJSONArray( "transaction" );
                   // identifiant = json_response.getString( "identifiant" );
                    //Toast.makeText(getApplicationContext(), "connexion ok avec serveur: id = "+ identifiant , Toast.LENGTH_SHORT).show();

                    
                } else if ( etat.equals( "nok" ) ) {

                    ok = false;
                   // System.out.println("error 2 ");
                    //JSONObject json_data = json_response.getJSONObject( "erreur" );
                   
                    
                }

                else {

                    ok = false;
                  //  System.out.println("error 3 ");
                      }

            } catch ( Exception e ) {

                ok = false;
                //System.out.println("error 4 ");
                //Log.e( "log_tag", "Error 4 " + e.toString() );
               }

            return null;
        }

        @Override
        protected void onPostExecute( String args ) {

            pDialog.dismiss();

            // String message = "";

            if ( ok ) {// connection with server is correct
               
            	
            	Toast.makeText(getApplicationContext(), "Mise à jour réussie id =" + myIdentifiant, Toast.LENGTH_SHORT).show();
            	
            	//Toast.makeText(getApplicationContext(), "connexion ok avec serveur: id = "+ identifiant , Toast.LENGTH_SHORT).show();
            	
            	//if (Main.isOkTransaction())
            		//new CreerSoldeSim(message).execute();


            } else {// connection with server is incorrect

            	Toast.makeText(getApplicationContext(), "Echec connexion serveur" , Toast.LENGTH_SHORT).show();
            	

            }
            
        }

    }
	/*
	@Override
	protected void onActivityResult(int requestCode, int resultCode, Intent data) {
	    // TODO Auto-generated method stub
	    super.onActivityResult(requestCode, resultCode, data);

	  //  Toast.makeText(getApplicationContext(), "USSD: " + requestCode + "  " + resultCode + " ", Toast.LENGTH_LONG).show();

	    Toast.makeText(getApplicationContext(),
	            "USSD: " + data, Toast.LENGTH_LONG).show();
	    
	    if (requestCode == 1) {

	        if (resultCode == RESULT_OK) {
	            // String result=data.getStringExtra("result");
	            String dd = data.toString();
	            Toast.makeText(getApplicationContext(), dd, 1).show();
	        }

	    }
	 }*/
	
class CreerSoldeSim extends AsyncTask<String, String, String> {

        
		private String message;

		public CreerSoldeSim(String message) {
			// TODO Auto-generated constructor stub
			
			this.message = message;
		}

		@Override
        protected void onPreExecute() {
            super.onPreExecute();

            pDialog = new ProgressDialog( ServiceNotification.this );
            pDialog.setMessage( "en cours" );
            pDialog.setIndeterminate( false );
            pDialog.setCancelable( false );
            //pDialog.show();
        }

        @Override
        protected String doInBackground( String... args ) {

            List<NameValuePair> params = new ArrayList<NameValuePair>();

            
           // params.add( new BasicNameValuePair( "identifiant_transaction",  identifiant ));
            params.add( new BasicNameValuePair( "code_operation", "503" ) );
            params.add( new BasicNameValuePair( "id_android", Main.getIdentifiant() ) );
            //params.add( new BasicNameValuePair( "etat_transaction", message ) );
            params.add( new BasicNameValuePair( "solde", message ) );
            
            try {
                String etat = "";
                JSONObject json_response = new JSONObject();
                //JSONObject json_resultat = new JSONObject();
                Log.d( "Update Transation", params.toString() );

                response = BusinessInterface.makeHttpRequest( URL_CREER_SOLDE_SIM, "POST", params );

                Log.d( "reponse du serveur", response );

                try {
                    json_response = new JSONObject( response );
                    
                    //json_resultat = json_response.getJSONObject("resultat");

                    etat = json_response.getString( "etat" );
                    
                    

                } catch ( JSONException e ) {
                    Log.e( "log_tag", "Error parsing data " + e.toString() );
                   // System.out.println("error 1 ");
                   // Log.d( "reponse du serveur", response );
                     }

                if ( etat.equals( "ok" ) ) {
                    ok = true;
                   // JSONArray jArray = json_response.getJSONArray( "transaction" );
                   // identifiant = json_response.getString( "identifiant" );
                    //Toast.makeText(getApplicationContext(), "connexion ok avec serveur: id = "+ identifiant , Toast.LENGTH_SHORT).show();

                    
                } else if ( etat.equals( "nok" ) ) {

                    ok = false;
                   // System.out.println("error 2 ");
                    //JSONObject json_data = json_response.getJSONObject( "erreur" );
                   
                    
                }

                else {

                    ok = false;
                  //  System.out.println("error 3 ");
                      }

            } catch ( Exception e ) {

                ok = false;
                //System.out.println("error 4 ");
                //Log.e( "log_tag", "Error 4 " + e.toString() );
               }

            return null;
        }

        @Override
        protected void onPostExecute( String args ) {

            pDialog.dismiss();

            // String message = "";

            if ( ok ) {// connection with server is correct
               
            	
            	Toast.makeText(getApplicationContext(), "Enregistrement solde réussi" , Toast.LENGTH_SHORT).show();


            } else {// connection with server is incorrect

            	Toast.makeText(getApplicationContext(), "Echec connexion serveur" , Toast.LENGTH_SHORT).show();
            	

            }
            
        }
}


public void onDestroy() {
	 Log.i(TAG, "onCreate() , service stopped...");
	Toast.makeText(getApplicationContext(), " service arreté..." , Toast.LENGTH_SHORT).show();
	
	// Stop service when done
    if ( task != null ) {
        task.cancel();
        task = null;
    }
    
    Main.setFinTraitement(false);
    Main.setOkTransaction(false);
    
   // GetTransactionServeur()
    
    super.onDestroy();

}
}