package com.residence.elkoffa;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleOwner;

import com.google.android.datatransport.runtime.BuildConfig;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import org.jetbrains.annotations.NotNull;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URL;
import java.util.Map;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import static android.provider.CalendarContract.CalendarCache.URI;

public class FireBaseMessagingService extends FirebaseMessagingService
        implements
        OnTokenToServerResponse,
        LifecycleOwner {

    private static final String TAG = FireBaseMessagingService.class.getSimpleName();
    private String CHANNEL_ID = "channel_id";
    private String incomingMessage;
    private String code;
    private EncryptionData encryptionData;


    // [START receive_message]
    @Override
    public void onMessageReceived(@NotNull RemoteMessage remoteMessage) {
        // [START_EXCLUDE]
        // There are two types of messages data messages and notification messages. Data messages
        // are handled
        // here in onMessageReceived whether the app is in the foreground or background. Data
        // messages are the type
        // traditionally used with GCM. Notification messages are only received here in
        // onMessageReceived when the app
        // is in the foreground. When the app is in the background an automatically generated
        // notification is displayed.
        // When the user taps on the notification they are returned to the app. Messages
        // containing both notification
        // and data payloads are treated as notification messages. The Firebase console always
        // sends notification
        // messages. For more see: https://firebase.google.com/docs/cloud-messaging/concept-options
        // [END_EXCLUDE]

        // TODO(developer): Handle FCM messages here.
        // Not getting messages here? See why this may be: https://goo.gl/39bRNJ

        //ClientSocketIO socketIO = new ClientSocketIO()

        //Log.d(TAG, "Fitebase message : " + remoteMessage.toString());
        encryptionData = new EncryptionData();

        if (BuildConfig.DEBUG) {
            Log.d(TAG, "From: " + remoteMessage.getFrom());
        }

        // Check if message contains a data payload.
        if (remoteMessage.getData().size() > 0) {
            if (BuildConfig.DEBUG) {
                Log.d(TAG, "Message data payload: " + remoteMessage.getData());
            }
            Map<String, String> data = remoteMessage.getData();
            if (BuildConfig.DEBUG) {
                Log.d(TAG, "code message : " + data.get("code"));
            }

            code = data.get("code");

            //reccuperer le message body mode text
            try {
                incomingMessage = encryptionData.decrypt128(data.get("body"));
                if (BuildConfig.DEBUG) {
                    Log.d(TAG, "commande message : " + incomingMessage);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
/*
            if(code.equals("220")){
                Intent broadcast = new Intent("validerNumero");
                broadcast.putExtra("data", incomingMessage);
                sendBroadcast(broadcast);
            }else if(code.equals("visiter")){
                createNotificationChannel();
                //visiterNotification(incomingMessage);
                visiterNotification(data);
            }else{
                //if(code.equals("101")) {
                createNotificationChannel();
                validerNotification(incomingMessage);
                //}
            }
*/
            if (/* Check if data needs to be processed by long running job */ true) {
                if (BuildConfig.DEBUG) {
                    Log.d(TAG, "handle message within long process job");
                }
                // For long-running tasks (10 seconds or more) use WorkManager.
                //scheduleJob(data);
                if (code.equals("220")) {
                    Intent broadcast = new Intent("validerNumero");
                    broadcast.putExtra("data", incomingMessage);
                    sendBroadcast(broadcast);
                } else if (code.equals("visiter")) {
                    createNotificationChannel();
                    //visiterNotification(incomingMessage);
                    visiterNotification(data);
                } else {
                    //if(code.equals("101")) {
                    createNotificationChannel();
                    validerNotification(incomingMessage);
                    //}
                }
            } else {
                if (BuildConfig.DEBUG) {
                    Log.d(TAG, "handle message in within 10 secondes");
                }
                if (code.equals("220")) {
                    Intent broadcast = new Intent("validerNumero");
                    broadcast.putExtra("data", incomingMessage);
                    sendBroadcast(broadcast);
                } else if (code.equals("visiter")) {
                    createNotificationChannel();
                    //visiterNotification(incomingMessage);
                    visiterNotification(data);
                } else {
                    //if(code.equals("101")) {
                    createNotificationChannel();
                    validerNotification(incomingMessage);
                    //}
                }
                // Handle message within 10 seconds
                //handleNow(data);
            }

        }

        // Check if message contains a notification payload.
        if (remoteMessage.getNotification() != null) {
            if (BuildConfig.DEBUG) {
                Log.d(TAG, "Message Notification Body: " + remoteMessage.getNotification().getBody());
            }
            createNotificationChannel();
            customNotification(remoteMessage.getNotification());
        }

    }


    // [START on_new_token]

    /**
     * Called if InstanceID token is updated. This may occur if the security of
     * the previous token had been compromised. Note that this is called when the InstanceID token
     * is initially generated so this is where you would retrieve the token.
     */
    @Override
    public void onNewToken(@NotNull String token) {

        if (BuildConfig.DEBUG) {
            Log.d(TAG, "Refreshed token: " + token);
        }

        // If you want to send messages to this application instance or
        // manage this apps subscriptions on the server side, send the
        // Instance ID token to your app server.
        sendRegistrationToServer(token);
        ProfileDataBase profileDataBase = new ProfileDataBase(this);
        profileDataBase.updateFirToken(token);
    }
    // [END on_new_token]


    public void sendRegistrationToServer(String token) {

        ProfileDataBase profileDataBase = new ProfileDataBase(getBaseContext());
        JSONObject object = profileDataBase.getProfileData();
        try {
            OkHttpClient client = new OkHttpClient();
            RequestBody requestBody = new MultipartBody.Builder().setType(MultipartBody.FORM)
                    .addFormDataPart("pseudo", object.getString("Pseudo"))
                    .addFormDataPart("token", token)
                    .build();

            Request request = new Request.Builder()
                    .url("https://elkoffa.com/android_save_token")
                    .post(requestBody)
                    .build();


            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    if (BuildConfig.DEBUG) {
                        Log.d("BELKACEM", "failed to succeed");
                    }
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    if (response.isSuccessful()) {
                        String resultPhone = response.body().string();

                        try {
                            JSONObject jsonOb = new JSONObject(resultPhone);
                            if (jsonOb.has("result")) {
                                String resultat = jsonOb.getString("result");

                            } else {
                                //Toast.makeText(getApplicationContext(), "un problem est survenu lors du telechargement.", Toast.LENGTH_SHORT).show();
                                if (BuildConfig.DEBUG) {
                                    Log.d(TAG, "un problem est survenu lors du telechargement. : ");
                                }
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                    }

                }
            });


        } catch (JSONException e) {
            e.getMessage();
        }

    }


    @NonNull
    @Override
    public Lifecycle getLifecycle() {
        return null;
    }


    @Override
    public void onTokenToServerResponse(String message) {

    }


    private void handleNow(Map<String, String> data) {

        if (data.get("title").equals("Commande Valider")) {
            createNotificationChannel();
            //validerNotification();
        }

    }


    private void scheduleJob(Map<String, String> data) {


    }


    private void createNotificationChannel() {
        // Create the NotificationChannel, but only on API 26+ because
        // the NotificationChannel class is new and not in the support library
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = getString(R.string.channel_name);
            String description = getString(R.string.channel_description);
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);
            // Register the channel with the system; you can't change the importance
            // or other notification behaviors after this
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }


    private void customNotification(RemoteMessage.Notification notification) {

        //Uri alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        Uri alarmSound = Uri.parse("android.resource://"
                + this.getPackageName() + "/" + R.raw.beep_message_tone);

        EncryptionData encryptionData = new EncryptionData();

        String incomingMessage = "";

        JSONObject object;

        try {
            incomingMessage = encryptionData.decrypt128(notification.getBody());
            if (BuildConfig.DEBUG) {
                Log.d(TAG, "commande message : " + incomingMessage);
            }
            object = new JSONObject(incomingMessage);
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Create an explicit intent for an Activity in your app
        Intent intent = new Intent(this, MapsActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        intent.putExtra("message", incomingMessage);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)

                .setSmallIcon(R.drawable.ic_logo_elkoffa)
                .setContentTitle("My notification")
                .setContentText("Much longer text that cannot fit one line...")
                //.setStyle(new NotificationCompat.BigTextStyle()
                //.bigText("Much longer text that cannot fit one line..."))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                //.setSound()
                // Set the intent that will fire when the user taps the notification
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setSound(alarmSound);
        //builder.setDefaults(Notification.DEFAULT_SOUND);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
        // notificationId is a unique int for each notification that you must define
        if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return;
        }
        notificationManager.notify(1, builder.build());

    }


    private void validerNotification(String notification) {


        String textNotification = "";
        String titreNotification = "";

        try {

            JSONObject object = new JSONObject(notification);
            if (object.getInt("Code") == 98) {
                titreNotification = "Commande Prete";
                textNotification = "Votre Commande est Prete Pour le PickUp.!";
            } else if (object.getInt("Code") == 99) {
                titreNotification = "Commande Picket";
                textNotification = "Votre Commande est Prise par le livreur.!";
            } else if (object.getInt("Code") == 101) {
                titreNotification = "Commande en Route";
                textNotification = "Votre Commande est sur la route vers chez Vous.!";
            } else if (object.getInt("Code") == 102) {
                titreNotification = "Commande est Arrivée";
                textNotification = "Votre Commande est arriver chez vous le livreur vous appelera incessament.!";
            } else if (object.getInt("Code") == 103) {
                titreNotification = "Reception";
                textNotification = "Encaissement effectuer. Merci d'avoire choisie elkoffa.com.!";
            } else if (object.getInt("Code") == 110) {
                titreNotification = "Annulation";
                textNotification = "Votre commande est annulée par etablissement.!";
            } else if (object.getInt("Code") == 121) {
                titreNotification = "Annulation";
                textNotification = "Votre commande est annulée par le Livreur.!";
            } else if (object.getString("Code").equals("visiter")) {

            }


            //Uri alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
            Uri alarmSound = Uri.parse("android.resource://"
                    + this.getPackageName() + "/" + R.raw.beep_message_tone);

            // Create an explicit intent for an Activity in your app
            Intent intent = new Intent(this, MapsActivity.class);
            intent.putExtra("message", notification);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT);

            NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)

                    .setSmallIcon(R.drawable.ic_logo_elkoffa)
                    .setContentTitle(titreNotification)
                    .setContentText(textNotification)
                    //.setStyle(new NotificationCompat.BigTextStyle()
                    //        .bigText("Much longer text that cannot fit one line..."))
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                    //.setSound()
                    // Set the intent that will fire when the user taps the notification
                    .setContentIntent(pendingIntent)
                    .setAutoCancel(true)
                    .setSound(alarmSound);
            //builder.setDefaults(Notification.DEFAULT_SOUND);

            NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
            // notificationId is a unique int for each notification that you must define
            if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                // TODO: Consider calling
                //    ActivityCompat#requestPermissions
                // here to request the missing permissions, and then overriding
                //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                //                                          int[] grantResults)
                // to handle the case where the user grants the permission. See the documentation
                // for ActivityCompat#requestPermissions for more details.
                return;
            }
            notificationManager.notify(1, builder.build());

        } catch (JSONException e) {
            e.getMessage();
        }

    }


    private void visiterNotification(Map<String, String> notification) {

        Log.d(TAG, "visiter notification");

        String textNotification = "";
        String titreNotification = "";

        try {

            URL url = new URL(notification.get("image"));
            Bitmap bitmap = BitmapFactory.decodeStream(url.openConnection().getInputStream());
            //Bitmap bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), Uri.parse(notification.get("image")));

            String myMessage = encryptionData.decrypt128(notification.get("body"));

            JSONObject object = new JSONObject(myMessage);

            //Uri alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
            Uri alarmSound = Uri.parse("android.resource://"
                    + this.getPackageName() + "/" + R.raw.beep_message_tone);

            // Create an explicit intent for an Activity in your app
            Intent intent = new Intent(this, MapsActivity.class);
            //try {
            //intent.putExtra("visiter", object.getJSONObject("object").toString());
            intent.putExtra("visiter", object.toString());
            //}catch (JSONException e){
            //    e.getMessage();
            //}
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT);

            NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)

                    .setSmallIcon(R.drawable.ic_logo_elkoffa)
                    .setContentTitle(notification.get("title"))
                    .setContentText(notification.get("message"))
                    .setStyle(new NotificationCompat.BigTextStyle()
                            .bigText(notification.get("message")))
                    //.setStyle(new NotificationCompat.BigTextStyle()
                    //        .bigText("Much longer text that cannot fit one line..."))
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                    //.setSound()
                    // Set the intent that will fire when the user taps the notification
                    .setContentIntent(pendingIntent)
                    .setAutoCancel(true)
                    //.setLargeIcon(bitmap)
                    .setStyle(new NotificationCompat.BigPictureStyle()
                            .bigPicture(bitmap))
                    .setSound(alarmSound);
            //builder.setDefaults(Notification.DEFAULT_SOUND);

            NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
            // notificationId is a unique int for each notification that you must define
            if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                // TODO: Consider calling
                //    ActivityCompat#requestPermissions
                // here to request the missing permissions, and then overriding
                //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                //                                          int[] grantResults)
                // to handle the case where the user grants the permission. See the documentation
                // for ActivityCompat#requestPermissions for more details.
                return;
            }
            notificationManager.notify(1, builder.build());

        }catch (Exception e){
            e.getMessage();
        }

    }





}