package com.residence.elkoffa;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Point;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import com.google.android.datatransport.runtime.BuildConfig;

import org.json.JSONArray;

import java.io.IOException;
import java.net.URL;

public class AfficherFolderImages {

    private static final String TAG = AfficherFolderImages.class.getSimpleName();
    private RelativeLayout _layout;
    private Context _context;
    private JSONArray _produits;
    private int widthPixels;
    private int heightPixels;
    private int width;
    private int imageWidth;
    private int imageHeight;
    private Activity _activity;
    private Bitmap myBitmap;
    private LinearLayout mainContainer;

    public AfficherFolderImages(Activity activity, Context cntxt, LinearLayout linearLayout){//}, JSONArray array) {
       // _layout = layout;
        _context = cntxt;
        mainContainer = linearLayout;
        //_produits = array;
        _activity = activity;
        WindowManager w = (WindowManager) _context
                .getSystemService(Context.WINDOW_SERVICE);

        assert w != null;
        Display d = w.getDefaultDisplay();
        DisplayMetrics metrics = new DisplayMetrics();
        d.getMetrics(metrics);
        Point realSize = new Point();

        try {
            Display.class.getMethod("getRealSize", Point.class).invoke(d, realSize);
            widthPixels = realSize.x;
            heightPixels = realSize.y;
        }catch (Exception e){
            e.printStackTrace();
        }
        double wd = (double) widthPixels*33/100;
        width = (int) wd;
    }



    public void afficher(String folder, String image, int i) {


        LinearLayout mainContaine = (LinearLayout)_activity.findViewById(R.id.folder_images_layout);

        int[] image_ids = {R.id.image1, R.id.image2, R.id.image3, R.id.image4, R.id.image5};

                LinearLayout.LayoutParams imageParameter = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);

                ImageView imageProduit = new ImageView(_context);
                imageProduit.setId(View.generateViewId());
                imageProduit.setAdjustViewBounds(true);
                imageProduit.setLayoutParams(imageParameter);

                ImageView imageView = (ImageView) _activity.findViewById(image_ids[i]);


                new Thread(() -> {
                    // do your stuff

                    try {

                        URL myurl = new URL("https://elkoffa.com" + folder + "/" + image);
                        myBitmap = BitmapFactory.decodeStream(myurl.openConnection().getInputStream());

                    } catch (IOException e) {
                        e.getMessage();
                    }
                    _activity.runOnUiThread(() -> {
                        // do onPostExecute stuff
                        if (BuildConfig.DEBUG) {
                            Log.e(TAG, "server response : ");
                        }
                        imageProduit.setImageBitmap(myBitmap);
                        imageView.setImageBitmap(myBitmap);
                        imageView.setVisibility(View.VISIBLE);
                    });
                }).start();

        imageProduit.setPadding(0, 0, 0, 0);
        mainContainer.addView(imageProduit);

            /*
            }catch (JSONException e){
                e.printStackTrace();
            }
            */

        //}


    }



}
