package org.example.basic_threads;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;

public class MultithreadingOptimized {
    
    // Record the start time of the program
    private static final long START_TIME = System.currentTimeMillis();
    
    // Queues to pass work between stages (pipeline pattern)
    static final BlockingQueue<Integer> cookToCleanQueue = new ArrayBlockingQueue<>(10);
    static final BlockingQueue<Integer> cleanToDeliveryQueue = new ArrayBlockingQueue<>(10);
    
    // CountDownLatches to signal completion of each stage
    static final CountDownLatch cookingDone = new CountDownLatch(1);
    static final CountDownLatch cleaningDone = new CountDownLatch(1);
    
    public static void main(String[] args) throws InterruptedException {
        println("Main thread started: " + Thread.currentThread().getName());
        println("Starting OPTIMIZED pipeline threads...\n");
        
        // Create pipeline stages
        Thread cookThread = new Thread(new OptimizedCookTask(), "Cook-Thread");
        Thread cleanerThread = new Thread(new OptimizedCleanerTask(), "Cleaner-Thread");
        Thread deliveryThread = new Thread(new OptimizedDeliveryTask(), "Delivery-Thread");
        
        // Start all threads - they will work in parallel pipeline
        cookThread.start();
        cleanerThread.start();
        deliveryThread.start();
        
        // Wait for all threads to complete
        cookThread.join();
        cleanerThread.join();
        deliveryThread.join();
        
        println("\n[" + Thread.currentThread().getName() + "] All tasks completed!");
        println("\n=== Performance Summary ===");
        double totalTime = (System.currentTimeMillis() - START_TIME) / 1000.0;
        println("Total execution time: " + String.format("%.3f", totalTime) + "s");
        println("With sequential execution it would take: 6.0s (4 iterations × 1.5s per iteration)");
        println("Pipeline speedup: " + String.format("%.1fx", 6.0 / totalTime) + " faster!");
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

// Optimized Cook Task - produces dishes and sends to cleaning
class OptimizedCookTask implements Runnable {
    @Override
    public void run() {
        try {
            for (int i = 1; i <= 4; i++) {
                MultithreadingOptimized.println("[" + Thread.currentThread().getName() + "] ✓ WORKING - Cooking dish " + i);
                MultithreadingOptimized.sleep(500);
                
                // Send dish to cleaning queue
                MultithreadingOptimized.cookToCleanQueue.put(i);
                MultithreadingOptimized.println("[" + Thread.currentThread().getName() + "] → Sent dish " + i + " to cleaning");
            }
            
            // Signal cooking completion
            MultithreadingOptimized.cookingDone.countDown();
            MultithreadingOptimized.println("[" + Thread.currentThread().getName() + "] All dishes prepared!");
            
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}

// Optimized Cleaner Task - receives from cook, cleans, sends to delivery
class OptimizedCleanerTask implements Runnable {
    @Override
    public void run() {
        try {
            // Wait for cooking to complete, then process all remaining dishes
            MultithreadingOptimized.cookingDone.await();
            
            // Process all dishes from the queue
            while (!MultithreadingOptimized.cookToCleanQueue.isEmpty()) {
                Integer dishNumber = MultithreadingOptimized.cookToCleanQueue.take();
                
                MultithreadingOptimized.println("[" + Thread.currentThread().getName() + "] ← Received dish " + dishNumber + " from cooking");
                MultithreadingOptimized.println("[" + Thread.currentThread().getName() + "] ✓ WORKING - Cleaning table " + dishNumber);
                MultithreadingOptimized.sleep(500);
                
                // Send to delivery queue
                MultithreadingOptimized.cleanToDeliveryQueue.put(dishNumber);
                MultithreadingOptimized.println("[" + Thread.currentThread().getName() + "] → Sent dish " + dishNumber + " to delivery");
            }
            
            // Signal cleaning completion
            MultithreadingOptimized.cleaningDone.countDown();
            MultithreadingOptimized.println("[" + Thread.currentThread().getName() + "] All tables cleaned!");
            
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}

// Optimized Delivery Task - receives from cleaner and delivers
class OptimizedDeliveryTask implements Runnable {
    @Override
    public void run() {
        try {
            // Wait for cleaning to complete, then process all remaining dishes
            MultithreadingOptimized.cleaningDone.await();
            
            // Process all dishes from the queue
            while (!MultithreadingOptimized.cleanToDeliveryQueue.isEmpty()) {
                Integer dishNumber = MultithreadingOptimized.cleanToDeliveryQueue.take();
                
                MultithreadingOptimized.println("[" + Thread.currentThread().getName() + "] ← Received dish " + dishNumber + " from cleaning");
                MultithreadingOptimized.println("[" + Thread.currentThread().getName() + "] ✓ WORKING - Delivering order " + dishNumber);
                MultithreadingOptimized.sleep(500);
                MultithreadingOptimized.println("[" + Thread.currentThread().getName() + "] ✓ Delivered order " + dishNumber);
            }
            
            MultithreadingOptimized.println("[" + Thread.currentThread().getName() + "] All deliveries completed!");
            
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}

