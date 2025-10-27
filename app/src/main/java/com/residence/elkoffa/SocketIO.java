package com.residence.elkoffa;

import android.app.ActivityManager;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.google.android.datatransport.runtime.BuildConfig;

import org.json.JSONObject;

import java.net.URISyntaxException;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import io.socket.client.IO;
import io.socket.client.Socket;
import io.socket.emitter.Emitter;

//import com.github.nkzawa.emitter.Emitter;
//import com.github.nkzawa.socketio.client.IO;
//import com.github.nkzawa.socketio.client.Socket;

public class SocketIO {

    private OnSocketIoDeconnectionListener socketIoDeconnection;
    private OnSocketIoNewMessageListener socketIoNewMessage;
    private OnPongListener pong;
    private OnSocketIoConnexionListener socketConnexionListener;
    private OnSocketIoCommandeValiderListener socketIoCommandeValiderListener;
    private OnSocketIoTrakingListener socketIoTrakingListener;
    private OnSocketIoCommandeArriverListener socketIoCommandeArriverListener;
    private OnSocketIoCommandeEncaisserListener socketIoCommandeEncaisserListener;
    private OnSocketIoCommandeAnnulerListener commandeAnnulerListener;
    private OnSocketIoCommandePreteListener commandePreteListener;
    private OnSocketIoCommandePicketListener commandePicketListener;
    private boolean mainActivity = true;

    public void setOnSocketIoTrakingListener(OnSocketIoTrakingListener socketIoTraking){
        socketIoTrakingListener = socketIoTraking;
    }


    public void setOnSocketIoCommandeValiderListener(OnSocketIoCommandeValiderListener socketIoCommande){
        socketIoCommandeValiderListener = socketIoCommande;
    }

    public void setOnSocketIoDeconnectionListener(OnSocketIoDeconnectionListener socketIo){
        socketIoDeconnection = socketIo;
    }

    public void setOnSocketIoNewMessageListener(OnSocketIoNewMessageListener messageIo){
        socketIoNewMessage = messageIo;
    }

    public void setOnPongListener(OnPongListener listener){
        pong = listener;
    }

    public void setOnSocketIoConnexionListener(OnSocketIoConnexionListener connexionListener){
        socketConnexionListener = connexionListener;
    }

    public void setOnSocketIoCommandeArriverListener(OnSocketIoCommandeArriverListener commandeArriverListener){
        socketIoCommandeArriverListener = commandeArriverListener;
    }

    public void setOnSocketIoCommandeEncaisserListener(OnSocketIoCommandeEncaisserListener commandeEncaisserListener){
        socketIoCommandeEncaisserListener = commandeEncaisserListener;
    }

    public void setOnSocketIoCommandeAnnulerListener(OnSocketIoCommandeAnnulerListener ioCommandeAnnulerListener){
        commandeAnnulerListener = ioCommandeAnnulerListener;
    }


    public void setOnSocketIoCommandePreteListener(OnSocketIoCommandePreteListener preteListener){
        commandePreteListener = preteListener;
    }

    public void setOnSocketIoCommandePicketListener(OnSocketIoCommandePicketListener picketListener){
        commandePicketListener = picketListener;
    }





    private String TAG = SocketIO.class.getSimpleName();
    private String loginPseudo;
    private Socket mSocket;
    private MyEncryptionData encryptionData;
    private long startTime;
    private Runnable timer;
    private Handler handler;
    private Context context;


    public SocketIO(Context cxt, final String lgnPseudo) {

        loginPseudo = lgnPseudo;

        context = cxt;

        encryptionData = new MyEncryptionData();

        handler = new Handler();

        IO.Options options = new IO.Options();

        //options.forceNew=true;

        options.secure = false;

        options.timeout = 6 * 1000;

        options.reconnection = true;

        options.query = "Auth=" + encryptionData.clientAuthKey() + "&sourse=AndroidClient&identifiant=" + loginPseudo ;

        try {

            mSocket = IO.socket("https://elkoffa.com", options);

        } catch (URISyntaxException e) {

            e.printStackTrace();

        }




        mSocket.on("pong", new Emitter.Listener() {
            @Override
            public void call(final Object... args) {
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override
                    public void run() {
                        if (BuildConfig.DEBUG) {
                            Log.d("ClientSocketIO", "finish time : " + new Date().getTime());
                        }
                        long latency = new Date().getTime() - startTime;
                        if (BuildConfig.DEBUG) {
                            Log.d("ClientSocketIO", "un pong et entree : " + latency);
                        }
                        if(isActivityRunning(ValidationActivity.class)) {
                            if(mSocket != null && mSocket.connected()) {
                                pong.onPongListener(latency);
                            }
                        }
                    }
                });
            }
        });




        timer = new Runnable() {
            @Override
            public void run() {

                if(mSocket.connected()) {
                    startTime = new Date().getTime();
                    if (BuildConfig.DEBUG) {
                        Log.d("tag", "starting time : " + startTime);
                        Log.i("tag", "This'll run 6000 milliseconds later");
                    }
                    mSocket.emit("ping", "");
                }

                handler.postDelayed(this, 6000);
            }
        };timer.run();






        mSocket.on("message", new Emitter.Listener() {
            @Override
            public void call(final Object... args) {
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override
                    public void run() {
                        if (BuildConfig.DEBUG) {
                            Log.d(TAG, "incoming message.......");
                        }
                        String message = null;
                        try {
                            if (BuildConfig.DEBUG) {
                                Log.d(TAG, "brutte : " + args[0].toString());
                            }
                            message = encryptionData.decrypt128(args[0].toString());
                            if (BuildConfig.DEBUG) {
                                Log.d(TAG, "decrypted : " + message);
                            }
                            JSONObject object = new JSONObject(message);

                            if(object.getInt("code") == 121){
                                deconnection();
                            }
                            socketIoNewMessage.onSocketIoNewMessageListener(object);
                        }catch (Exception e){
                            e.printStackTrace();
                        }

                    }
                });
            }
        });






        mSocket.on("commande_valider", new Emitter.Listener() {
            @Override
            public void call(final Object... args) {
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override
                    public void run() {
                        if (BuildConfig.DEBUG) {
                            Log.d(TAG, "incoming message.......");
                        }
                        String message = null;
                        try {
                            if (BuildConfig.DEBUG) {
                                Log.d(TAG, "brutte : " + args[0].toString());
                            }
                            message = encryptionData.decrypt128(args[0].toString());
                            if (BuildConfig.DEBUG) {
                                Log.d(TAG, "decrypted : " + message);
                            }
                            JSONObject object = new JSONObject(message);
                            socketIoCommandeValiderListener.onSocketIoCommandeValiderListener(object);
                        }catch (Exception e){
                            e.printStackTrace();
                        }


                    }
                });
            }
        });






        mSocket.on("commande_arriver", new Emitter.Listener() {
            @Override
            public void call(final Object... args) {
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override
                    public void run() {
                        if (BuildConfig.DEBUG) {
                            Log.d(TAG, "incoming message.......");
                        }
                        String message = null;
                        try {
                            if (BuildConfig.DEBUG) {
                                Log.d(TAG, "brutte : " + args[0].toString());
                            }
                            message = encryptionData.decrypt128(args[0].toString());
                            if (BuildConfig.DEBUG) {
                                Log.d(TAG, "decrypted : " + message);
                            }
                            JSONObject object = new JSONObject(message);
                            socketIoCommandeArriverListener.onSocketIoCommandeArriverListener(object);
                        }catch (Exception e){
                            e.printStackTrace();
                        }


                    }
                });
            }
        });






        mSocket.on("commande_encaisser", new Emitter.Listener() {
            @Override
            public void call(final Object... args) {
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override
                    public void run() {
                        if (BuildConfig.DEBUG) {
                            Log.d(TAG, "incoming message.......");
                        }
                        String message = null;
                        try {
                            if (BuildConfig.DEBUG) {
                                Log.d(TAG, "brutte : " + args[0].toString());
                            }
                            message = encryptionData.decrypt128(args[0].toString());
                            if (BuildConfig.DEBUG) {
                                Log.d(TAG, "decrypted : " + message);
                            }
                            JSONObject object = new JSONObject(message);
                            socketIoCommandeEncaisserListener.onSocketIoCommandeEncaisserListener(object);
                        }catch (Exception e){
                            e.printStackTrace();
                        }


                    }
                });
            }
        });






        mSocket.on("commande_annuler", new Emitter.Listener() {
            @Override
            public void call(final Object... args) {
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override
                    public void run() {
                        if (BuildConfig.DEBUG) {
                            Log.d(TAG, "incoming message.......");
                        }
                        String message = null;
                        try {
                            if (BuildConfig.DEBUG) {
                                Log.d(TAG, "brutte : " + args[0].toString());
                            }
                            message = encryptionData.decrypt128(args[0].toString());
                            if (BuildConfig.DEBUG) {
                                Log.d(TAG, "decrypted : " + message);
                            }
                            JSONObject object = new JSONObject(message);
                            commandeAnnulerListener.onSocketIoCommandeAnnulerListener(object);
                        }catch (Exception e){
                            e.printStackTrace();
                        }
                    }
                });
            }
        });





        mSocket.on("commande_prete", new Emitter.Listener() {
            @Override
            public void call(final Object... args) {
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override
                    public void run() {
                        if (BuildConfig.DEBUG) {
                            Log.d(TAG, "incoming message.......");
                        }
                        String message = null;
                        try {
                            if (BuildConfig.DEBUG) {
                                Log.d(TAG, "brutte : " + args[0].toString());
                            }
                            message = encryptionData.decrypt128(args[0].toString());
                            if (BuildConfig.DEBUG) {
                                Log.d(TAG, "decrypted : " + message);
                            }
                            JSONObject object = new JSONObject(message);
                            commandePreteListener.onSocketIoCommandePreteListener(object);
                        }catch (Exception e){
                            e.printStackTrace();
                        }


                    }
                });
            }
        });






        mSocket.on("commande_picket", new Emitter.Listener() {
            @Override
            public void call(final Object... args) {
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override
                    public void run() {
                        if (BuildConfig.DEBUG) {
                            Log.d(TAG, "incoming message.......");
                        }
                        String message = null;
                        try {
                            if (BuildConfig.DEBUG) {
                                Log.d(TAG, "brutte : " + args[0].toString());
                            }
                            message = encryptionData.decrypt128(args[0].toString());
                            if (BuildConfig.DEBUG) {
                                Log.d(TAG, "decrypted : " + message);
                            }
                            JSONObject object = new JSONObject(message);
                            commandePicketListener.osSocketIoCommandePicketListener(object);
                        }catch (Exception e){
                            e.printStackTrace();
                        }


                    }
                });
            }
        });





        mSocket.on("commande_traking", new Emitter.Listener() {
            @Override
            public void call(final Object... args) {
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override
                    public void run() {
                        if (BuildConfig.DEBUG) {
                            Log.d(TAG, "incoming message.......");
                        }
                        String message = null;
                        try {
                            if (BuildConfig.DEBUG) {
                                Log.d(TAG, "brutte : " + args[0].toString());
                            }
                            message = encryptionData.decrypt128(args[0].toString());
                            Log.d(TAG,"decrypted : " + message);
                            JSONObject object = new JSONObject(message);
                            socketIoTrakingListener.onSocketIoTrakingListener(object);
                        }catch (Exception e){
                            e.printStackTrace();
                        }


                    }
                });
            }
        });






        mSocket.on(Socket.EVENT_DISCONNECT, new Emitter.Listener() {
            @Override
            public void call(Object... args) {
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override
                    public void run() {
                        //handler.removeCallbacks(timer);
                        if(isActivityRunning(ValidationActivity.class)) {
                            socketIoDeconnection.onSocketIoDeconnectionListener(false);
                        }
                    }
                });
            }
        });




        mSocket.on(Socket.EVENT_CONNECT_ERROR, new Emitter.Listener() {
            @Override
            public void call(Object... args) {
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override
                    public void run() {
                        //handler.removeCallbacks(timer);
                        if (BuildConfig.DEBUG) {
                            Log.d("ClientSocketIo", "event connect error");
                            Log.d(TAG, "erreur connexion : " + Arrays.toString(args));
                        }
                        if(isActivityRunning(ValidationActivity.class)) {
                            socketIoDeconnection.onSocketIoDeconnectionListener(false);
                        }
                    }
                });
            }
        });



/*
        mSocket.on(Socket.EVENT_CONNECT_TIMEOU"T", new Emitter.Listener() {
            @Override
            public void call(Object... args) {
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override
                    public void run() {
                        //handler.removeCallbacks(timer);
                        Log.d("ClientSocketIo", "event connect timeout");
                        if(isActivityRunning(ValidationActivity.class)) {
                            socketIoDeconnection.onSocketIoDeconnectionListener(false);
                        }
                    }
                });
            }
        });
*/



        mSocket.on(Socket.EVENT_CONNECT, new Emitter.Listener() {
            @Override
            public void call(Object... args) {
                if (BuildConfig.DEBUG) {
                    Log.d("CLIENTSOCKETIO", "Connected to server......!");
                }
                socketConnexionListener.onSocketConnexionListener(true);
                // new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                //      @Override
                //      public void run() {
                //  timer.run();
                //      }
                //  }, 3000);

            }
        });








        mSocket.connect();
        //mSocket.emit("username",loginPseudo);
    }






    public void sendMessage(String message){
        encryptionData.clientAuthKey();

        try {

            if (BuildConfig.DEBUG) {
                Log.d("MyEncriptionData", "encrypted : " + encryptionData.encrypt128(message));
                Log.d("MyEncriptionData", "decrypted : " + encryptionData.decrypt128(encryptionData.encrypt128(message)));
            }

            mSocket.emit("data", encryptionData.encrypt128(message));
        }catch (Exception e){
            e.printStackTrace();
        }
    }






    public void nouvelleCommande(JSONObject commande){


        encryptionData.clientAuthKey();

        try {

            //Log.d("MyEncriptionData", "encrypted : " + encryptionData.encrypt128(commande));
            //Log.d("MyEncriptionData", "decrypted : " + encryptionData.decrypt128(encryptionData.encrypt128(commande)));

            mSocket.emit("nouvelle-commande", commande);

        }catch (Exception e){
            e.printStackTrace();
        }

    }


    public  void deconnection(){
        mSocket.disconnect();
        mSocket.off("message");
        mSocket.off("commande_valider");
        mSocket.off("commande_arriver");
        mSocket.off("commande_traking");
        //mSocket.off(Socket.EVENT_CONNECT_TIMEOUT);
        mSocket.off(Socket.EVENT_CONNECT_ERROR);
        mSocket.off(Socket.EVENT_DISCONNECT);
        mSocket.off(Socket.EVENT_CONNECT);
        mSocket.off("ping");
        handler.removeCallbacks(timer);
    }



    public void reconnect(){
        if (BuildConfig.DEBUG) {
            Log.d("CLIENTSOCKETIO", "reconnection au serveur");
        }
        mSocket.connect();
        //timer.run();
        //mSocket.emit("username",loginPseudo);
    }




    protected void setNoActivity()
    {
        mainActivity = false;
    }


    public boolean isConected(){

        if(mSocket.connected())
            return true;
        else
            return false;

    }



    protected Boolean isActivityRunning(Class activityClass)
    {
        ActivityManager activityManager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        List<ActivityManager.RunningTaskInfo> tasks = activityManager.getRunningTasks(Integer.MAX_VALUE);

        for (ActivityManager.RunningTaskInfo task : tasks) {
            if (activityClass.getCanonicalName().equalsIgnoreCase(task.baseActivity.getClassName()))
                return true;
        }

        return false;
    }




}
