package com.kratos.api.tools;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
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

import javax.net.ssl.HttpsURLConnection;

public class BusinessInterface {

    private static InputStream is                = null;
    private static String      response          = "";
    private static int         timeoutConnection = 5000; // jusqu'à
                                                          // etablissement de la
                                                          // connexion
    private static int         timeoutSocket     = 15000; // Temps d'attente de
                                                          // la reponse complète

    private static int         timeoutManager    = 15000;

    public static String rechargecompte( String Params ) {

        String data = "";

        return data;

    }

 /*   public static String makeHttpRequest( String url, String method,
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
            response = "ECHEC!! Problème de connexion avec le serveur";
            Log.d( "UnsupportedEncod", response );
        } catch ( ClientProtocolException e ) {
            e.printStackTrace();
            response = "ECHEC!! Problème de connexion avec le serveur";
            Log.d( "ClientProtocolException", response );
        } catch ( SocketTimeoutException e ) {
            e.printStackTrace();
            response = "ECHEC!! Le serveur met trop de temps à repondre";
            Log.d( "SocketTimeoutException", response );
        }

        catch ( IOException e ) {
            e.printStackTrace();
            response = "ECHEC!! Problème de connexion avec le serveur";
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
            response = "ECHEC!! Problème de connexion avec le serveur";
            Log.d( "Exception", response );
        }

        return response;
    }*/

    public static String makeHttpRequest(String url, String method, List<NameValuePair> params) {

        InputStream is = null;
        String response = "";
        HttpURLConnection conn = null;

        try {

            if (method == null) method = "GET";

            // 🔹 GET
            if (method.equalsIgnoreCase("GET")) {

                if (params != null) {
                    String paramString = URLEncodedUtils.format(params, "utf-8");
                    url += (url.contains("?") ? "&" : "?") + paramString;
                }

                URL urlObj = new URL(url);
                conn = (HttpURLConnection) urlObj.openConnection();

                conn.setReadTimeout(timeoutSocket);
                conn.setConnectTimeout(timeoutConnection);
                conn.setRequestMethod("GET");
                conn.setDoInput(true);
            }

            // 🔹 POST
            else if (method.equalsIgnoreCase("POST")) {

                URL urlObj = new URL(url);
                conn = (HttpURLConnection) urlObj.openConnection();

                conn.setReadTimeout(timeoutSocket);
                conn.setConnectTimeout(timeoutConnection);
                conn.setRequestMethod("POST");
                conn.setDoInput(true);
                conn.setDoOutput(true);

                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

                if (params != null) {
                    OutputStream os = conn.getOutputStream();
                    BufferedWriter writer = new BufferedWriter(
                            new OutputStreamWriter(os, "UTF-8")
                    );

                    writer.write(URLEncodedUtils.format(params, "utf-8"));
                    writer.flush();
                    writer.close();
                    os.close();
                }
            }

            // 🔹 RESPONSE
            int responseCode = conn.getResponseCode();

            if (responseCode == HttpURLConnection.HTTP_OK) {
                is = conn.getInputStream();
            } else {
                is = conn.getErrorStream();
            }

            // 🔥 FIX CRITIQUE
            if (is != null) {
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(is, "utf-8"), 2048
                );

                StringBuilder sb = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    sb.append(line).append("\n");
                }

                is.close();
                response = sb.toString();
            } else {
                response = "ECHEC!! Réponse vide (" + responseCode + ")";
            }

        } catch (SocketTimeoutException e) {
            Log.e("HTTP_ERROR", "Timeout");
            response = "ECHEC!! Le serveur met trop de temps à repondre";

        } catch (IOException e) {
            Log.e("HTTP_ERROR", "IO: " + e.getMessage());
            response = "ECHEC!! Problème de connexion avec le serveur";

        } catch (Exception e) {
            Log.e("HTTP_ERROR", "Exception: " + e.toString());
            response = "ECHEC!! Erreur inconnue";

        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }

        Log.d("HTTP_RESPONSE", response);
        return response;
    }

    /*public static String makeHttpsRequest( String url, String method,
            List<NameValuePair> params ) {

        return null;
    }
*/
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
