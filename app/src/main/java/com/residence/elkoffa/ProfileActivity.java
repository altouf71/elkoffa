package com.residence.elkoffa;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.datatransport.runtime.BuildConfig;

import org.json.JSONException;

import java.io.IOException;
import java.net.URL;

public class ProfileActivity extends AppCompatActivity {

    private static final String TAG = ProfileActivity.class.getSimpleName();

    private ImageView imageViewProfile;
    private TextView profileRef;
    private TextView profileName;
    private TextView profilePhone;
    private Bitmap myBitmap = null;
    private String photo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.profile_activity);

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayShowHomeEnabled(false);
            actionBar.setDisplayShowTitleEnabled(false);
        }

        ProfileDataBase profileDataBase = new ProfileDataBase(this);

        imageViewProfile = (ImageView) findViewById(R.id.imageview_profile);
        profileRef = (TextView) findViewById(R.id.profileRef);
        profileName = (TextView) findViewById(R.id.profileName);
        profilePhone = (TextView) findViewById(R.id.profilePhone);

        try {
            profileRef.setText(profileDataBase.getProfileData().getString("Ident"));
            profileName.setText(profileDataBase.getProfileData().getString("Pseudo"));
            photo = profileDataBase.getProfileData().getString("Photo");
        }catch (JSONException e){
            e.printStackTrace();
        }

        new Thread(() -> {
            // do your stuff

            try {

                URL myurl = new URL(photo);
                myBitmap = BitmapFactory.decodeStream(myurl.openConnection().getInputStream());

            }catch (IOException e){
                e.getMessage();
            }
            runOnUiThread(() -> {
                // do onPostExecute stuff
                if (BuildConfig.DEBUG) {
                    Log.e("ClientHTTPrequest", "server response : ");
                }
                imageViewProfile.setImageBitmap(myBitmap);
            });
        }).start();

    }


}
