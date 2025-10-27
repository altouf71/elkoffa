package com.residence.elkoffa;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.ImageView;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class RoundedImageView {
    private static final String TAG = RoundedImageView.class.getSimpleName();
    Bitmap circelBitmap;
    Context context;
    Bitmap bm;




    public RoundedImageView(Context ctx){
        context = ctx;
    }



    public RoundedImageView(Context ctx, int resource){

        context = ctx;
        // Cree la photo Bitmap.

        Bitmap btm = BitmapFactory.decodeResource(context.getResources(),resource);
        imageProfilInCercel(btm);
    }



    public RoundedImageView(Bitmap bitmap){

        // Cree la photo Bitmap.
        imageProfilInCercel(bitmap);
    }



    public RoundedImageView(Context ctx, Uri uri) {
        context = ctx;
        try {
            Bitmap bitmap = MediaStore.Images.Media.getBitmap(context.getContentResolver(), uri);
            imageProfilInCercel(bitmap);

        }catch (IOException e){
            Bitmap bitmap = BitmapFactory.decodeResource(context.getResources(),R.drawable.ic_user_profile);
            imageProfilInCercel(bitmap);
            e.printStackTrace();
        }
    }




    //@SuppressLint("StaticFieldLeak")
    public RoundedImageView(final Activity activity, Context ctx, final String url, final ImageView image){
        context = ctx;

        InputStream is = null;
        BufferedInputStream bis = null;

        OkHttpClient client = new OkHttpClient();

        Request request = new Request.Builder()
                .url(url).build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        bm = BitmapFactory.decodeResource(context.getResources(),R.drawable.ic_user_profile);
                        //image.setImageBitmap(getCercelBitmap());
                        //image.setImageBitmap(bm);
                        image.setImageBitmap(bm);
                    }
                });
                //bm = BitmapFactory.decodeResource(context.getResources(),R.drawable.ic_user_profile);
                //image.setImageBitmap(bm);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                Log.d("ClientImageEnCercle","okhttp response");
                InputStream is = null;
                BufferedInputStream bis = null;
                if (!response.isSuccessful()){
                    activity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            bm = BitmapFactory.decodeResource(context.getResources(),R.drawable.ic_user_profile);
                            //image.setImageBitmap(getCercelBitmap());
                            //image.setImageBitmap(bm);
                            image.setImageBitmap(bm);
                        }
                    });


                }else {

                    bis = new BufferedInputStream(response.body().byteStream(), 8192);

                    bm = BitmapFactory.decodeStream(bis);
/*
                    Bitmap emptyBitmap = Bitmap.createBitmap(bm.getWidth(), bm.getHeight(), bm.getConfig());
                    if (bm.sameAs(emptyBitmap)) {
                        // myBitmap is empty/blank
                        bm = BitmapFactory.decodeResource(context.getResources(),R.drawable.ic_user_profile);
                    }
*/
                    activity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {

                            imageProfilInCercel(bm);
                            //image.setImageBitmap(getCercelBitmap());
                            //image.setImageBitmap(bm);
                            image.setImageBitmap(getCercelBitmap());
                        }
                    });

                }
            }
        });

    }







    //@SuppressLint("StaticFieldLeak")
    public RoundedImageView(Context ctx, final String url){
        context = ctx;

        Handler mainHandler = new Handler(Looper.getMainLooper());

        InputStream is = null;
        BufferedInputStream bis = null;

        OkHttpClient client = new OkHttpClient();

        Request request = new Request.Builder()
                .url(url).build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                bm = BitmapFactory.decodeResource(context.getResources(),R.drawable.ic_user_profile);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {

                InputStream is = null;
                BufferedInputStream bis = null;
                if (!response.isSuccessful()){

                } //throw new IOException("Unexpected code : " + response);

                bis = new BufferedInputStream(response.body().byteStream(), 8192);

                bm = BitmapFactory.decodeStream(bis);

                mainHandler.post(() -> {
                    //Update UI
                    imageProfilInCercel(bm);
                    //image.setImageBitmap(getCercelBitmap());
                    //image.setImageBitmap(getCercelBitmap());
                });

            }
        });


    }










    public RoundedImageView(Context ctx, final String url, final ImageView image){
        context = ctx;

        Handler handler = new Handler(Looper.getMainLooper());
        new Thread(() -> {
            // do background stuff here

            //Background work here
            InputStream is = null;
            BufferedInputStream bis = null;

            OkHttpClient client = new OkHttpClient();

            Request request = new Request.Builder()
                    .url(url).build();

            try {
                Response response = client.newCall(request).execute();
                if(response.isSuccessful()){
                    bis = new BufferedInputStream(response.body().byteStream(), 8192);
                    bm = BitmapFactory.decodeStream(bis);
                }else{
                    bm = BitmapFactory.decodeResource(context.getResources(),R.drawable.ic_user_profile);
                }

            }catch (IOException e){
                e.getMessage();
                bm = BitmapFactory.decodeResource(context.getResources(),R.drawable.ic_user_profile);
            }

            handler.post(()->{
                // OnPostExecute stuff here
                imageProfilInCercel(bm);
                image.setImageBitmap(getCercelBitmap());
                //image.setImageBitmap(bm);
            });
        }).start();


    }





    public Bitmap resizeImage(Bitmap mp) {

        int width = 100;
        int height = 100;
        float scale;
        Bitmap bitmap = null;

        if (mp.getWidth() < mp.getHeight()) {
            scale = (float) width / (float) mp.getWidth();
            height = Math.round(mp.getHeight() * scale);

            bitmap = Bitmap.createScaledBitmap(mp, width, height, false);
        }else if(mp.getWidth() > mp.getHeight()) {
            scale = (float) 300 / (float) mp.getHeight();
            width = Math.round(mp.getWidth() * scale);
            bitmap = Bitmap.createScaledBitmap(mp, width, 300, false);
        }else {
            bitmap = Bitmap.createScaledBitmap(mp, width, height, false);
        }
        return bitmap;
    }







    public void imageProfilInCercel(Bitmap mp){

        int width=125;
        int height=125;

        float scale;

        if(mp.getWidth() < mp.getHeight()){

            scale = (float) width/(float) mp.getWidth();

            height = Math.round(mp.getHeight()*scale);

            Bitmap bitmap1 = Bitmap.createScaledBitmap(mp,width,height,false);

            Bitmap bitmap = Bitmap.createBitmap(bitmap1,0,0,125,125);

            circelBitmap =
                    Bitmap.createBitmap(bitmap.getWidth(), bitmap.getHeight(), Bitmap.Config.ARGB_8888);

            final Canvas canvas = new Canvas(circelBitmap);

            final int color = Color.RED;
            final Paint paint = new Paint();
            paint.setAntiAlias(true);
            paint.setColor(color);

            final Rect rect = new Rect(0,0,bitmap.getWidth(),bitmap.getHeight());

            canvas.drawCircle(bitmap.getWidth()/2, bitmap.getHeight()/2,bitmap.getWidth()/2, paint);

            paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
            canvas.drawBitmap(bitmap,rect,rect,paint);
            bitmap.recycle();




        }else if(mp.getWidth() > mp.getHeight()){

            scale = (float) 125/(float) mp.getHeight();
            width = Math.round(mp.getWidth()*scale);

            Bitmap bitmap1 = Bitmap.createScaledBitmap(mp,width,125,false);
            int xposition = Math.round((width-125)/2);

            Bitmap bitmap = Bitmap.createBitmap(bitmap1, xposition, 0, 125, 125);
            circelBitmap =
                    Bitmap.createBitmap(bitmap.getWidth(), bitmap.getHeight(), Bitmap.Config.ARGB_8888);

            final Canvas canvas = new Canvas(circelBitmap);

            final int color = Color.RED;
            final Paint paint = new Paint();
            final Rect rect = new Rect(0,0,bitmap.getWidth(),bitmap.getHeight());
            paint.setAntiAlias(true);
            paint.setColor(color);

            canvas.drawCircle(bitmap.getWidth()/2, bitmap.getHeight()/2,bitmap.getWidth()/2,paint);

            paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));

            canvas.drawBitmap(bitmap,rect,rect,paint);
            bitmap.recycle();


        }else{

            Bitmap bitmap1 = Bitmap.createScaledBitmap(mp,width,height,false);

            Bitmap bitmap = Bitmap.createBitmap(bitmap1,0,0,125,125);

            circelBitmap =
                    Bitmap.createBitmap(bitmap.getWidth(), bitmap.getHeight(), Bitmap.Config.ARGB_8888);

            final Canvas canvas = new Canvas(circelBitmap);

            final int color = Color.RED;
            final Paint paint = new Paint();
            final Rect rect = new Rect(0,0,bitmap.getWidth(),bitmap.getHeight());
            paint.setAntiAlias(true);
            paint.setColor(color);
            canvas.drawCircle(bitmap.getWidth()/2, bitmap.getHeight()/2,bitmap.getWidth()/2,paint);

            paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
            canvas.drawBitmap(bitmap,rect,rect,paint);
            bitmap.recycle();

        }
    }





    public Bitmap PictureInRoundCorners(Bitmap btmap){

        Bitmap bitmap = resizeImage(btmap);

        Bitmap bitmapCreate =
                Bitmap.createBitmap(bitmap.getWidth(), bitmap.getHeight(), Bitmap.Config.ARGB_8888);

        final Canvas canvas = new Canvas(bitmapCreate);

        final int color = Color.RED;
        final Paint paint = new Paint();
        paint.setAntiAlias(false);
        paint.setColor(color);

        final Rect rect = new Rect(0,0,bitmap.getWidth(),bitmap.getHeight());
        final RectF rectf = new RectF(0,0,bitmap.getWidth(),bitmap.getHeight());

        canvas.drawRect(rect,paint);
        canvas.drawRoundRect(rectf,50,50,paint);
        canvas.drawBitmap(bitmap,rect,rectf,paint);
        return bitmap;
    }



    public Bitmap getCercelBitmap() {
        return circelBitmap;
    }
}


