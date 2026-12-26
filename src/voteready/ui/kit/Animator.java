package voteready.ui.kit;

import java.util.function.DoubleConsumer;

import javax.swing.Timer;

/** Runs one short animation at a time. The value goes from 0 to 1 and slows at the end. */
public class Animator {
    private final Timer timer = new Timer(15, e -> tick());
    private long start;
    private int length;
    private DoubleConsumer step;
    private Runnable end;

    public void play(int milliseconds, DoubleConsumer newStep, Runnable newEnd) {
        start = System.nanoTime();
        length = milliseconds;
        step = newStep;
        end = newEnd;
        timer.start();
    }

    public void stop() {
        timer.stop();
    }

    private void tick() {
        double t = Math.min(1, (System.nanoTime() - start) / 1e6 / length);
        step.accept(1 - Math.pow(1 - t, 3));
        if (t == 1) {
            timer.stop();
            if (end != null) {
                end.run();
            }
        }
    }
}
