package com.residence.elkoffa;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.PowerManager;

public class ClientHandleSoundsEffect {
    private Context _context;
    private MediaPlayer _mediaPlayer;

    public ClientHandleSoundsEffect(Context context){
        _context = context;
    }

    public void pingForIncomingMessage(){

        int MAX_VOLUME = 100;
        int soundVolume = 80;
        final float volume = (float) (1 - (Math.log(MAX_VOLUME - soundVolume) / Math.log(MAX_VOLUME)));

        MediaPlayer mediaPlayer = MediaPlayer.create(_context,R.raw.beep_message_tone);

        //AudioManager audioManager = (AudioManager) _context.getSystemService(Context.AUDIO_SERVICE);
        //audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, 1, 0);

        AudioManager audioManager = (AudioManager) _context.getSystemService(Context.AUDIO_SERVICE);
        int idx = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, idx, AudioManager.FLAG_PLAY_SOUND + AudioManager.FLAG_VIBRATE);
        audioManager.adjustVolume(AudioManager.ADJUST_RAISE, AudioManager.FLAG_PLAY_SOUND | + AudioManager.FLAG_VIBRATE);

        if(Build.VERSION.SDK_INT >=23){
            mediaPlayer.setAudioAttributes(new AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .setLegacyStreamType(AudioManager.STREAM_MUSIC)
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .build());
        }else{
            mediaPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
            mediaPlayer.setVolume(volume,volume);
            mediaPlayer.setWakeMode(_context, PowerManager.FULL_WAKE_LOCK);

        }

        //    mediaPlayer.start();

        mediaPlayer.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
            @Override
            public void onPrepared(MediaPlayer mp) {
                mp.start();
            }
        });
        mediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            @Override
            public void onCompletion(MediaPlayer mp) {
                mp.release();
                mp = null;
            }
        });

    }


    public void ringgingPhone(){

        int MAX_VOLUME = 100;
        int soundVolume = 20;
        final float volume = (float) (1 - (Math.log(MAX_VOLUME - soundVolume) / Math.log(MAX_VOLUME)));

        _mediaPlayer = MediaPlayer.create(_context,R.raw.beep_message_tone);

        AudioManager audioManager = (AudioManager) _context.getSystemService(Context.AUDIO_SERVICE);
        int idx = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, idx, AudioManager.FLAG_PLAY_SOUND + AudioManager.FLAG_VIBRATE);
        audioManager.adjustVolume(AudioManager.ADJUST_RAISE, AudioManager.FLAG_PLAY_SOUND | + AudioManager.FLAG_VIBRATE);

        if(Build.VERSION.SDK_INT >=23){
            _mediaPlayer.setAudioAttributes(new AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .setLegacyStreamType(AudioManager.STREAM_MUSIC)
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE).build());
        }else{
            _mediaPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
            _mediaPlayer.setVolume(volume,volume);
        }
        _mediaPlayer.setLooping(false);
        _mediaPlayer.start();
    }

    public void stopRingging() {
        if(_mediaPlayer != null){
            try {
                _mediaPlayer.reset();
                _mediaPlayer.stop();
                _mediaPlayer.release();
                _mediaPlayer = null;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
