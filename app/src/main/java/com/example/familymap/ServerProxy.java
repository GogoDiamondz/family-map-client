package com.example.familymap;

import com.google.gson.Gson;
import requests.LoginRequest;
import requests.RegisterRequest;
import results.EventsResult;
import results.LoginResult;
import results.PersonsResult;
import results.RegisterResult;

import java.io.*;
import java.net.*;

public class ServerProxy {

    private final String serverHost; // 10.0.2.2 for emulator
    private final String serverPort; // 8080

    public ServerProxy(String serverHost, String serverPort) {
        this.serverHost = serverHost;
        this.serverPort = serverPort;
    }

    public LoginResult login(LoginRequest r) {
        try {
            URL url = new URL("http://" + serverHost + ":" + serverPort + "/user/login");
            HttpURLConnection http = (HttpURLConnection)url.openConnection();
            http.setRequestMethod("POST");
            http.setDoOutput(true);

            http.addRequestProperty("Accept", "application/json");
            http.connect();

            // Serialize request
            Gson gson = new Gson();
            Writer reqBody = new OutputStreamWriter(http.getOutputStream());
            gson.toJson(r, reqBody);
            reqBody.close();

            if (http.getResponseCode() == HttpURLConnection.HTTP_OK) {
                Reader respBody = new InputStreamReader(http.getInputStream());
                return gson.fromJson(respBody, LoginResult.class);
            }
            else {
                System.out.println("ERROR: " + http.getResponseMessage());
                Reader respBody = new InputStreamReader(http.getErrorStream());
                return gson.fromJson(respBody, LoginResult.class);
            }
        }
        catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public RegisterResult register(RegisterRequest r) {
        try {
            URL url = new URL("http://" + serverHost + ":" + serverPort + "/user/register");
            HttpURLConnection http = (HttpURLConnection)url.openConnection();
            http.setRequestMethod("POST");
            http.setDoOutput(true);

            http.addRequestProperty("Accept", "application/json");
            http.connect();

            // Serialize request
            Gson gson = new Gson();
            Writer reqBody = new OutputStreamWriter(http.getOutputStream());
            gson.toJson(r, reqBody);
            reqBody.close();

            if (http.getResponseCode() == HttpURLConnection.HTTP_OK) {
                Reader respBody = new InputStreamReader(http.getInputStream());
                return gson.fromJson(respBody, RegisterResult.class);
            }
            else {
                System.out.println("ERROR: " + http.getResponseMessage());
                Reader respBody = new InputStreamReader(http.getErrorStream());
                return gson.fromJson(respBody, RegisterResult.class);
            }
        }
        catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public PersonsResult persons(String authtoken) {
        try {
            URL url = new URL("http://" + serverHost + ":" + serverPort + "/person");
            HttpURLConnection http = (HttpURLConnection)url.openConnection();
            http.setRequestMethod("GET");
            http.setDoOutput(false);

            http.addRequestProperty("Authorization", authtoken);
            http.addRequestProperty("Accept", "application/json");
            http.connect();

            Gson gson = new Gson();

            if (http.getResponseCode() == HttpURLConnection.HTTP_OK) {
                Reader respBody = new InputStreamReader(http.getInputStream());
                return gson.fromJson(respBody, PersonsResult.class);
            }
            else {
                System.out.println("ERROR: " + http.getResponseMessage());
                Reader respBody = new InputStreamReader(http.getErrorStream());
                return gson.fromJson(respBody, PersonsResult.class);
            }
        }
        catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public EventsResult events(String authtoken) {
        try {
            URL url = new URL("http://" + serverHost + ":" + serverPort + "/event");
            HttpURLConnection http = (HttpURLConnection)url.openConnection();
            http.setRequestMethod("GET");
            http.setDoOutput(false);

            http.addRequestProperty("Authorization", authtoken);
            http.addRequestProperty("Accept", "application/json");
            http.connect();

            Gson gson = new Gson();

            if (http.getResponseCode() == HttpURLConnection.HTTP_OK) {
                Reader respBody = new InputStreamReader(http.getInputStream());
                return gson.fromJson(respBody, EventsResult.class);
            }
            else {
                System.out.println("ERROR: " + http.getResponseMessage());
                Reader respBody = new InputStreamReader(http.getErrorStream());
                return gson.fromJson(respBody, EventsResult.class);
            }
        }
        catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}
