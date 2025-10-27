package com.residence.elkoffa;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.google.android.datatransport.runtime.BuildConfig;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class InternetConnectivityChecking {
    final static int INTERVAL = 1000 * 60 * 2; //2 minutes
    private OnInternetStatusChangeListener internetListener;
    private boolean internet;
    private Handler myHandler;
    private Runnable myRunnable;
    private boolean isRunning;
    //private static boolean getResult = false;
    private boolean params = false;
    private boolean lost = false;
    private boolean recovery = false;
    private OnLostInternetConnectionListener lostInternetConnectionListener;
    private OnRecoveryInternetConnectionListener recoveryInternetConnectionListener;


    public void setOnInternetStatusChangeListener(OnInternetStatusChangeListener listener){
        internetListener = listener;
    }

    public void setOnInternetLostConnectionListener(OnLostInternetConnectionListener connectionListener){
        lostInternetConnectionListener = connectionListener;
    }

    public void setOnInternetRecoveryConnectionListener(OnRecoveryInternetConnectionListener connectionListener){
        recoveryInternetConnectionListener = connectionListener;
    }


    public InternetConnectivityChecking(){
        super();
        internet = false;
        isRunning = false;
    }



    public void callDoEvent(){
        if(!isRunning){
            doEvent();
        }
    }


    public void reSet(){
        isRunning = false;
        myHandler.removeCallbacks(myRunnable);
    }



    private void doEvent() {

        if (BuildConfig.DEBUG) {
            Log.d("CONNECTIVITYCHECK", "le processuce a demmarer");
        }

        myHandler = new Handler(Looper.getMainLooper());

        AtomicReference<String> getResult = new AtomicReference<>();
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        myRunnable = new Runnable() {
            @Override
            public void run() {

                isRunning = true;

                executor.execute(() -> {
                    //Background work here
                    // I made HTTP URL CONNECTION and store server data in result variable
                    OkHttpClient client = new OkHttpClient();
                    client.connectTimeoutMillis();

                    Request request = new Request.Builder()
                            .url("https://www.google.com")
                            .build();

                    try {
                        Response response = client.newCall(request).execute();
                        if(response.isSuccessful()) {
                            params = true;
                            lost = false;
                            recovery = true;
                        }else{
                            params = false;
                            lost = true;
                            recovery = false;
                        }
                    } catch (IOException e) {
                        //e.printStackTrace();
                        params = false;
                        lost = true;
                        recovery = false;
                    }

                    handler.post(() -> {
                        //UI Thread work here
                        internet = params;
                        internetListener.onInternetStatusChange(params);
                        lostInternetConnectionListener.onLostInternetConnectionListener(lost);
                        recoveryInternetConnectionListener.onRecoveryInternetConnectionListener(recovery);
                        //return result;

                    });
                });

                myHandler.postDelayed(this,5000);
            }
        };myRunnable.run();
    }


    public boolean getConnection(){
        return internet;
    }

}