package com.residence.elkoffa;

import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.datatransport.runtime.BuildConfig;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class NouvelleInscription extends AppCompatActivity {

    private final static String TAG = NouvelleInscription.class.getSimpleName();
    private Button inscriptionEnregistrer;
    private EditText inscriptionUserName;
    private EditText inscriptionEmail;
    private EditText inscriptionMotDePasse;
    private EditText inscriptionReMotDePasse;
    private EditText inscriptionPhone;
    private int sdk;
    private String userName;
    private String result;

    private TextView checkUserName;
    private TextView checkEmail;
    private TextView checkPhone;
    private TextView checkPasse;

    private boolean validityUserName;
    private boolean validityEmail;
    private boolean validityPhone;
    private boolean validityPasse;
    private JSONObject googleJson;
    private ProfileDataBase profileDataBase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.nouvelle_inscription);

        sdk = Build.VERSION.SDK_INT;

        profileDataBase = new ProfileDataBase(this);
        googleJson = new JSONObject();

        checkUserName = (TextView) findViewById(R.id.checkUserName);
        checkEmail = (TextView) findViewById(R.id.checkEmail);
        checkPasse = (TextView) findViewById(R.id.checkPasse);
        checkPhone = (TextView) findViewById(R.id.checkPhone);

        inscriptionUserName = (EditText) findViewById(R.id.inscriptionUserName);
        inscriptionUserName.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                pseudoCheck();
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
        inscriptionUserName.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean b) {
                if(!b)
                    checkUserName.setVisibility(View.GONE);
            }
        });

        inscriptionEmail = (EditText) findViewById(R.id.inscriptionEmail);
        inscriptionEmail.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                emailCheck();
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
        inscriptionEmail.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean b) {
                if(!b)
                    checkEmail.setVisibility(View.GONE);
            }
        });
        inscriptionPhone = (EditText) findViewById(R.id.inscriptionPhone);
        inscriptionPhone.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                telephoneCheck();
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
        inscriptionPhone.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean b) {
                if(!b)
                    checkPhone.setVisibility(View.GONE);
            }
        });
        inscriptionMotDePasse = (EditText) findViewById(R.id.inscriptionMotDePasse);
        inscriptionReMotDePasse = (EditText) findViewById(R.id.inscriptionReMotDePasse);
        inscriptionReMotDePasse.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                checkPasse();
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
        inscriptionReMotDePasse.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean b) {
                if(!b)
                    checkPasse.setVisibility(View.GONE);
            }
        });
        inscriptionEnregistrer = (Button) findViewById(R.id.inscriptionEnregistrer);

        inscriptionEnregistrer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                inputIncriptionCheck();
            }
        });

    }



    public void inputIncriptionCheck(){

        userName = inscriptionUserName.getText().toString();
        userName = userName.replaceAll(" +$", "");

        if(validityUserName) {
            if (BuildConfig.DEBUG) {
                Log.d(TAG, "validiter check username passed");
            }
            if (validityEmail) {
                if (BuildConfig.DEBUG) {
                    Log.d(TAG, "validiter check email passed");
                }
                /*
                if (validityPhone) {
                    if (BuildConfig.DEBUG) {
                        Log.d(TAG, "validiter check phone passed");
                    }
                    */
                    if (validityPasse){
                        if (BuildConfig.DEBUG) {
                            Log.d(TAG, "validiter check password passed");
                        }
                        registerUserToServerDataBase();
                    }else{
                        checkPasse.setText("Le mot de passe ne Corespond pas");
                        checkPasse.setTextColor(Color.RED);
                        checkPasse.setVisibility(View.VISIBLE);
                    }
                  /*
                }else{
                    checkPhone.setText("Le Numero exist deja");
                    checkPhone.setTextColor(Color.RED);
                    checkPhone.setVisibility(View.VISIBLE);
                }
            */
            }else{
                checkEmail.setText("Le Email exist deja");
                checkEmail.setTextColor(Color.RED);
                checkEmail.setVisibility(View.VISIBLE);
            }
        }else{
            checkUserName.setText("Le Pseudo exist deja");
            checkUserName.setTextColor(Color.RED);
            checkUserName.setVisibility(View.VISIBLE);
        }

//        if(userName.length() == 0 || inscriptionEmail.getText().length() == 0
//                || inscriptionMotDePasse.getText().length() == 0 || inscriptionReMotDePasse.getText().length() == 0){
/*
            information_insciption.setText("");
            information_insciption.setText(getString(R.string.inscriptionUser1));
            information_insciption.setVisibility(View.VISIBLE);
*/
//        }else if (!inscriptionMotDePasse.getText().toString().equals(inscriptionReMotDePasse.getText().toString()) ){
  /*          information_insciption.setText("");
            information_insciption.setText(getString(R.string.inscriptionUser2));
            information_insciption.setVisibility(View.VISIBLE);
*/
 //       }else if(!isValidEmail(inscriptionEmail.getText().toString())){
/*
            information_insciption.setText("");
            information_insciption.setText(getString(R.string.inscriptionUser3));
            information_insciption.setVisibility(View.VISIBLE);
       */
 //       }else{
 //           registerUserToServerDataBase();
 //       }

    }







    public void registerUserToServerDataBase(){

        OkHttpClient client = new OkHttpClient();

        try{
            googleJson.put("Pseudo", userName);
            googleJson.put("Password", inscriptionMotDePasse);
            googleJson.put("Photo", "");

        }catch (JSONException e){
            e.getMessage();
        }
        RequestBody requestBody = new MultipartBody.Builder().setType(MultipartBody.FORM)
                .addFormDataPart("pseudo", userName)
                .addFormDataPart("email", inscriptionEmail.getText().toString())
                .addFormDataPart("password", inscriptionMotDePasse.getText().toString())
                .addFormDataPart("tel", "")//inscriptionPhone.getText().toString())
                .addFormDataPart("sdk", ""+sdk)
                .build();

        Request request = new Request.Builder()
                .url("https://elkoffa.com/android_inscription")
                .post(requestBody)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                if(BuildConfig.DEBUG) {
                    Log.d("BELKACEM", "failed to succeed");
                }
            }


            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if(response.isSuccessful()) {
                    result = response.body().string();
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {

                            if(BuildConfig.DEBUG) {
                                Log.d("BELKACEM", "succeed");
                            }

                            try {
                                JSONObject jsonOb = new JSONObject(result);
                                if (jsonOb.has("result")) {
                                    String resultat = jsonOb.getString("result");
                                    if (resultat.equals("inscription")) {

                                        googleJson.put("Ident", jsonOb.getString("ident"));
                                        googleJson.put("Token", jsonOb.getString("token"));
                                        profileDataBase.insertProfileData(googleJson);
                                        //sendToServerFromProfile();
                                        Intent login = new Intent(getApplicationContext(), UserLoging.class);
                                        startActivity(login);
                                        finish();
                                    }else{

                                        //profileDataBase.updateToken(jsonOb.getString("token"));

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






    public final static boolean isValidEmail(CharSequence Couriel){
        return !TextUtils.isEmpty(Couriel) && Patterns.EMAIL_ADDRESS.matcher(Couriel).matches();
    }




    public final static boolean isValidPhone(CharSequence phone){

        return false;
    }






    @Override
    public void onBackPressed() {
        finish();
        super.onBackPressed();  // optional depending on your needs
    }





    public  void emailCheck(){

        if(!isValidEmail(inscriptionEmail.getText().toString())) {

            OkHttpClient client = new OkHttpClient();
            RequestBody requestBody = new MultipartBody.Builder().setType(MultipartBody.FORM)
                    .addFormDataPart("email", inscriptionEmail.getText().toString())
                    .build();

            Request request = new Request.Builder()
                    .url("https://elkoffa.com/verifier_email")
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
                        String my_result = response.body().string();
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {


                        try {
                            JSONObject jsonOb = new JSONObject(my_result);
                            if (jsonOb.has("resultat")) {
                                String resultat = jsonOb.getString("resultat");
                                if (resultat.equals("oui")) {
                                    checkEmail.setText("valide");
                                    checkEmail.setTextColor(Color.GREEN);
                                    checkEmail.setVisibility(View.VISIBLE);
                                    validityEmail = true;
                                } else {
                                    checkEmail.setText("Non Disponible");
                                    checkEmail.setTextColor(Color.RED);
                                    checkEmail.setVisibility(View.VISIBLE);
                                    validityEmail = false;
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

        }else{
            checkEmail.setText("Non valide");
            checkEmail.setTextColor(Color.RED);
        }

    }








    public void pseudoCheck(){

        if (BuildConfig.DEBUG) {
            Log.d("BELKACEM", "failed to succeed : " + inscriptionUserName.getText().toString());
        }

        if(inscriptionUserName.getText().length() > 0) {

            OkHttpClient client = new OkHttpClient();
            RequestBody requestBody = new MultipartBody.Builder().setType(MultipartBody.FORM)
                    .addFormDataPart("pseudo", inscriptionUserName.getText().toString())
                    .build();

            Request request = new Request.Builder()
                    .url("https://elkoffa.com/verifier_pseudo")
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
                        String resultPseudo = response.body().string();


                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    JSONObject jsonOb = new JSONObject(resultPseudo);
                                    if (jsonOb.has("resultat")) {
                                        String resultat = jsonOb.getString("resultat");
                                        if (resultat.equals("oui")) {
                                            checkUserName.setText("valide");
                                            checkUserName.setTextColor(Color.GREEN);
                                            checkUserName.setVisibility(View.VISIBLE);
                                            validityUserName = true;
                                        } else {
                                            checkUserName.setText("Pseudo Excist Deja");
                                            checkUserName.setTextColor(Color.RED);
                                            checkUserName.setVisibility(View.VISIBLE);
                                            validityUserName = false;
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
        }else{
            checkUserName.setText("un pseudo et obligatoire");
            checkUserName.setTextColor(Color.RED);
        }

    }







    public void telephoneCheck(){

        OkHttpClient client = new OkHttpClient();
        RequestBody requestBody = new MultipartBody.Builder().setType(MultipartBody.FORM)
                .addFormDataPart("tel", inscriptionPhone.getText().toString())
                .build();

        Request request = new Request.Builder()
                .url("https://elkoffa.com/verifier_tel")
                .post(requestBody)
                .build();


        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                if(BuildConfig.DEBUG) {
                    Log.d("BELKACEM", "failed to succeed");
                }
            }


            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if(response.isSuccessful()) {
                    String resultPhone = response.body().string();
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {


                    try {
                        JSONObject jsonOb = new JSONObject(resultPhone);
                        if (jsonOb.has("resultat")) {
                            String resultat = jsonOb.getString("resultat");
                            if (resultat.equals("oui")) {
                                checkPhone.setText("valide");
                                checkPhone.setTextColor(Color.GREEN);
                                checkPhone.setVisibility(View.VISIBLE);
                                validityPhone = true;
                            }else{
                                checkPhone.setText("Non Valide");
                                checkPhone.setTextColor(Color.RED);
                                checkPhone.setVisibility(View.VISIBLE);
                                validityPhone = false;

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









    public void checkPasse() {

        if (inscriptionMotDePasse.getText().length() > 0) {

            if (inscriptionReMotDePasse.getText().toString().equals(inscriptionMotDePasse.getText().toString())) {

                checkPasse.setText("Valide");
                checkPasse.setTextColor(Color.GREEN);
                checkPasse.setVisibility(View.VISIBLE);
                validityPasse = true;

            } else {

                checkPasse.setText("Mot de Passe ne correspond pas");
                checkPasse.setTextColor(Color.RED);
                checkPasse.setVisibility(View.VISIBLE);
                validityPasse = false;

            }

        }else {

            checkPasse.setText("mot de passe obligatoire");
            checkPasse.setTextColor(Color.RED);

        }

    }






}
