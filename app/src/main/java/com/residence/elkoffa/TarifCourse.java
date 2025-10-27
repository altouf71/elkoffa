package com.residence.elkoffa;

import android.util.Log;

import com.google.android.datatransport.runtime.BuildConfig;

public class TarifCourse {
    private double tarifAuKilometre;
    private int tarif;
    private long laDistance;
    private double premiereTranche;
    private double deusiemeTranche;
    private double troisiemeTranche;
    private double quatriemeTranche;

    public TarifCourse(long distance){

        if(distance < 2000){
            tarifAuKilometre = 0.10;
            tarif = 200;//(int)  tarife;
            if (BuildConfig.DEBUG) {
                Log.d("TARIF", "tarif : " + tarif);
            }

        }else if(distance > 2000 && distance < 5000){

            tarifAuKilometre = 0.05;
            premiereTranche = 200;
            laDistance = distance - 2000;
            deusiemeTranche = tarifAuKilometre*laDistance;
            tarif = (int)  (premiereTranche + deusiemeTranche);
            if (BuildConfig.DEBUG) {
                Log.d("TARIF", "tarif : " + tarif);
            }
            roundLastDigit(tarif);

        }else if(distance > 5000 && distance < 8000){

            tarifAuKilometre = 0.04;
            premiereTranche = 200;
            deusiemeTranche = 150;
            laDistance = distance - 5000;
            troisiemeTranche = laDistance * tarifAuKilometre;
            tarif = (int)  (premiereTranche + deusiemeTranche + troisiemeTranche);
            if (BuildConfig.DEBUG) {
                Log.d("TARIF", "tarif : " + tarif);
            }
            roundLastDigit(tarif);

        }else if(distance > 8000){

            tarifAuKilometre = 0.03;
            laDistance = distance - 8000;
            premiereTranche = 200;
            deusiemeTranche = 150;
            troisiemeTranche = 120;
            quatriemeTranche = laDistance*tarifAuKilometre;
            tarif = (int)  (premiereTranche + deusiemeTranche + troisiemeTranche + quatriemeTranche);
            if (BuildConfig.DEBUG) {
                Log.d("TARIF", "tarif : " + tarif);
            }
            roundLastDigit(tarif);
        }
    }



    public int getTarif() {
        if (BuildConfig.DEBUG) {
            Log.d("TarifDaLaCourse", "last digit : " + (tarif % 10));
        }
        return tarif;
    }




    private void roundLastDigit(int tarifActuel){

        int last = (tarifActuel % 10) ;

        if(last != 0){
            if(last < 5){
                tarif = tarifActuel - last;
            }else if(last > 5){
                tarif = tarifActuel + (10 - last);
            }else{
                tarif = tarifActuel + 5 ;
            }
            if (BuildConfig.DEBUG) {
                Log.d("TARIFDELACOURSE", "tarifActuel : " + tarifActuel);
            }
        }
        //tarif = tarifActuel;
    }

}
