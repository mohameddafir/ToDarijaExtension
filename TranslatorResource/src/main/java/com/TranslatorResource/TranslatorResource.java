package com.TranslatorResource;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;


import org.json.JSONArray;
import org.json.JSONObject;



import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/TranslatorResource") 
public class TranslatorResource {
	
	 //private static final String GEMINI_URL ="https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent";
     //private static final String API_KEY = "AIzaSyBqYdWiremAW_hO_rZXUT3QqjE4dsAH2l0";
	
     @POST
     @Path("/translate")
     @Consumes(MediaType.TEXT_PLAIN)
     @Produces(MediaType.TEXT_PLAIN)
     public String translate(String english) {
         try {
             String apiKey = "AIzaSyDqobjKIlJk2AI6I0mXR6fYXGXdiGWry-U";
             
             if (apiKey == null || apiKey.isEmpty()) {
                 return "Error: GEMINI_API_KEY not found in environment variables";
             }
             
             String apiUrl = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + apiKey;
             
             String prompt = "Translate the following English text to Moroccan Darija (Moroccan Arabic). Only return the Darija translation, nothing else: " + english;
             
             JSONObject requestBody = new JSONObject();
             JSONArray contents = new JSONArray();
             JSONObject content = new JSONObject();
             JSONArray parts = new JSONArray();
             JSONObject part = new JSONObject();
             
             part.put("text", prompt);
             parts.put(part);
             content.put("parts", parts);
             contents.put(content);
             requestBody.put("contents", contents);
             
             System.out.println("Request: Translating to Darija: " + english);
             
             URL url = new URL(apiUrl);
             HttpURLConnection conn = (HttpURLConnection) url.openConnection();
             conn.setRequestMethod("POST");
             conn.setRequestProperty("Content-Type", "application/json");
             conn.setDoOutput(true);
             
             try (OutputStream os = conn.getOutputStream()) {
                 byte[] input = requestBody.toString().getBytes("utf-8");
                 os.write(input, 0, input.length);
             }
             
             int responseCode = conn.getResponseCode();
             System.out.println("Response Code: " + responseCode);
             
             if (responseCode == HttpURLConnection.HTTP_OK) {
                 BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), "utf-8"));
                 StringBuilder response = new StringBuilder();
                 String line;
                 
                 while ((line = in.readLine()) != null) {
                     response.append(line);
                 }
                 in.close();
                 
                 String responseStr = response.toString();
                 JSONObject jsonResponse = new JSONObject(responseStr);
                 
                 String darijaTranslation = jsonResponse
                     .getJSONArray("candidates")
                     .getJSONObject(0)
                     .getJSONObject("content")
                     .getJSONArray("parts")
                     .getJSONObject(0)
                     .getString("text");
                 
                 System.out.println("Darija translation: " + darijaTranslation);
                 return darijaTranslation.trim();
                 
             } else {
                 BufferedReader errorReader = new BufferedReader(
                     new InputStreamReader(conn.getErrorStream(), "utf-8"));
                 StringBuilder errorResponse = new StringBuilder();
                 String errorLine;
                 
                 while ((errorLine = errorReader.readLine()) != null) {
                     errorResponse.append(errorLine);
                 }
                 errorReader.close();
                 
                 String errorMsg = "HTTP Error " + responseCode + ": " + errorResponse.toString();
                 System.err.println(errorMsg);
                 return errorMsg;
             }
             
         } catch (Exception e) {
             String errorMessage = "Exception: " + e.getClass().getName() + " - " + e.getMessage();
             e.printStackTrace();
             return errorMessage;
         }
     }
}
