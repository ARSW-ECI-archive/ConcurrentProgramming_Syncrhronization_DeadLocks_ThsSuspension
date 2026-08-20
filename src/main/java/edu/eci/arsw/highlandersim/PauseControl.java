package edu.eci.arsw.highlandersim;

/**
 * Coordinates pausing and resuming all Immortal threads.
 *
 * Each Immortal calls {@link #checkAndSuspend()} on every loop iteration, so it
 * suspends itself when a pause is requested. The main thread uses
 * {@link #pauseAll()} to suspend every immortal before reading the results, and
 * {@link #resumeAll()} to let them continue fighting.
 *
 * Immortals that leave the simulation (because the population became empty)
 * must call {@link #threadExiting()} so that {@link #pauseAll()} does not block
 * forever waiting for threads that are no longer alive.
 */
public class PauseControl {

    private final Object lock = new Object();
    private final int totalThreads;
    private boolean paused = false;
    private int pausedCount = 0;
    private int exitedCount = 0;
    private volatile boolean stopped = false;

    public PauseControl(int totalThreads) {
        this.totalThreads = totalThreads;
    }

    /**
     * Called by each Immortal every iteration. If a pause is pending, this thread
     * registers itself as paused and suspends until {@link #resumeAll()} is called.
     */
    public void checkAndSuspend() throws InterruptedException {
        synchronized (lock) {
            if (paused) {
                pausedCount++;
                if (pausedCount + exitedCount == totalThreads) {
                    lock.notifyAll();
                }
                while (paused) {
                    lock.wait();
                }
            }
        }
    }

    /**
     * Called by an Immortal that is about to terminate (e.g. because the population
     * became empty). This prevents {@link #pauseAll()} from blocking forever on
     * a thread that will never call {@link #checkAndSuspend()} again.
     */
    public void threadExiting() {
        synchronized (lock) {
            exitedCount++;
            if (pausedCount + exitedCount == totalThreads) {
                lock.notifyAll();
            }
        }
    }

    /**
     * Called by the main thread: request a pause and block until every thread
     * has either suspended itself or exited.
     */
    public void pauseAll() throws InterruptedException {
        synchronized (lock) {
            paused = true;
            pausedCount = 0;
            if (pausedCount + exitedCount == totalThreads) {
                return;
            }
            while (pausedCount + exitedCount < totalThreads) {
                lock.wait();
            }
        }
    }

    /**
     * Called by the main thread: resume every suspended thread.
     */
    public void resumeAll() {
        synchronized (lock) {
            paused = false;
            lock.notifyAll();
        }
    }

    /**
     * Called by the main thread: request a permanent stop. Resumes any paused
     * threads so they can observe the flag and terminate.
     */
    public void stop() {
        synchronized (lock) {
            stopped = true;
            paused = false;
            lock.notifyAll();
        }
    }

    public boolean isStopped() {
        return stopped;
    }
}
