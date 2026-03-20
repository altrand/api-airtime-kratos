package com.kratos.api;

import java.util.ArrayList;
import java.util.regex.Pattern;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Vibrator;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.AdapterView.OnItemSelectedListener;

import com.kratos.api.tools.ServiceNotification;


public class Main extends Activity {

    private static final String  EN_MARCHE                            = "en marche";
    private static final int  TIME_FREQUENCE                            = 6000;
    private static final String  EN_ARRET                            = "en arret";
    public static final String  ANDROID_IDENTIFIANT                            = "android01";
    
    EditText editFrequence,editIdentifiant ;
    Spinner inputEntreprise;

	private static String frequence, codeService;
	private static boolean isFinTraitement = false;
	private static boolean isOkTransaction = false;
	private static int suiviUSSD = 0;
	private static String entreprise;
	public static String identifiant, telephone, montant, identifiant_transaction, service_serveur;
	 TextView textFonctionnement;
	ArrayList<String> list_service, list_code_service;
	protected String tempFrequence;
	protected String tempIdentifiant;
	protected boolean isConfiguration = false ;
	protected boolean isStart = false;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.main);

		// --- AJOUT DE LA DEMANDE DE PERMISSION SMS ---
        // --- AJOUT DE LA DEMANDE DE PERMISSION SMS (Version compatible) ---
        if (androidx.core.content.ContextCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_SMS)
                != PackageManager.PERMISSION_GRANTED) {

            androidx.core.app.ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.RECEIVE_SMS, Manifest.permission.READ_PHONE_STATE, Manifest.permission.CALL_PHONE}, 1);
        }

		Button buttonDemarrer=(Button)findViewById(R.id.buttonDemarrer); 
		Button buttonArreter=(Button)findViewById(R.id.buttonArreter); 
		Button buttonValidation=(Button)findViewById(R.id.buttonValidation); 
		
		textFonctionnement=(TextView)findViewById(R.id.textFonctionnement); 
		
		editFrequence =(EditText)findViewById(R.id.frequence); 
		inputEntreprise =(Spinner)findViewById(R.id.inputEntreprise); 
		editIdentifiant =(EditText)findViewById(R.id.identifiant); 
		
		// Création de la liste de service
		list_service = new ArrayList<String>();
		list_service.add("Orange - Deposit/Withdrawal");
		list_service.add("Orange - Withdrawal");
		list_service.add("Orange - Deposit");
		list_service.add("Orange - Airtime");
		list_service.add("MTN - Withdrawal");
		list_service.add("MTN - Deposit");
		list_service.add("MTN - Airtime");
		
		// Création de la liste des codes service
		list_code_service = new ArrayList<String>();
		list_code_service.add("112");
		list_code_service.add("12");
		list_code_service.add("11");
		list_code_service.add("10");
		list_code_service.add("22");
		list_code_service.add("21");
		list_code_service.add("20");
		
		
		
		ArrayAdapter<String> adapter = new ArrayAdapter<String>( this, R.layout.spinner_modele, list_service ); // adapter du spinner
		 
		adapter.setDropDownViewResource ( R.layout.simple_list_table );
		inputEntreprise.setAdapter( adapter );
		afficheTypeService(); // ajout d'un listener au spinner

			        
		/** Démarrage du service de notifications **/
       
		buttonValidation.setOnClickListener(new OnClickListener()
	        {
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				tempFrequence = editFrequence.getText().toString() ;
				tempIdentifiant = editIdentifiant.getText().toString();
				
				
				if ( tempFrequence == null ) 
				{
					isConfiguration = false;
					editFrequence.setError( "Veuillez entrer une fréquence" );
					editFrequence.requestFocus();
				}
					
				
				else if ( tempIdentifiant == null ) 
				{
					isConfiguration = false;
					editIdentifiant.setError( "Veuillez entrer un identifiant" );
				}
					
				else {
					if (!Pattern.matches("[0-9]+", tempFrequence))
					{
						isConfiguration = false;
						editFrequence.setError( "Veuillez entrer un nombre entier" );	
					}
							
					else if (Integer.parseInt(tempFrequence)<=TIME_FREQUENCE)
					{
						isConfiguration = false;
						editFrequence.setError( "La fréquence doit etre > "+TIME_FREQUENCE+ " ms" );	
					}
						
					else if (tempIdentifiant == null)
					{
						isConfiguration = false;
						editIdentifiant.setError( "Identifiant inconnu" );
					}
						
					
					else {
						frequence = tempFrequence;
						identifiant = tempIdentifiant;
						isConfiguration = true;
						 putVibreur();
						 Toast.makeText(getApplicationContext(), "Paramétrage OK" , Toast.LENGTH_SHORT).show();
					}

					
				}

				
			}
	        });
        
		
        buttonDemarrer.setOnClickListener(new OnClickListener()
	        {
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				if (isConfiguration )
				{
					if (!isStart)
					{
						startService( new Intent( Main.this, ServiceNotification.class ) );
						textFonctionnement.setText(EN_MARCHE);
						isStart = true;
						Toast.makeText(getApplicationContext(), "Démarrage du service" , Toast.LENGTH_SHORT).show();
						putVibreur();
					}
					
					else Toast.makeText(getApplicationContext(), "Service en cours !" , Toast.LENGTH_SHORT).show();
					
				}
				
				else {
					Toast.makeText(getApplicationContext(), "Paramétrage incorrect !" , Toast.LENGTH_SHORT).show();
				}
				 
			}
	        });
		 
        buttonArreter.setOnClickListener(new OnClickListener()
	        {
			@Override
			public void onClick(View v) {
				// TODO Auto-generated method stub
				
				if(isStart)
				{
					 stopService( new Intent( Main.this, ServiceNotification.class ) );
					 textFonctionnement.setText(EN_ARRET);
					 isStart = false;
					 //Toast.makeText(getApplicationContext(), "Arret du service" , Toast.LENGTH_SHORT).show();
				}
				 
			}
	        });
	}
	/*
	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		// Inflate the menu; this adds items to the action bar if it is present.
		getMenuInflater().inflate(R.menu.main, menu);
		return true;
	}
/*
	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		// Handle action bar item clicks here. The action bar will
		// automatically handle clicks on the Home/Up button, so long
		// as you specify a parent activity in AndroidManifest.xml.
		int id = item.getItemId();
		if (id == R.id.action_settings) {
			return true;
		}
		return super.onOptionsItemSelected(item);
	}
*/
	public static String getIdentifiant() {
		return identifiant;
	}

	public void setIdentifiant(String identifiant) {
		this.identifiant = identifiant;
	}

	public static String getEntreprise() {
		return entreprise;
	}

	public void setEntreprise(String entreprise) {
		this.entreprise = entreprise;
	}

	public static String getFrequence() {
		return frequence;
	}

	public void setFrequence(String frequence) {
		this.frequence = frequence;
	}
	
 /*
  * Gestion de la sélection au niveau du spinner du type de service
  */
	public void afficheTypeService() {
		inputEntreprise.setOnItemSelectedListener( new OnItemSelectedListener() {
            public void onItemSelected( AdapterView<?> parent, View view, int position, long id ) {
                //typeService = (String) parent.getSelectedItem();

                //spinnerPosition = position;
                setCodeService(list_code_service.get( position ));
                
                if (position == 0 || position == 1 || position == 2 || position == 3)
                	setEntreprise("orange"); 
                else setEntreprise("mtn");
                
                   }

            public void onNothingSelected( AdapterView<?> parent ) {
            	setCodeService(list_code_service.get( 0 )); // Choix par défaut = Orange Money
            	setEntreprise("orange"); 
            }
        } );
    }
	
	public void putVibreur() {
        Vibrator Levibreur = (Vibrator) getSystemService( Context.VIBRATOR_SERVICE );
        // long[] vibr = {1000l+100,1000l+300};
        // v.vibrate(500);
        Levibreur.vibrate( 300 );
    }
	
@Override
 protected void onPause () {
	 
	 super.onPause();
 }

@Override
protected void onResume () {
	 
	 super.onResume();
}

@Override
public void onSaveInstanceState( Bundle savedInstanceState ) {
    super.onSaveInstanceState( savedInstanceState );
    // Save UI state changes to the savedInstanceState.
    // This bundle will be passed to onCreate if the process is
    // killed and restarted.
    savedInstanceState.putStringArrayList( "list_service", list_service);
    savedInstanceState.putStringArrayList( "list_service", list_code_service);
    // infos liees é Logic
    savedInstanceState.putString( "identifiant", identifiant );
    savedInstanceState.putString( "frequence", frequence );
    savedInstanceState.putString( "entreprise", entreprise );
    savedInstanceState.putString( "codeService", codeService );
	savedInstanceState.putString( "service_serveur", service_serveur );

    savedInstanceState.putBoolean("isStart", isStart);
    savedInstanceState.putBoolean("isConfiguration", isConfiguration);
   
    

}

@Override
public void onRestoreInstanceState( Bundle savedInstanceState ) {
    super.onRestoreInstanceState( savedInstanceState );
    // Restore UI state from the savedInstanceState.
    // This bundle has also been passed to onCreate.
   
    list_service = new ArrayList<String>();
    list_service = savedInstanceState.getStringArrayList( "list_service" );
    
    list_code_service = new ArrayList<String>();
    list_code_service = savedInstanceState.getStringArrayList( "list_code_service" );
    
    identifiant = savedInstanceState.getString( "identifiant" );
    frequence = savedInstanceState.getString( "frequence" );
    entreprise = savedInstanceState.getString( "entreprise" );
    codeService = savedInstanceState.getString( "codeService" );
	service_serveur = savedInstanceState.getString( "service_serveur" );
    
    isStart = savedInstanceState.getBoolean( "isStart");
    isConfiguration = savedInstanceState.getBoolean( "isConfiguration");
    
    /*
     *  Gestion du réaffichage des données
     */
    
    if (isStart)
    	 textFonctionnement.setText(EN_MARCHE);
    else textFonctionnement.setText(EN_ARRET);
    editIdentifiant.setText(identifiant);
    editFrequence.setText(frequence);
    

}  
@Override
public void onBackPressed() {
    // TODO Auto-generated method stub
    // super.onBackPressed();
}
public static String getCodeService() {
	return codeService;
}
public static void setCodeService(String codeService) {
	Main.codeService = codeService;
}
public static String getTelephone() {
	return telephone;
}
public static void setTelephone(String telephone) {
	Main.telephone = telephone;
}
public static String getMontant() {
	return montant;
}
public static void setMontant(String montant) {
	Main.montant = montant;
}
public static boolean isFinTraitement() {
	return isFinTraitement;
}
public static void setFinTraitement(boolean isFinTraitement) {
	Main.isFinTraitement = isFinTraitement;
}
public static boolean isOkTransaction() {
	return isOkTransaction;
}
public static void setOkTransaction(boolean isOkTransaction) {
	Main.isOkTransaction = isOkTransaction;
}
public static int getSuiviUSSD() {
	return suiviUSSD;
}
public static void setSuiviUSSD(int suiviUSSD) {
	Main.suiviUSSD = suiviUSSD;
}
public static String getIdentifiant_transaction() {
	return identifiant_transaction;
}
public static void setIdentifiant_transaction(String identifiant_transaction) {
	Main.identifiant_transaction = identifiant_transaction;
}
public static void setServiceServeur(String serviceServeur) {
	Main.service_serveur = serviceServeur ;
	}
	public static String getServiceServeur() {
		return service_serveur;
	}
}
