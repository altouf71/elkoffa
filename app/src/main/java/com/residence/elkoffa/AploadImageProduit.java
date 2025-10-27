package com.residence.elkoffa;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Log;
import android.widget.ImageView;

import com.google.android.datatransport.runtime.BuildConfig;

import java.io.IOException;
import java.net.URL;

public class AploadImageProduit {

    private Bitmap bitmap;

    public AploadImageProduit(ImageView imageView, URL url, EtablissementActivity etablissementActivity){

        //if(splitPath.length == 1){

            //if (object.getString("Produit").equals("Detailed")) {

            new Thread(() -> {
                // do your stuff

                try {

                    //URL myurl = new URL(url);
                    bitmap = BitmapFactory.decodeStream(url.openConnection().getInputStream());

                    //Log.d(TAG, "path : " + myphoto);

                } catch (IOException e) {
                    e.getMessage();
                }
                etablissementActivity.runOnUiThread(() -> {
                    // do onPostExecute stuff
                    if (BuildConfig.DEBUG) {
                        Log.e("ClientHTTPrequest", "server response : ");
                    }
                    //imageProduit.setBackgroundResource(0);
                    imageView.setImageBitmap(bitmap);
                });
            }).start();

           /*
        } else {

            //lesPhoto(myphoto);


            new Thread(() -> {
                // do your stuff

                try {

                    URL myurl = new URL("https://elkoffa.com" + myphoto);
                    myBitmap = BitmapFactory.decodeStream(myurl.openConnection().getInputStream());

                    Log.d(TAG, "path : " + myphoto);

                } catch (IOException e) {
                    e.getMessage();
                }
                etablissementActivity.runOnUiThread(() -> {
                    // do onPostExecute stuff
                    if (BuildConfig.DEBUG) {
                        Log.e("ClientHTTPrequest", "server response : ");
                    }
                    //imageProduit.setBackgroundResource(0);
                    imageView.setImageBitmap(myBitmap);
                });
            }).start();


        }
*/

    }


}
