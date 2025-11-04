package com.example.barcodepicking.utils;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.SoundPool;

import com.example.barcodepicking.R;

public class SoundManager {

    private static SoundManager singleton;
    private SoundPool soundPool;
    private int soundRead, soundOk, soundWarning, soundComplete;

    public SoundManager(){
        AudioAttributes abs = null;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            abs = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build();
            soundPool = new SoundPool.Builder().setMaxStreams(3).setAudioAttributes(abs).build();
        }else {
            soundPool = new SoundPool(3, AudioManager.STREAM_MUSIC, 5);
        }

    }

    public void loadSound(Context context){
        soundRead = soundPool.load(context, R.raw.best_sound, 0);
        soundOk = soundPool.load(context, R.raw.ok, 0);
        soundWarning = soundPool.load(context, R.raw.silent, 0);
        soundComplete = soundPool.load(context, R.raw.complete, 0);
    }

    public void playReadSound(){
        soundPool.play(soundRead, 1.0F, 1.0F, 1, 1, 1.0F);
    }

    public void playOkSound(){
        soundPool.play(soundOk, 1.0F, 1.0F, 0, 0, 1.0F);
    }

    public void playWariningSound(){
        soundPool.play(soundWarning, 1.0F, 1.0F, 0, 0, 1.0F);
    }

    public void playCompleteSound(){
        soundPool.play(soundComplete, 1.0F, 1.0F, 0, 0, 1.0F);
    }

    public void release(){
        if (singleton != null){
            soundPool.release();
        }
    }


    public static void initialize(Context context){
        SoundManager soundManager = getInstance();
        soundManager.loadSound(context);
    }

    public static synchronized SoundManager getInstance(){
        if(singleton == null){
            singleton = new SoundManager();
        }
        return singleton;
    }

    public static void terminate(){
        SoundManager soundManager = getInstance();
        soundManager.release();
    }
}
