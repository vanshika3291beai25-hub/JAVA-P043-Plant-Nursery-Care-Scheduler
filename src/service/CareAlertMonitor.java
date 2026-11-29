package service;

import java.util.LinkedList;
import java.util.Queue;

// Producer-Consumer monitor for background care task notifications
public class CareAlertMonitor {
    private final Queue<String> alertQueue = new LinkedList<>();
    private boolean active = true;

    // Producer method
    public synchronized void publishAlert(String alertMessage) {
        alertQueue.add(alertMessage);
        notifyAll(); // Wake up waiting consumer thread
    }

    // Consumer method with guarded block
    public synchronized String consumeAlert() throws InterruptedException {
        while (alertQueue.isEmpty() && active) {
            wait(); // Releases monitor lock until notified
        }
        return alertQueue.poll();
    }

    public synchronized void shutdown() {
        active = false;
        notifyAll();
    }
}
