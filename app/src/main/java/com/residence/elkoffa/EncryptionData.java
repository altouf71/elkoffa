package com.residence.elkoffa;

import android.util.Base64;
import android.util.Log;

import com.google.android.datatransport.runtime.BuildConfig;

import java.io.UnsupportedEncodingException;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class EncryptionData {

    private String targetString = "cest pour authentification des client sur le serveur avec mon application qui porte le nom com.winrayah.socketclient";




    private byte[] keytomd5(){
        byte[] sha1hash = null;
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] textBytes = targetString.getBytes("UTF-8");
            md.update(textBytes, 0, textBytes.length);
            sha1hash = md.digest();
            if (BuildConfig.DEBUG) {
                Log.d("MyEncryptionData", "keyconverte digest to hex : " + mySecreteKeyToHex());
            }
        }catch (NoSuchAlgorithmException e){
            e.printStackTrace();
        }catch (UnsupportedEncodingException e){
            e.printStackTrace();
        }
        return sha1hash;
    }




    public byte[] myIvkey(){

        ByteBuffer buff = ByteBuffer.allocate(16);
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] textBytes = "myHashedIV".getBytes("utf-8");
            md.update(textBytes, 0, textBytes.length);
            byte[] sha1hash = md.digest();

            buff.put(sha1hash, 0, 16);
            if (BuildConfig.DEBUG) {
                Log.d("MyEncryption", "my iv key : " + sha1hash.toString());
                Log.d("MyEncryptionData", "another iv md : " + md);
                Log.d("MyEncryption", "copy alloc : " + buff.array().toString());
            }

            /*
            for (byte b : buff.array()) {
                int halfbyte = (b >>> 4) & 0x0F;
                int two_halfs = 0;
                do {
                    buf.append((0 <= halfbyte) && (halfbyte <= 9) ? (char) ('0' + halfbyte) : (char) ('a' + (halfbyte - 10)));
                    halfbyte = b & 0x0F;
                } while (two_halfs++ < 1);
            }
             */

        }catch (NoSuchAlgorithmException e){
            e.printStackTrace();
        }catch (NullPointerException e){
            e.printStackTrace();
        }catch (UnsupportedEncodingException e){
            e.printStackTrace();
        }

        return buff.array();
    }





    private byte[] mySecreteKeyToHex() {

        //StringBuilder buf = new StringBuilder();
        byte[] sha1hash = null;
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] textBytes = targetString.getBytes("utf-8");
            md.reset();
            sha1hash = md.digest(textBytes);

        }catch (NoSuchAlgorithmException e){
            e.printStackTrace();
        }catch (NullPointerException e){
            e.printStackTrace();
        }catch (UnsupportedEncodingException e){
            e.printStackTrace();
        }

        return sha1hash;
    }



    public String encrypt128(String content) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(mySecreteKeyToHex(), "AES"), new IvParameterSpec(myIvkey()));//new IvParameterSpec(myIvkey()));
        byte[] result = cipher.doFinal(content.getBytes("utf-8"));
        byte[] en = Base64.encode(result, Base64.DEFAULT);
        return new String(en, Charset.forName("utf-8"));
    }




    public String decrypt(String encrypted) throws Exception {
        byte[] dc = Base64.decode(encrypted, Base64.DEFAULT);
        Cipher dcipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        dcipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(mySecreteKeyToHex(),"AES" ),new IvParameterSpec(myIvkey()));
        byte[] clearbyte = dcipher.doFinal(dc);
        return new String(clearbyte,Charset.forName("utf-8"));
    }



    public String decrypt128(String encrypted) throws Exception {
        byte[] dc = Base64.decode(encrypted, Base64.DEFAULT);
        Cipher dcipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        dcipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(mySecreteKeyToHex(),"AES"),new IvParameterSpec(myIvkey()));
        byte[] clearbyte = dcipher.doFinal(dc);
        return new String(clearbyte, Charset.forName("utf-8"));
    }



    public String clientAuthKey(){

        String targetString = "cest pour authentification des client sur le serveur avec mon application qui porte le nom com.winrayah.socketclient";

        MessageDigest messageDigest = null;
        byte[] digest = new byte[0];

        try {
            messageDigest = MessageDigest.getInstance("MD5");
            messageDigest.reset();
            messageDigest.update(targetString.getBytes());
            digest = messageDigest.digest();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }

        BigInteger bigInt = new BigInteger(1, digest);
        String md5Hex = bigInt.toString(16);

        while( md5Hex.length() < 32 ){
            md5Hex = "0" + md5Hex;
        }
        if (BuildConfig.DEBUG) {
            Log.d("Encoded string : ", md5Hex);
        }
        return md5Hex;
    }

}
