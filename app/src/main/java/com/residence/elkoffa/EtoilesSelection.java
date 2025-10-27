package com.residence.elkoffa;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.constraintlayout.widget.ConstraintLayout;

import com.google.android.datatransport.runtime.BuildConfig;

public class EtoilesSelection extends LinearLayout implements View.OnClickListener{

    private Context context;
    private ImageView imageView1;
    private ImageView imageView2;
    private ImageView imageView3;
    private ImageView imageView4;
    private ImageView imageView5;

    private LinearLayout.LayoutParams linearparams;
    private RelativeLayout.LayoutParams relativeparams;
    private Resources resources;
    private RelativeLayout relativeLayout;
    private LinearLayout linearLayout;
    private Bitmap etoilevide;
    private Bitmap etoiledemivide;
    private Bitmap etoilePlein;
    private LinearLayout constraintLayout;
    private ConstraintLayout.LayoutParams params;

    private int nombreEtoiles;



    public EtoilesSelection(Context cntx) {
        super(cntx);

        resources = getResources();
        context = cntx;

        etoilevide = BitmapFactory.decodeResource(resources,R.mipmap.etoile_vide );
        etoiledemivide = BitmapFactory.decodeResource(resources, R.mipmap.etoile_demi_vide);
        etoilePlein = BitmapFactory.decodeResource(resources,R.mipmap.etoile_plein );

        linearparams = new LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT,LayoutParams.WRAP_CONTENT);
        this.setOrientation(HORIZONTAL);
        this.setLayoutParams(linearparams);

        LinearLayout.LayoutParams imageParams  = new LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT,LayoutParams.WRAP_CONTENT);
        imageParams.height = (int) getResources().getDimension(R.dimen.height);//100;
        imageParams.width = (int) getResources().getDimension(R.dimen.width);//100;

        imageView1 = new ImageView(context);
        imageView2 = new ImageView(context);
        imageView3 = new ImageView(context);
        imageView4 = new ImageView(context);
        imageView5 = new ImageView(context);

        imageView1.setLayoutParams(imageParams);
        imageView2.setLayoutParams(imageParams);
        imageView3.setLayoutParams(imageParams);
        imageView4.setLayoutParams(imageParams);
        imageView5.setLayoutParams(imageParams);

        this.addView(imageView1);
        this.addView(imageView2);
        this.addView(imageView3);
        this.addView(imageView4);
        this.addView(imageView5);
    }




    public EtoilesSelection(Context cntx, RelativeLayout rLayout, TextView idnt){
        super(cntx);

        context = cntx;
        relativeLayout = rLayout;

        this.etoilevide = BitmapFactory.decodeResource(resources,R.mipmap.etoile_vide );
        this.etoiledemivide = BitmapFactory.decodeResource(resources,R.mipmap.etoile_demi_vide );
        this.etoilePlein = BitmapFactory.decodeResource(resources,R.mipmap.etoile_plein );

        linearparams = new LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT,LayoutParams.WRAP_CONTENT);

        relativeparams = new RelativeLayout.LayoutParams(LayoutParams.WRAP_CONTENT,LayoutParams.WRAP_CONTENT );
        //relativeparams.addRule(RelativeLayout.BELOW,R.id.commande_layout);
        relativeparams.addRule(RelativeLayout.CENTER_HORIZONTAL);
        relativeparams.bottomMargin = 30;
        this.setOrientation(HORIZONTAL);
        this.setLayoutParams(relativeparams);
        this.setId(R.id.thislayout);

        initiation();

        rLayout.addView(this);

        RelativeLayout.LayoutParams idt = new RelativeLayout.LayoutParams(idnt.getLayoutParams());
        idt.addRule(RelativeLayout.BELOW,R.id.thislayout);
        idt.leftMargin = (int) getResources().getDimension(R.dimen.leftMargin);
        idt.bottomMargin = (int) getResources().getDimension(R.dimen.bottomMargin);
        idnt.setLayoutParams(idt);

    }




    public EtoilesSelection(Context cntx, LinearLayout rLayout){
        super(cntx);

        context = cntx;
        linearLayout = rLayout;

        this.etoilevide = BitmapFactory.decodeResource(resources,R.mipmap.etoile_vide );
        this.etoiledemivide = BitmapFactory.decodeResource(resources,R.mipmap.etoile_demi_vide );
        this.etoilePlein = BitmapFactory.decodeResource(resources,R.mipmap.etoile_plein );

        linearparams = new LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT,LayoutParams.WRAP_CONTENT);
        this.setOrientation(HORIZONTAL);
        this.setLayoutParams(linearparams);

    }



    public EtoilesSelection(Context cntx, LinearLayout layout, String rien){
        super(cntx);

        resources = getResources();
        context = cntx;
        constraintLayout = layout;
        nombreEtoiles = 0;

        this.etoilevide = BitmapFactory.decodeResource(resources,R.mipmap.etoile_vide );
        this.etoiledemivide = BitmapFactory.decodeResource(resources,R.mipmap.etoile_demi_vide );
        this.etoilePlein = BitmapFactory.decodeResource(resources,R.mipmap.etoile_plein );

        /*
        linearparams = new LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT,LayoutParams.WRAP_CONTENT);

        params = new ConstraintLayout.LayoutParams(ConstraintLayout.LayoutParams.WRAP_CONTENT,ConstraintLayout.LayoutParams.WRAP_CONTENT );
        params.topToBottom = R.id.pseudo_client;
        params.leftToLeft = R.id.parent;
        params.rightToRight = R.id.parent;
        params.topMargin = (int) getResources().getDimension(R.dimen.topMargin);
        */

        this.setOrientation(HORIZONTAL);
        //this.setLayoutParams(params);
        this.setId(R.id.thislayout);

    }






    public void initiation(){

        imageView1 = new ImageView(context);
        imageView2 = new ImageView(context);
        imageView3 = new ImageView(context);
        imageView4 = new ImageView(context);
        imageView5 = new ImageView(context);

        imageView1.setId(R.id.imageView1);
        imageView2.setId(R.id.imageView2);
        imageView3.setId(R.id.imageView3);
        imageView4.setId(R.id.imageView4);
        imageView5.setId(R.id.imageView5);

        LinearLayout.LayoutParams imageParams  = new LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT,LayoutParams.WRAP_CONTENT);
        imageParams.height = (int) getResources().getDimension(R.dimen.rateHeight); //20;
        imageParams.width = (int) getResources().getDimension(R.dimen.rateWidth);//20;


        imageView1.setLayoutParams(imageParams);
        imageView2.setLayoutParams(imageParams);
        imageView3.setLayoutParams(imageParams);
        imageView4.setLayoutParams(imageParams);
        imageView5.setLayoutParams(imageParams);


        imageView1.setImageBitmap(etoilevide);
        imageView2.setImageBitmap(etoilevide);
        imageView3.setImageBitmap(etoilevide);
        imageView4.setImageBitmap(etoilevide);
        imageView5.setImageBitmap(etoilevide);

        this.addView(imageView1);
        this.addView(imageView2);
        this.addView(imageView3);
        this.addView(imageView4);
        this.addView(imageView5);

        constraintLayout.addView(this);

        imageView1.setOnClickListener(this);
        imageView2.setOnClickListener(this);
        imageView3.setOnClickListener(this);
        imageView4.setOnClickListener(this);
        imageView5.setOnClickListener(this);

    }






    @Override
    public void onClick(View v) {

        //switch(v.getId()){

            //case R.id.imageView1:
                if(v.getId() == R.id.imageView1) {
                    nombreEtoiles = 1;
                    imageView1.setImageBitmap(etoilePlein);
                    imageView2.setImageBitmap(etoilevide);
                    imageView3.setImageBitmap(etoilevide);
                    imageView4.setImageBitmap(etoilevide);
                    imageView5.setImageBitmap(etoilevide);
                    //break;
                }

            //case R.id.imageView2:
                else if(v.getId() == R.id.imageView2) {
                    nombreEtoiles = 2;

                    imageView1.setImageBitmap(etoilePlein);
                    imageView2.setImageBitmap(etoilePlein);
                    imageView3.setImageBitmap(etoilevide);
                    imageView4.setImageBitmap(etoilevide);
                    imageView3.setImageBitmap(etoilevide);
                    //break;
                }

            //case R.id.imageView3:
                else if(v.getId() == R.id.imageView3) {
                    nombreEtoiles = 3;

                    imageView1.setImageBitmap(etoilePlein);
                    imageView2.setImageBitmap(etoilePlein);
                    imageView3.setImageBitmap(etoilePlein);
                    imageView4.setImageBitmap(etoilevide);
                    imageView5.setImageBitmap(etoilevide);
                    //break;
                }

            //case R.id.imageView4:
                else if(v.getId() == R.id.imageView4) {
                    nombreEtoiles = 4;

                    imageView1.setImageBitmap(etoilePlein);
                    imageView2.setImageBitmap(etoilePlein);
                    imageView3.setImageBitmap(etoilePlein);
                    imageView4.setImageBitmap(etoilePlein);
                    imageView5.setImageBitmap(etoilevide);

                    //break;
                }

            //case R.id.imageView5:
                else if(v.getId() == R.id.imageView5) {
                    nombreEtoiles = 5;

                    imageView1.setImageBitmap(etoilePlein);
                    imageView2.setImageBitmap(etoilePlein);
                    imageView3.setImageBitmap(etoilePlein);
                    imageView4.setImageBitmap(etoilePlein);
                    imageView5.setImageBitmap(etoilePlein);
                    //break;
                }

            else{
                nombreEtoiles = 0;
                imageView1.setImageBitmap(etoilevide);
                imageView2.setImageBitmap(etoilevide);
                imageView3.setImageBitmap(etoilevide);
                imageView4.setImageBitmap(etoilevide);
                imageView5.setImageBitmap(etoilevide);
                //break;
            }
        //}
    }





    public void setEtoiles(LinearLayout layout, int etoiles, int votes) {

        layout.removeAllViews();
        int nombre = 0 ;
        double nombreDouble = 0.0;

        //double nombreDouble = (double)Double.valueOf(etoiles);
        if (votes > 0){
            nombreDouble = (double) etoiles / votes;
            nombre = (int) nombreDouble;
        }else{
            nombre = 5 ;
            nombreDouble = 0.0 ;
        }

        switch (nombre){

            case 1:
                imageView1.setImageBitmap(etoilePlein);
                if(nombreDouble > 1 && nombreDouble < 2){
                    imageView2.setImageBitmap(etoiledemivide);
                }else{
                    imageView2.setImageBitmap(etoilevide);
                }
                //imageView2.setImageBitmap(etoilevide);
                imageView3.setImageBitmap(etoilevide);
                imageView4.setImageBitmap(etoilevide);
                imageView5.setImageBitmap(etoilevide);
                layout.addView(this);
                break;

            case 2:
                imageView1.setImageBitmap(etoilePlein);
                imageView2.setImageBitmap(etoilePlein);
                if(nombreDouble > 2 && nombreDouble < 3){
                    imageView3.setImageBitmap(etoiledemivide);
                }else{
                    imageView3.setImageBitmap(etoilevide);
                }
                //imageView3.setImageBitmap(etoilevide);
                imageView4.setImageBitmap(etoilevide);
                imageView5.setImageBitmap(etoilevide);
                layout.addView(this);
                break;

            case 3:
                imageView1.setImageBitmap(etoilePlein);
                imageView2.setImageBitmap(etoilePlein);
                imageView3.setImageBitmap(etoilePlein);
                if(nombreDouble > 3 && nombreDouble < 4){
                    imageView4.setImageBitmap(etoiledemivide);
                }else{
                    imageView4.setImageBitmap(etoilevide);
                }
                //imageView4.setImageBitmap(etoilevide);
                imageView5.setImageBitmap(etoilevide);
                layout.addView(this);
                break;

            case 4:
                imageView1.setImageBitmap(etoilePlein);
                imageView2.setImageBitmap(etoilePlein);
                imageView3.setImageBitmap(etoilePlein);
                imageView4.setImageBitmap(etoilePlein);
                if(nombreDouble > 4 && nombreDouble < 5){
                    imageView5.setImageBitmap(etoiledemivide);
                }else{
                    imageView5.setImageBitmap(etoilevide);
                }
                //imageView5.setImageBitmap(etoilevide);
                layout.addView(this);
                break;

            case 5:
                imageView1.setImageBitmap(etoilePlein);
                imageView2.setImageBitmap(etoilePlein);
                imageView3.setImageBitmap(etoilePlein);
                imageView4.setImageBitmap(etoilePlein);
                imageView5.setImageBitmap(etoilePlein);
                layout.addView(this);
                break;
        }
        // layout.addView(this);

    }


    public int getNombreEtoiles(){
        return nombreEtoiles;
    }



}


