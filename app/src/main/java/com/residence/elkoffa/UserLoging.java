package com.residence.elkoffa;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import com.facebook.AccessToken;
import com.facebook.AccessTokenTracker;
import com.facebook.CallbackManager;
import com.facebook.FacebookCallback;
import com.facebook.FacebookException;
import com.facebook.GraphRequest;
import com.facebook.GraphResponse;
import com.facebook.Profile;
import com.facebook.ProfileTracker;
import com.facebook.login.LoginManager;
import com.facebook.login.LoginResult;
import com.facebook.login.widget.LoginButton;
import com.google.android.datatransport.runtime.BuildConfig;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.SignInButton;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;

import org.jetbrains.annotations.NotNull;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Arrays;
import java.util.Objects;
import java.util.UUID;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class UserLoging extends AppCompatActivity {

    private static final String TAG = UserLoging.class.getSimpleName();
    //private FacebookCallback<LoginResult> callback;
    private static final String EMAIL = "email";
    private LoginButton loginButton;
    private GoogleSignInClient mGoogleSignInClient;
    private int RC_SIGN_IN = 1002;
    //private ActivityResultLauncher<Intent> mStartForResult;
    private CallbackManager callbackManager;
    private AccessTokenTracker accessTokenTracker;
    private ProfileTracker profileTracker;

    private Button inscriptionButton;

    private UUID uuid;
    private ProfileDataBase profileDataBase;
    private JSONObject googleJson;
    private JSONObject facebookJson;

    private FrameLayout progressBar;

    private FacebookCallback<LoginResult> callback;

    private boolean newConnexion = false;

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.user_login);

        //ProfileDataBase profileDataBase = new ProfileDataBase(this);
        //profileDataBase.deleteProfileData(1);
        //Log.d(TAG,"profile database : " + profileDataBase.getProfileData().toString());

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setTitle("Login");
        }

        progressBar = (FrameLayout) findViewById(R.id.loginProgressBar);

        profileDataBase = new ProfileDataBase(this);
        googleJson = new JSONObject();
        facebookJson = new JSONObject();

        //profileDataBase.deleteProfileData(1);

        //Log.d(TAG,"uuid : " + UUID.randomUUID());
        //String shortId = RandomStringUtils.randomAlphanumeric(8);
        //RandomStringGenerator errorCodeGenerator = new RandomStringGenerator.Builder()
        //FacebookSdk.sdkInitialize(getApplicationContext());
        // AppEventsLogger.activateApp(this);

        callbackManager = CallbackManager.Factory.create();

        callback = new FacebookCallback<LoginResult>() {
            @Override
            public void onSuccess(LoginResult loginResult) {
                GraphRequest request = GraphRequest.newMeRequest(
                        loginResult.getAccessToken(),
                        new GraphRequest.GraphJSONObjectCallback() {
                            @Override
                            public void onCompleted(JSONObject object, GraphResponse response) {

                                if(BuildConfig.DEBUG) {
                                    Log.v("LoginActivity", response.toString());
                                }

                                // Application code
                                try {
                                    Log.d(TAG, object.getString("id"));
                                    String birthday="";
                                    if(object.has("birthday")){
                                        birthday = object.getString("birthday"); // 01/31/1980 format
                                    }

                                    if (BuildConfig.DEBUG) {
                                        Log.d(TAG, "facebook graphe object : " + object.toString());
                                        Log.d(TAG, "facebook graphe : " + response.toString());
                                    }

                                    JSONObject myobject = new JSONObject();

                                    myobject.put("pseudo", object.getString("name"));
                                    myobject.put("password", object.getString("id"));
                                    myobject.put("nom", object.getString("last_name"));
                                    myobject.put("prenom", object.getString("first_name"));
                                    myobject.put("photoProfile", object.getJSONObject("picture").getJSONObject("data").getString("url"));
                                    if(object.has("email")) {
                                        myobject.put("email", object.getString("email"));
                                    }else{
                                        myobject.put("email", "");
                                    }
                                    myobject.put("profileId", object.getString("id"));
                                    sendToserver(myobject);
                                    LoginManager.getInstance().logOut();

                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }

                            }
                        });
                Bundle parameters = new Bundle();
                parameters.putString("fields", "id, first_name, last_name, name, picture, email, gender, birthday");
                request.setParameters(parameters);
                request.executeAsync();

            }

            @Override
            public void onCancel() {

            }

            @Override
            public void onError(FacebookException error) {
                Log.d(TAG,"facebook error : " + error);
            }
        };



        accessTokenTracker = new AccessTokenTracker() {
            @Override
            protected void onCurrentAccessTokenChanged(@NotNull AccessToken oldToken, @NotNull AccessToken newToken) {
                if (BuildConfig.DEBUG) {
                    //if (newToken.getToken() != null)
                    //Log.d(TAG, "new token : " + newToken.getToken());
                    //if (!oldToken.getToken().isEmpty())
                    //Log.d(TAG, "old token : " + oldToken.getToken());
                }
            }
        };



        profileTracker = new ProfileTracker() {
            @Override
            protected void onCurrentProfileChanged(Profile oldProfile, Profile newProfile) {
                if (BuildConfig.DEBUG) {
                    //if (!newProfile.toString().isEmpty()){
                        //Log.d(TAG, "new profiler : " + newProfile.toString());
                    //}

                    //Log.d(TAG, "old profiler : " + oldProfile.toString());
                }
            }
        };


        loginButton = (LoginButton) findViewById(R.id.login_button);
        accessTokenTracker.startTracking();
        profileTracker.startTracking();
        loginButton.setPermissions(Arrays.asList("public_profile", "email"));
        loginButton.registerCallback(callbackManager, callback);

        inscriptionButton = (Button) findViewById(R.id.loginInscriptionButton);

        inscriptionButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent inscription = new Intent(getApplicationContext(), NouvelleInscription.class);
                startActivity(inscription);
            }
        });


        AccessToken accessToken = AccessToken.getCurrentAccessToken();
        boolean isLoggedIn = accessToken != null && !accessToken.isExpired();


        if(isLoggedIn){
            if (BuildConfig.DEBUG) {
                Log.d(TAG, "facebook is loged in");
            }
            Profile profile = Profile.getCurrentProfile();
            if (BuildConfig.DEBUG) {
                assert profile != null;
                Log.d(TAG, "name from facebook profile : " + profile.getFirstName());
                Log.d(TAG, "last name from facebook profile : " + profile.getLastName());
                Log.d(TAG, "full name from facebook profile : " + profile.getName());
                Log.d(TAG, "facebook id from profile : " + profile.getId());

                //Log.d(TAG, "link uri : " + profile.getLinkUri().toString());
                Log.d(TAG, "photoProfile : " + profile.getProfilePictureUri(50, 50).toString());
                //LoginManager.getInstance().logOut();
            }
        }
        else{
            if(BuildConfig.DEBUG) {
                Log.d(TAG, "facebook is not loged");
            }
        }


        if(BuildConfig.DEBUG) {
            Log.w(TAG, "profile data base : " + profileDataBase.getProfileData().toString());
            //profileDataBase.deleteProfileData(3);
        }


        // Configure sign-in to request the user's ID, email address, and basic
        // profile. ID and basic profile are included in DEFAULT_SIGN_IN.
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .requestId()
                .requestProfile()
                .build();

        // Build a GoogleSignInClient with the options specified by gso.
        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);

        // Set the dimensions of the sign-in button.
        SignInButton signInButton = findViewById(R.id.sign_in_button);
                signInButton.
                setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        signIn();
                    }

                });
        signInButton.setSize(SignInButton.SIZE_STANDARD);

        progressBar.setVisibility(View.GONE);

    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        super.onCreateOptionsMenu(menu);

        //menu.findItem(R.id.).setTitle("Your Text");
        // Return true so that the menu gets displayed.
        return true;
    }



    @Override
    public void onStart() {
        super.onStart();
        //progressBar.setVisibility(View.VISIBLE);
        //signOut();
        // Check for existing Google Sign In account, if the user is already signed in
        // the GoogleSignInAccount will be non-null.
        //GoogleSignInAccount account = GoogleSignIn.getLastSignedInAccount(this);
        //updateUI(account);
        if(profileDataBase.isProfile()){
            sendToServerFromProfile();
        }else{
            newConnexion = true;
          //signOut();
        }
    }





    private void updateUI(@Nullable GoogleSignInAccount account) {
        if (account != null) {
            if(profileDataBase.isProfile())
                sendToServerFromProfile();
            else
                signOut();
        }
    }




    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        callbackManager.onActivityResult(requestCode, resultCode, data);
        super.onActivityResult(requestCode, resultCode, data);

        if (BuildConfig.DEBUG) {
            Log.d(TAG, "facebook in activity result : " + data.getDataString());
        }

        // Result returned from launching the Intent from GoogleSignInClient.getSignInIntent(...);
        if (requestCode == RC_SIGN_IN) {
            // The Task returned from this call is always completed, no need to attach
            // a listener.
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            handleSignInResult(task);
        }
    }




    private void handleSignInResult(Task<GoogleSignInAccount> completedTask) {
        try {
            GoogleSignInAccount account = completedTask.getResult(ApiException.class);
            if(BuildConfig.DEBUG) {
                Log.w(TAG, "display name : " + account.getDisplayName());
                Log.w(TAG, "Email : " + account.getEmail());
                Log.w(TAG, "family name : " + account.getFamilyName());
                Log.w(TAG, "given name : " + account.getGivenName());
                Log.w(TAG, "url photo : " + account.getPhotoUrl());
                Log.w(TAG, "ID : " + account.getId());
            }

            String photo = "";

            if(account.getPhotoUrl() != null){
                photo = String.valueOf(account.getPhotoUrl());
            }else{
                photo = "";
            }

            try {

                JSONObject object = new JSONObject();
                object.put("pseudo", Objects.requireNonNull(account.getDisplayName()));
                object.put("password", Objects.requireNonNull(account.getId()));
                object.put("nom", Objects.requireNonNull(account.getFamilyName()));
                object.put("prenom", Objects.requireNonNull(account.getGivenName()));
                object.put("photoProfile", photo);
                object.put("email", Objects.requireNonNull(account.getEmail()));
                object.put("profileId", account.getId());
                // Signed in successfully, show authenticated UI.
                //sendToserver(account);
                sendToserver(object);
                signOut();
            }catch (JSONException e){
                e.getMessage();
            }
        } catch (ApiException e) {
            // The ApiException status code indicates the detailed failure reason.
            // Please refer to the GoogleSignInStatusCodes class reference for more information.
            if(BuildConfig.DEBUG) {
                Log.w(TAG, "signInResult:failed code=" + e.getStatusCode());
            }
            //updateUI(null);
        }
    }


    private void signIn() {
        Intent signInIntent = mGoogleSignInClient.getSignInIntent();
        startActivityForResult(signInIntent, RC_SIGN_IN);

        // The launcher with the Intent you want to start
        //mStartForResult.launch(mGoogleSignInClient.getSignInIntent());
    }



    // [START signOut]
    private void signOut() {
        mGoogleSignInClient.signOut()
                .addOnCompleteListener(this, new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        // [START_EXCLUDE]
                        //updateUI(null);
                        // [END_EXCLUDE]
                    }
                });
    }
    // [END signOut]

/*
    @Override
    public void onStop() {
        super.onStop();
        accessTokenTracker.stopTracking();
        profileTracker.stopTracking();
    }

    @Override
    public void onResume() {
        super.onResume();
        Profile profile = Profile.getCurrentProfile();

    }

 */
/*
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        callbackManager.onActivityResult(requestCode, resultCode, data);
        super.onActivityResult(requestCode, resultCode, data);
    }
*/

//public void sendToserver(GoogleSignInAccount data){
public void sendToserver(JSONObject data){
    progressBar.setVisibility(View.VISIBLE);
        String photo="";
        String pseudo = "";
        String password = "";
        String nom = "";
        String prenom = "";
        String email = "";
        String profileId = "";
         try {


            //if(data.getPhotoUrl() != null){
            //    photo = String.valueOf(data.getPhotoUrl());
            //}else{
            //    photo = "";
            //}

            googleJson.put("Pseudo", data.getString("pseudo"));
            googleJson.put("Password", data.getString("password"));
            googleJson.put("Photo", data.getString("photoProfile"));

                     pseudo = data.getString("pseudo");
                     password =  data.getString("password");
                     nom =  data.getString("nom");
                     prenom = data.getString("prenom");
                     photo = data.getString("photoProfile");
                     email = data.getString("email");
                     profileId = data.getString("profileId");

        }catch (JSONException e){
            e.getMessage();
        }

        OkHttpClient client = new OkHttpClient();
        RequestBody requestBody = new MultipartBody.Builder().setType(MultipartBody.FORM)
            .addFormDataPart("pseudo", pseudo)
            .addFormDataPart("password", password)
            .addFormDataPart("nom" , nom)
            .addFormDataPart("prenom", prenom)
            .addFormDataPart("photoProfile", photo)
            .addFormDataPart("email", email)
            .addFormDataPart("profileId", profileId)
            .build();

    Request request = new Request.Builder()
            .url("https://elkoffa.com/android_connexion-social")
            .post(requestBody)
            .build();


    client.newCall(request).enqueue(new Callback() {
        @Override
        public void onFailure(Call call, IOException e) {
            if(BuildConfig.DEBUG) {
                Log.d("BELKACEM", "connexion failed to succeed");
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        new AlertDialog.Builder(UserLoging.this)
                                .setTitle("Login")
                                .setMessage("Une erreure de connexion")
                                .setPositiveButton("Ok", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {
                                        Intent reloging = new Intent(getApplicationContext(), RelogingActivity.class);
                                        startActivity(reloging);
                                        finish();
                                    }
                                }).create().show();
                    }
                });

            }
        }


        @Override
        public void onResponse(Call call, Response response) throws IOException {
            if(response.isSuccessful()) {
                String resultPhone = response.body().string();
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {

                        if(BuildConfig.DEBUG) {
                            Log.d("BELKACEM", "succeed");
                            Log.d(TAG, "response : " + resultPhone);
                        }

                        try {
                            JSONObject jsonOb = new JSONObject(resultPhone);
                            if (jsonOb.has("result")) {
                                String resultat = jsonOb.getString("result");
                                if (resultat.equals("inscription")) {

                                    googleJson.put("Ident", jsonOb.getString("ident"));
                                    googleJson.put("Token", jsonOb.getString("token"));
                                    googleJson.put("FirToken", "");
                                    profileDataBase.insertProfileData(googleJson);
                                    sendToServerFromProfile();

                                }else if(resultat.equals("recuperation")) {

                                    googleJson.put("Ident", jsonOb.getString("ident"));
                                    googleJson.put("Token", jsonOb.getString("token"));
                                    googleJson.put("FirToken", "");

                                    profileDataBase.insertProfileData(googleJson);
                                    if (BuildConfig.DEBUG) {
                                        Log.w(TAG, "profile database : " + profileDataBase.getProfileData().toString());
                                    }

                                    sendToServerFromProfile();


                                }else{

                                    profileDataBase.updateToken(jsonOb.getString("token"));

                                }
                            } else {
                                Toast.makeText(getApplicationContext(), "un problem est survenu lors du telechargement.", Toast.LENGTH_SHORT).show();
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                    }
                });

            }

        }
    });


}







 private void sendToServerFromProfile(){

    progressBar.setVisibility(View.VISIBLE);

     JSONObject object = profileDataBase.getProfileData();

     try {
         OkHttpClient client = new OkHttpClient();
         RequestBody requestBody = new MultipartBody.Builder().setType(MultipartBody.FORM)
                 .addFormDataPart("pseudo", object.getString("Pseudo"))
                 .addFormDataPart("password", object.getString("Password"))
                 .addFormDataPart("token", object.getString("Token"))
                 .build();

         Request request = new Request.Builder()
                 .url("https://elkoffa.com/android_reconnexion")
                 .post(requestBody)
                 .build();


         client.newCall(request).enqueue(new Callback() {
             @Override
             public void onFailure(Call call, IOException e) {
                 if (BuildConfig.DEBUG) {
                     Log.d("BELKACEM", "reconnexion failed to succeed");
                 }

                 runOnUiThread(new Runnable() {
                     @Override
                     public void run() {
                         new AlertDialog.Builder(UserLoging.this)
                                 .setTitle("Login")
                                 .setMessage("Une erreure de connexion")
                                 .setPositiveButton("Ok", new DialogInterface.OnClickListener() {
                                     @Override
                                     public void onClick(DialogInterface dialog, int which) {
                                         Intent reloging = new Intent(getApplicationContext(), RelogingActivity.class);
                                         startActivity(reloging);
                                         finish();
                                     }
                                 }).create().show();
                     }
                 });
             }


             @Override
             public void onResponse(Call call, Response response) throws IOException {
                 if (response.isSuccessful()) {
                     String resultPhone = response.body().string();
                     if(BuildConfig.DEBUG) {
                         Log.d("BELKACEM", "response from server : " + resultPhone);
                     }
                     runOnUiThread(new Runnable() {
                         @Override
                         public void run() {


                             try {
                                 JSONObject jsonOb = new JSONObject(resultPhone);
                                 if (jsonOb.has("result")) {
                                     String resultat = jsonOb.getString("result");
                                     if (resultat.equals("reconnexion")) {
                                         if(jsonOb.getBoolean("validity")) {
                                             if(BuildConfig.DEBUG) {
                                                 Log.d("BELKACEM", "token valide");
                                             }
                                             Intent intent = new Intent(getApplicationContext(), MapsActivity.class);
                                             startActivity(intent);
                                             finish();
                                         }
                                     } else {

                                         //profileDataBase.updateToken(jsonOb.getString("Token"));
                                         newTokenFromProfile();
                                     }
                                 } else {
                                     if (jsonOb.has("tokenValidity")) {
                                         Toast.makeText(getApplicationContext(), "un problem est survenu lors du telechargement.", Toast.LENGTH_SHORT).show();
                                         newTokenFromProfile();
                                     }
                                 }
                             } catch (JSONException e) {
                                 e.printStackTrace();
                             }

                         }
                     });

                 }

             }
         });

     }catch (JSONException e){
         e.getMessage();
     }

 }







    private void newTokenFromProfile(){

        progressBar.setVisibility(View.VISIBLE);

        JSONObject object = profileDataBase.getProfileData();

        try {
            OkHttpClient client = new OkHttpClient();
            RequestBody requestBody = new MultipartBody.Builder().setType(MultipartBody.FORM)
                    .addFormDataPart("pseudo", object.getString("Pseudo"))
                    .addFormDataPart("password", object.getString("Password"))
                    //.addFormDataPart("token", object.getString("Token"))
                    .build();

            Request request = new Request.Builder()
                    .url("https://elkoffa.com/android_newtoken")
                    .post(requestBody)
                    .build();


            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    if (BuildConfig.DEBUG) {
                        Log.d("BELKACEM", "failed to succeed");
                    }
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            new AlertDialog.Builder(UserLoging.this)
                                    .setTitle("Login")
                                    .setMessage("Une erreure de connexion")
                                    .setPositiveButton("Ok", new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface dialog, int which) {
                                            Intent reloging = new Intent(getApplicationContext(), RelogingActivity.class);
                                            startActivity(reloging);
                                            finish();
                                        }
                                    }).create().show();
                        }
                    });
                }


                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    if (response.isSuccessful()) {
                        String resultPhone = response.body().string();
                        if(BuildConfig.DEBUG) {
                            Log.d("BELKACEM", "response from server : " + resultPhone);
                        }
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {


                                try {
                                    JSONObject jsonOb = new JSONObject(resultPhone);
                                    if (jsonOb.has("result")) {
                                        String resultat = jsonOb.getString("result");
                                        if (resultat.equals("newtoken")) {
                                            if(jsonOb.getBoolean("status")) {
                                                if(BuildConfig.DEBUG) {
                                                    Log.d("BELKACEM", "status valide");
                                                }
                                                    //Intent intent = new Intent(getApplicationContext(), MapsActivity.class);
                                                    //startActivity(intent);
                                                    //finish();
                                                    profileDataBase.updateToken(jsonOb.getString("newtoken"));
                                                    sendToServerFromProfile();

                                            }else{
                                                progressBar.setVisibility(View.GONE);
                                            }
                                        }else{

                                            //profileDataBase.updateToken(jsonOb.getString("Token"));
                                            progressBar.setVisibility(View.GONE);

                                        }
                                    } else {

                                    }
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }

                            }
                        });

                    }

                }
            });

        }catch (JSONException e){
            e.getMessage();
        }

    }







}