package com.kratos.api.tools;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.net.SocketTimeoutException;
import java.util.HashMap;
import java.util.List;

import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.utils.URLEncodedUtils;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.params.BasicHttpParams;
import org.apache.http.params.HttpConnectionParams;
import org.apache.http.params.HttpParams;

import android.util.Log;

public class BusinessInterface {

    private static InputStream is                = null;
    private static String      response          = "";
    private static int         timeoutConnection = 5000; // jusqu'�
                                                          // etablissement de la
                                                          // connexion
    private static int         timeoutSocket     = 15000; // Temps d'attente de
                                                          // la reponse compl�te

    private static int         timeoutManager    = 15000;

    public static String rechargecompte( String Params ) {

        String data = "";

        return data;

    }

    public static String makeHttpRequest( String url, String method,
            List<NameValuePair> params ) {

        // Making HTTP request
        try {

            HttpParams httpParameters = new BasicHttpParams();

            // ConnManagerParams.setTimeout(httpParameters, timeoutManager);
            HttpConnectionParams.setConnectionTimeout( httpParameters, timeoutConnection );
            HttpConnectionParams.setSoTimeout( httpParameters, timeoutSocket );

            // check for request method
            if ( method == "POST" ) {
                // request method is POST

                // defaultHttpClient
                DefaultHttpClient httpClient = new DefaultHttpClient( httpParameters );

                HttpPost httpPost = new HttpPost( url );
                httpPost.setEntity( new UrlEncodedFormEntity( params ) );

                HttpResponse httpResponse = httpClient.execute( httpPost );
                HttpEntity httpEntity = httpResponse.getEntity();
                is = httpEntity.getContent();

            } else if ( method == "GET" ) {

                // request method is GET

                // defaultHttpClient
                DefaultHttpClient httpClient = new DefaultHttpClient( httpParameters );

                String paramString = URLEncodedUtils.format( params, "utf-8" );
                url += "?" + paramString;
                HttpGet httpGet = new HttpGet( url );

                HttpResponse httpResponse = httpClient.execute( httpGet );
                HttpEntity httpEntity = httpResponse.getEntity();
                is = httpEntity.getContent();

            }

        } catch ( UnsupportedEncodingException e ) {
            e.printStackTrace();
            response = "ECHEC!! Probl�me de connexion avec le serveur";
            Log.d( "UnsupportedEncodingException", response );
        } catch ( ClientProtocolException e ) {
            e.printStackTrace();
            response = "ECHEC!! Probl�me de connexion avec le serveur";
            Log.d( "ClientProtocolException", response );
        } catch ( SocketTimeoutException e ) {
            e.printStackTrace();
            response = "ECHEC!! Le serveur met trop de temps � repondre";
            Log.d( "SocketTimeoutException", response );
        }

        catch ( IOException e ) {
            e.printStackTrace();
            response = "ECHEC!! Probl�me de connexion avec le serveur";
            Log.d( "IOException", response );
        }

        try {
            BufferedReader reader = new BufferedReader( new InputStreamReader(
                    is, "utf-8" ), 2048 );
            StringBuilder sb = new StringBuilder();
            String line = null;
            while ( ( line = reader.readLine() ) != null ) {
                sb.append( line + "\n" );
            }
            is.close();
            response = sb.toString();
            Log.d( "response", response );
        } catch ( Exception e ) {
            Log.e( "Buffer Error", "Error converting result " + e.toString() );
            response = "ECHEC!! Probl�me de connexion avec le serveur";
            Log.d( "Exception", response );
        }

        return response;
    }

    public static String makeHttpsRequest( String url, String method,
            List<NameValuePair> params ) {

        return null;
    }

    public static String makeUSSDsRequest( String code, String method,
            List<NameValuePair> params ) {

        return null;
    }

    public List<HashMap<String, String>> parsinghttpResponse( String response ) {

        return null;
    }

    public List<HashMap<String, String>> parsingUSSDResponse( String response ) {

        return null;
    }

}
