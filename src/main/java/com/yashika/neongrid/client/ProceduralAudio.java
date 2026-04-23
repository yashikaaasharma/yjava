package com.yashika.neongrid.client;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.AudioDevice;

/**
 * Generates purely mathematical SFX using LibGDX AudioDevice APIs.
 * Eliminates need to load external .wav files!
 * Author: Yashika Sharma
 */
public class ProceduralAudio {
    private static AudioDevice device;
    
    public static void init() {
        try {
            device = Gdx.audio.newAudioDevice(44100, true); // Mono stream
        } catch (Exception e) {
            System.out.println("No Audio Hardware detected. Playing silent.");
        }
    }
    
    public static void playBoost() {
        if (device == null) return;
        new Thread(() -> {
            float[] samples = new float[44100 / 4]; // 250ms
            for (int i = 0; i < samples.length; i++) {
                // Synthesizer: Ascending sine sweep
                float freq = 200 + (float) Math.pow(i / (float)samples.length, 2) * 1500;
                samples[i] = (float) Math.sin(2 * Math.PI * i * freq / 44100.0) * 0.15f; // low volume
            }
            // Add a tiny bit of reverb-like trailing
            device.writeSamples(samples, 0, samples.length);
        }).start();
    }
    
    public static void playCrash() {
        if (device == null) return;
        new Thread(() -> {
            float[] samples = new float[44100]; // 1 second
            for (int i = 0; i < samples.length; i++) {
                // Synthesizer: Decaying White Noise
                float env = 1.0f - (i / (float)samples.length);
                float noise = (float) (Math.random() * 2 - 1);
                // Add an oscillation to the noise to make it crunchier (like bitcrushing)
                if (i % 3 == 0) noise = 0; 
                samples[i] = noise * env * env * 0.3f; // Exponential decay curve
            }
            device.writeSamples(samples, 0, samples.length);
        }).start();
    }
    
    public static void dispose() {
        if (device != null) device.dispose();
    }
}
