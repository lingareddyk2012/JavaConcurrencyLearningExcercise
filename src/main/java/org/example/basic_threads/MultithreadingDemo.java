package org.example.basic_threads;

public class MultithreadingDemo {
    
    // Record the start time of the program
    private static final long START_TIME = System.currentTimeMillis();
    
    // Coordinator to ensure tasks happen in order
    static final TaskCoordinator coordinator = new TaskCoordinator();
    
    public static void main(String[] args) throws InterruptedException {
        println("Main thread started: " + Thread.currentThread().getName());
        println("Starting synchronized worker threads...\n");
        
        // Create multiple threads to perform different tasks
        Thread cookThread = new Thread(new CookTask(), "Cook-Thread");
        Thread cleanerThread = new Thread(new CleanerTask(), "Cleaner-Thread");
        Thread deliveryThread = new Thread(new DeliveryTask(), "Delivery-Thread");
        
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

// Coordinator class to manage task ordering
class TaskCoordinator {
    private int currentIteration = 1;
    private String currentTask = "COOK"; // COOK -> CLEAN -> DELIVERY
    private final int TOTAL_ITERATIONS = 4;
    
    public synchronized void waitForCook(int iteration) {
        while (currentIteration != iteration || !currentTask.equals("COOK")) {
            try {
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
        while (currentIteration != iteration || !currentTask.equals("CLEAN")) {
            try {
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
        while (currentIteration != iteration || !currentTask.equals("DELIVERY")) {
            try {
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

// Task 1: Cook preparing food
class CookTask implements Runnable {
    @Override
    public void run() {
        for (int i = 1; i <= 4; i++) {
            MultithreadingDemo.coordinator.waitForCook(i);
            MultithreadingDemo.println("[" + Thread.currentThread().getName() + "] Cooking dish " + i);
            MultithreadingDemo.sleep(500);
            MultithreadingDemo.coordinator.cookDone();
        }
        MultithreadingDemo.println("[" + Thread.currentThread().getName() + "] All dishes prepared!");
    }
}

// Task 2: Cleaner cleaning tables
class CleanerTask implements Runnable {
    @Override
    public void run() {
        for (int i = 1; i <= 4; i++) {
            MultithreadingDemo.coordinator.waitForClean(i);
            MultithreadingDemo.println("[" + Thread.currentThread().getName() + "] Cleaning table " + i);
            MultithreadingDemo.sleep(500);
            MultithreadingDemo.coordinator.cleanDone();
        }
        MultithreadingDemo.println("[" + Thread.currentThread().getName() + "] All tables cleaned!");
    }
}

// Task 3: Delivery person making deliveries
class DeliveryTask implements Runnable {
    @Override
    public void run() {
        for (int i = 1; i <= 4; i++) {
            MultithreadingDemo.coordinator.waitForDelivery(i);
            MultithreadingDemo.println("[" + Thread.currentThread().getName() + "] Delivering order " + i);
            MultithreadingDemo.sleep(500);
            MultithreadingDemo.coordinator.deliveryDone();
        }
        MultithreadingDemo.println("[" + Thread.currentThread().getName() + "] All deliveries completed!");
    }
}
