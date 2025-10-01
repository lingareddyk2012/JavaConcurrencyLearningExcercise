package org.example.basic_threads;

public class MultithreadingDemoWithIdle {
    
    // Record the start time of the program
    private static final long START_TIME = System.currentTimeMillis();
    
    // Coordinator to ensure tasks happen in order
    static final TaskCoordinatorWithLogging coordinator = new TaskCoordinatorWithLogging();
    
    public static void main(String[] args) throws InterruptedException {
        println("Main thread started: " + Thread.currentThread().getName());
        println("Starting synchronized worker threads...\n");
        
        // Create multiple threads to perform different tasks
        Thread cookThread = new Thread(new CookTaskWithLogging(), "Cook-Thread");
        Thread cleanerThread = new Thread(new CleanerTaskWithLogging(), "Cleaner-Thread");
        Thread deliveryThread = new Thread(new DeliveryTaskWithLogging(), "Delivery-Thread");
        
        // Start all threads - they will coordinate to run in order
        cookThread.start();
        cleanerThread.start();
        deliveryThread.start();
        
        // Wait for all threads to complete
        cookThread.join();
        cleanerThread.join();
        deliveryThread.join();
        
        println("\n[" + Thread.currentThread().getName() + "] All tasks completed!");
    }
    
    // Helper method to print with timestamp
    static void println(String message) {
        long elapsed = System.currentTimeMillis() - START_TIME;
        double seconds = elapsed / 1000.0;
        System.out.printf("[%6.3fs] %s%n", seconds, message);
    }
    
    static void sleep(int milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}

// Coordinator class to manage task ordering with logging
class TaskCoordinatorWithLogging {
    private int currentIteration = 1;
    private String currentTask = "COOK";
    
    public synchronized void waitForCook(int iteration) {
        boolean wasWaiting = false;
        while (currentIteration != iteration || !currentTask.equals("COOK")) {
            try {
                if (!wasWaiting) {
                    MultithreadingDemoWithIdle.println("[Cook-Thread] ⏸️  WAITING (idle)...");
                    wasWaiting = true;
                }
                wait();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
    
    public synchronized void cookDone() {
        currentTask = "CLEAN";
        notifyAll();
    }
    
    public synchronized void waitForClean(int iteration) {
        boolean wasWaiting = false;
        while (currentIteration != iteration || !currentTask.equals("CLEAN")) {
            try {
                if (!wasWaiting) {
                    MultithreadingDemoWithIdle.println("[Cleaner-Thread] ⏸️  WAITING (idle)...");
                    wasWaiting = true;
                }
                wait();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
    
    public synchronized void cleanDone() {
        currentTask = "DELIVERY";
        notifyAll();
    }
    
    public synchronized void waitForDelivery(int iteration) {
        boolean wasWaiting = false;
        while (currentIteration != iteration || !currentTask.equals("DELIVERY")) {
            try {
                if (!wasWaiting) {
                    MultithreadingDemoWithIdle.println("[Delivery-Thread] ⏸️  WAITING (idle)...");
                    wasWaiting = true;
                }
                wait();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
    
    public synchronized void deliveryDone() {
        currentIteration++;
        currentTask = "COOK";
        notifyAll();
    }
}

// Task 1: Cook preparing food with logging
class CookTaskWithLogging implements Runnable {
    @Override
    public void run() {
        for (int i = 1; i <= 4; i++) {
            MultithreadingDemoWithIdle.coordinator.waitForCook(i);
            MultithreadingDemoWithIdle.println("[" + Thread.currentThread().getName() + "] ✓ WORKING - Cooking dish " + i);
            MultithreadingDemoWithIdle.sleep(500);
            MultithreadingDemoWithIdle.coordinator.cookDone();
        }
        MultithreadingDemoWithIdle.println("[" + Thread.currentThread().getName() + "] All dishes prepared!");
    }
}

// Task 2: Cleaner cleaning tables with logging
class CleanerTaskWithLogging implements Runnable {
    @Override
    public void run() {
        for (int i = 1; i <= 4; i++) {
            MultithreadingDemoWithIdle.coordinator.waitForClean(i);
            MultithreadingDemoWithIdle.println("[" + Thread.currentThread().getName() + "] ✓ WORKING - Cleaning table " + i);
            MultithreadingDemoWithIdle.sleep(500);
            MultithreadingDemoWithIdle.coordinator.cleanDone();
        }
        MultithreadingDemoWithIdle.println("[" + Thread.currentThread().getName() + "] All tables cleaned!");
    }
}

// Task 3: Delivery person making deliveries with logging
class DeliveryTaskWithLogging implements Runnable {
    @Override
    public void run() {
        for (int i = 1; i <= 4; i++) {
            MultithreadingDemoWithIdle.coordinator.waitForDelivery(i);
            MultithreadingDemoWithIdle.println("[" + Thread.currentThread().getName() + "] ✓ WORKING - Delivering order " + i);
            MultithreadingDemoWithIdle.sleep(500);
            MultithreadingDemoWithIdle.coordinator.deliveryDone();
        }
        MultithreadingDemoWithIdle.println("[" + Thread.currentThread().getName() + "] All deliveries completed!");
    }
}

