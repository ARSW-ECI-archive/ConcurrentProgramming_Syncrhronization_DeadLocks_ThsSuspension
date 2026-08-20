package edu.eci.arsw.highlandersim;

import java.util.List;
import java.util.Random;

public class Immortal extends Thread {

    private ImmortalUpdateReportCallback updateCallback=null;
    
    private int health;
    
    private int defaultDamageValue;

    private final List<Immortal> immortalsPopulation;

    private final String name;

    private final Random r = new Random(System.currentTimeMillis());

    private final PauseControl pauseControl;


    public Immortal(String name, List<Immortal> immortalsPopulation, int health, int defaultDamageValue, ImmortalUpdateReportCallback ucb, PauseControl pauseControl) {
        super(name);
        this.updateCallback=ucb;
        this.name = name;
        this.immortalsPopulation = immortalsPopulation;
        this.health = health;
        this.defaultDamageValue=defaultDamageValue;
        this.pauseControl = pauseControl;
    }

    public void run() {

        while (true) {
            if (pauseControl.isStopped()) {
                pauseControl.threadExiting();
                break;
            }
            // Suspend itself whenever the main thread requests a pause.
            try {
                pauseControl.checkAndSuspend();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            int size = immortalsPopulation.size();
            if (size <= 0) {
                // No immortals left in the population — nothing to fight; stop.
                pauseControl.threadExiting();
                break;
            }

            int myIndex = immortalsPopulation.indexOf(this);
            if (myIndex < 0) {
                // This immortal was removed from the population (it died).
                // Stop fighting instead of becoming a "zombie" that keeps attacking.
                pauseControl.threadExiting();
                break;
            }

            Immortal im;
            try {
                int nextFighterIndex = r.nextInt(size);
                //avoid self-fight
                if (nextFighterIndex == myIndex) {
                    nextFighterIndex = ((nextFighterIndex + 1) % size);
                }
                im = immortalsPopulation.get(nextFighterIndex);
            } catch (IndexOutOfBoundsException e) {
                // The list shrank while we were picking a target; skip this round.
                try { Thread.sleep(1); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                continue;
            }

            try {
                this.fight(im);
            } catch (Exception e) {
                // Defensive: never let a UI/Swing exception kill the immortal
                // thread (that would deadlock the pause forever).
            }

            try {
                Thread.sleep(1);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

        }

    }

    public void fight(Immortal i2) {
        // Acquire locks on both immortals in a canonical order (by identityHashCode)
        // to prevent deadlock between concurrent fights that share a participant.
        Immortal first, second;
        if (System.identityHashCode(this) <= System.identityHashCode(i2)) {
            first = this; second = i2;
        } else {
            first = i2; second = this;
        }
        synchronized (first) {
            synchronized (second) {
                if (this.getHealth() <= 0) {
                    // This immortal is already dead (and removed from the population);
                    // don't fight as a "zombie".
                    return;
                }
                if (i2.getHealth() > 0) {
                    // Cap damage at the victim's current health so it never goes negative.
                    // This preserves the invariant (sum = N x 100) even after dead
                    // immortals are removed from the population.
                    int victimHealth = i2.getHealth();
                    int damage = Math.min(defaultDamageValue, victimHealth);
                    i2.changeHealth(victimHealth - damage);
                    this.health += damage;
                    updateCallback.processReport("Fight: " + this + " vs " + i2 + "\n");
                } else {
                    updateCallback.processReport(this + " says:" + i2 + " is already dead!\n");
                }
                // Remove dead immortals from the population so others stop targeting them.
                // CopyOnWriteArrayList is safe to mutate concurrently — no extra sync needed.
                if (i2.getHealth() <= 0) {
                    immortalsPopulation.remove(i2);
                }
            }
        }
    }

    public void changeHealth(int v) {
        health = v;
    }

    public int getHealth() {
        return health;
    }

    @Override
    public String toString() {

        return name + "[" + health + "]";
    }

}
