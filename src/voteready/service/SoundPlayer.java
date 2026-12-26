package voteready.service;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;

/** Makes the voting machine beep. The tone is calculated, so no sound file is needed. */
public class SoundPlayer {
    private static final int SAMPLE_RATE = 44100;
    private volatile boolean muted;

    public boolean isMuted() {
        return muted;
    }

    public void setMuted(boolean muted) {
        this.muted = muted;
    }

    /** Plays on its own thread, so the window does not freeze. */
    public void beep(int milliseconds) {
        if (muted) {
            return;
        }
        Thread thread = new Thread(() -> play(tone(1000, milliseconds)), "beep");
        thread.setDaemon(true);
        thread.start();
    }

    static byte[] tone(int frequency, int milliseconds) {
        byte[] samples = new byte[SAMPLE_RATE * milliseconds / 1000];
        for (int i = 0; i < samples.length; i++) {
            samples[i] = (byte) (60 * Math.sin(2 * Math.PI * frequency * i / SAMPLE_RATE));
        }
        return samples;
    }

    private void play(byte[] samples) {
        AudioFormat format = new AudioFormat(SAMPLE_RATE, 8, 1, true, false);
        try (SourceDataLine line = AudioSystem.getSourceDataLine(format)) {
            line.open(format);
            line.start();
            line.write(samples, 0, samples.length);
            line.drain();
        } catch (LineUnavailableException | IllegalArgumentException e) {
            System.err.println("No sound: " + e.getMessage());
        }
    }
}
