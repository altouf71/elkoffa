package com.residence.elkoffa;

import android.app.Activity;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.location.Location;
import android.os.Binder;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.PowerManager;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.core.app.NotificationCompat;

import org.json.JSONException;
import org.json.JSONObject;

import static androidx.core.app.NotificationCompat.PRIORITY_MIN;

import com.google.android.datatransport.runtime.BuildConfig;

public class ConnectionService extends Service implements
        OnSocketIoDeconnectionListener
        ,OnPongListener
        ,OnSocketIoNewMessageListener
        ,OnSocketIoConnexionListener
{



    BroadcastReceiver myReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if(intent.getAction().equalsIgnoreCase("buttonAccept")){
                //Intent acceuil = new Intent(getApplicationContext(),Acceuil.class);
                //acceuil.putExtra("data", message);
                //acceuil.putExtra("message", "acceptFromService");
                //startActivity(acceuil);
            }
        }
    };


    private static final String TAG = ConnectionService.class.getSimpleName();
    private int ID_SERVICE = 1405;
    private SocketIO socketIO;
    private PowerManager.WakeLock wakeLock;
    public Handler handler;
    private String myLoginPseudo;
    private Thread thread;
    private MyBinder myBinder = new MyBinder();
    private Callbacks activity;




    @RequiresApi(Build.VERSION_CODES.O)
    private String createNotificationChannel(NotificationManager notificationManager){
        String channelId = "my_service_channelid";
        String channelName = "My Foreground Service";
        NotificationChannel channel = new NotificationChannel(channelId, channelName, NotificationManager.IMPORTANCE_HIGH);
        // omitted the LED color
        channel.setImportance(NotificationManager.IMPORTANCE_NONE);
        channel.setLockscreenVisibility(Notification.VISIBILITY_PRIVATE);
        notificationManager.createNotificationChannel(channel);
        return channelId;
    }








    @Override
    public void onCreate() {
        super.onCreate();

        registerReceiver(myReceiver, new IntentFilter("buttonAccept"));
        if (BuildConfig.DEBUG) {
            Log.d("SERVICE", "onCreate");
        }

        // Create the Foreground Service
        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        String channelId = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O ? createNotificationChannel(notificationManager) : "";
        NotificationCompat.Builder notificationBuilder = new NotificationCompat.Builder(this, channelId);
        Notification notification = notificationBuilder.setOngoing(true)
                .setSmallIcon(R.mipmap.ic_launcher_adaptive_back)
                .setPriority(PRIORITY_MIN)
                .setCategory(NotificationCompat.CATEGORY_SERVICE)
                .build();
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            startForeground(ID_SERVICE, notification);
        }else{
            startForeground(ID_SERVICE, notification);
        }
        if (BuildConfig.DEBUG) {
            Log.d("SERVICE", "la je suis dans le onCreate");
        }

        PowerManager powerManager = (PowerManager) getSystemService(POWER_SERVICE);
        wakeLock = powerManager.newWakeLock(PowerManager.SCREEN_DIM_WAKE_LOCK |
                PowerManager.ON_AFTER_RELEASE, "MyApp::MyWakelockTag" );


    }






    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        super.onStartCommand(intent, flags, startId);

        if(socketIO != null) {
            if (!socketIO.isConected()) {
                //if (thread == null || !thread.isAlive()) {
                if (BuildConfig.DEBUG) {
                    Log.d("SERVICE", "starting tcp from rebind");
                    Log.d("SERVICE", "la je suis onStartCommand la ou je devrais pas");
                    Log.d("SERVICE", "la valeur de startId : " + startId);
                }

                //PowerManager powerManager = (PowerManager) getSystemService(POWER_SERVICE);
                //wakeLock = powerManager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "MyApp::MyWakelockTag");
                //try {
                //    ProfileDataBase profileDataBase = new ProfileDataBase(this);
                //    socketIO = new SocketIO(this, profileDataBase.getProfileData().getString("Pseudo"));
                //} catch (JSONException e) {
                //    e.getMessage();
                //}
                socketIO.reconnect();

            }
        }else{
            try {
                ProfileDataBase profileDataBase = new ProfileDataBase(this);
                socketIO = new SocketIO(this, profileDataBase.getProfileData().getString("Pseudo"));
                socketIO.setOnSocketIoConnexionListener(this);
                socketIO.setOnSocketIoDeconnectionListener(this);
                socketIO.setOnPongListener(this);
                socketIO.setOnSocketIoNewMessageListener(this);
            } catch (JSONException e) {
                e.getMessage();
            }
        }
        // We want this service to continue running until it is explicitly
        // stopped, so return sticky.
        return Service.START_STICKY;
    }






/*
    @Override
    public void onTaskRemoved(Intent rootIntent) {
        Intent restartService = new Intent(getApplicationContext(), this.getClass());
        restartService.setPackage(getPackageName());
        PendingIntent restartServicePI = PendingIntent.getService(
                getApplicationContext(), 1, restartService,
                PendingIntent.FLAG_ONE_SHOT);
        AlarmManager alarmService = (AlarmManager)getApplicationContext().getSystemService(Context.ALARM_SERVICE);
        alarmService.set(AlarmManager.ELAPSED_REALTIME, SystemClock.elapsedRealtime() +1000, restartServicePI);
    }
*/






    @Override
    public void onRebind(Intent intent) {
        super.onRebind(intent);
        if (BuildConfig.DEBUG) {
            Log.d("SERVICE", "is onRebind");
        }
        if(socketIO != null) {
            if (!socketIO.isConected()) {
                //try {
                //    ProfileDataBase profileDataBase = new ProfileDataBase(this);
                //    socketIO = new SocketIO(this, profileDataBase.getProfileData().getString("Pseudo"));
                //} catch (JSONException e) {
                //    e.getMessage();
                //}
                socketIO.reconnect();
            }
        }else{
            try {
                ProfileDataBase profileDataBase = new ProfileDataBase(this);
                socketIO = new SocketIO(this, profileDataBase.getProfileData().getString("Pseudo"));
            } catch (JSONException e) {
                e.getMessage();
            }
        }

    }






    @Override
    public boolean onUnbind(Intent intent) {
        //locationProvider.onProviderDisabled(getResources().getString(R.string.newLocationProviderAnnuler));
        /*
        Log.d("SERVICE", "service is onUnbind");
        if(!thread.isInterrupted())
            thread.interrupt();
        tcpConnectionToServer.stopTheProcess();
        */
        return true;
    }






    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        if(socketIO != null) {
            if (!socketIO.isConected()) {
                //try {
                //    ProfileDataBase profileDataBase = new ProfileDataBase(this);
                //    socketIO = new SocketIO(this, profileDataBase.getProfileData().getString("Pseudo"));
                //} catch (JSONException e) {
                //    e.getMessage();
                //}
                socketIO.reconnect();
            }
        }else{
            try {
                ProfileDataBase profileDataBase = new ProfileDataBase(this);
                socketIO = new SocketIO(this, profileDataBase.getProfileData().getString("Pseudo"));
            } catch (JSONException e) {
                e.getMessage();
            }
        }
        return myBinder;
    }






    @Override
    public void onDestroy() {
        if (BuildConfig.DEBUG) {
            Log.i("SERVICE", "ondestroy!");
        }
        super.onDestroy();

        socketIO.deconnection();

        Intent broadcastIntent = new Intent("ac.in.ActivityRecognition.RestartSensor");
        sendBroadcast(broadcastIntent);
    }






    //Here Activity register to the service as Callbacks client
    public void registerClient(Activity activity){
        this.activity = (Callbacks)activity;
    }



    @Override
    public void onPongListener(long latence) {

        if (BuildConfig.DEBUG) {
            Log.d(TAG, "latence : " + latence);
        }
        if(latence < 30 )
            if (BuildConfig.DEBUG) {
                Log.d(TAG, "excelante connexion ");
            }
        if(latence < 50 && latence > 30)
            if (BuildConfig.DEBUG) {
                Log.d(TAG, "tres bonne connexion ");
            }
        if(latence < 70 && latence > 50)
            if (BuildConfig.DEBUG) {
                Log.d(TAG, "bonne connexion ");
            }
        if(latence < 100 && latence > 70)
            if (BuildConfig.DEBUG) {
                Log.d(TAG, "moyenne connexion ");
            }
        if(latence < 150 && latence > 100)
            if (BuildConfig.DEBUG) {
                Log.d(TAG, "passable connexion ");
            }
        if(latence>150)
            if (BuildConfig.DEBUG) {
                Log.d(TAG, "mauvaise connexion ");
            }


    }


    @Override
    public void onSocketIoDeconnectionListener(boolean connect) {

    }


    @Override
    public void onSocketIoNewMessageListener(JSONObject message) {

    }

    @Override
    public void onSocketConnexionListener(boolean connected) {

    }


    public class MyBinder extends Binder {
        ConnectionService getService() {
            return ConnectionService.this;
        }
    }




    public interface Callbacks{
        public void updateClient(String data);
        public void internetStatus(boolean isOnline);
        public void socketConnecxionErreur(boolean erreur);
        public void networkChanged(boolean network);
        public void handleNewLocation(Location location);
    }






}
