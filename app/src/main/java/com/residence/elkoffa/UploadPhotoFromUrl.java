package com.residence.elkoffa;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.os.Build;
import android.widget.ImageView;

import androidx.annotation.NonNull;

import java.io.IOException;
import java.net.URL;

public class UploadPhotoFromUrl {

    private OnUploadedPhotoFromUrlListener onUploadedPhotoFromUrlListener;
    private Context _context;
    private Bitmap myBitmap;


    public interface OnUploadedPhotoFromUrlListener{
        void onUploadedPhoto(Bitmap bitmap);
        //void uriUploadedPicture(String uri);
    }


    public UploadPhotoFromUrl(Context context){
        _context = context;
    }


    public void setOnUploadedPhotoFromUrl(OnUploadedPhotoFromUrlListener onUploadedPhotoFromUrl){
        onUploadedPhotoFromUrlListener = onUploadedPhotoFromUrl;
    }


    @SuppressLint("StaticFieldLeak")
    public void uploadPhoto(String url){

        if (Build.VERSION.SDK_INT < 30) {

            new AsyncTask<String, Void, Bitmap>() {
                Bitmap bitmap = null;

                @Override
                protected Bitmap doInBackground(String... params) {

                    try {
                        URL url = new URL(params[0]);
                        bitmap = BitmapFactory.decodeStream(url.openConnection().getInputStream());
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                    return bitmap;
                }

                @SuppressLint("WrongThread")
                @Override
                protected void onPostExecute(@NonNull Bitmap bm) {
                    //if (bm != null) {

                        onUploadedPhotoFromUrlListener.onUploadedPhoto(bm);

                    //}
                }
            }.execute(url);

        }else{

            myBitmap = null;

            new Thread(() -> {
                // do your stuff

                try {

                        URL myurl = new URL(url);
                        myBitmap = BitmapFactory.decodeStream(myurl.openConnection().getInputStream());

                }catch (IOException e){
                    e.getMessage();
                }
                EtablissementActivity.etablissementActivity.runOnUiThread(() -> {
                    // do onPostExecute stuff
                    onUploadedPhotoFromUrlListener.onUploadedPhoto(myBitmap);
                });
            }).start();

        }


    }






    public void uploadPhoto(Activity activity, String url, ImageView imageView){

        myBitmap = null;

        new Thread(() -> {
            // do your stuff

            try {

                URL myurl = new URL(url);
                myBitmap = BitmapFactory.decodeStream(myurl.openConnection().getInputStream());

            }catch (IOException e){
                e.getMessage();
            }
            /*
            //EtablissementActivity.etablissementActivity.runOnUiThread(() -> {
            new Handler(Looper.getMainLooper()).post(new Runnable() {
                @Override
                public void run() {
                    // do onPostExecute stuff
                    imageView.setImageBitmap(myBitmap);

                }
            });
            */
            activity.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    imageView.setImageBitmap(myBitmap);
                }
            });

        }).start();

    }





}

