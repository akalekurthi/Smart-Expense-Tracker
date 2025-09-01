package com.expensetracker.dsa;

import java.util.*;

/**
 * Prefix Sum data structure for efficient cumulative expense calculations
 * Time Complexity: O(1) for range sum queries, O(n) for construction
 * Space Complexity: O(n) where n is the number of elements
 */
public class PrefixSum {
    
    private double[] prefixSum;
    private int size;
    
    /**
     * Constructor with initial values
     */
    public PrefixSum(double[] values) {
        if (values == null) {
            throw new IllegalArgumentException("Values array cannot be null");
        }
        
        this.size = values.length;
        this.prefixSum = new double[size + 1];
        
        // Build prefix sum array
        for (int i = 0; i < size; i++) {
            prefixSum[i + 1] = prefixSum[i] + values[i];
        }
    }
    
    /**
     * Constructor with initial capacity
     */
    public PrefixSum(int capacity) {
        if (capacity < 0) {
            throw new IllegalArgumentException("Capacity cannot be negative");
        }
        
        this.size = 0;
        this.prefixSum = new double[capacity + 1];
    }
    
    /**
     * Default constructor
     */
    public PrefixSum() {
        this(10); // Default capacity
    }
    
    /**
     * Add a value to the end of the array
     * Time Complexity: O(n) in worst case (when resizing is needed)
     */
    public void add(double value) {
        ensureCapacity(size + 1);
        prefixSum[size + 1] = prefixSum[size] + value;
        size++;
    }
    
    /**
     * Get the sum of elements from index start to end (inclusive)
     * Time Complexity: O(1)
     */
    public double getRangeSum(int start, int end) {
        if (start < 0 || end >= size || start > end) {
            throw new IndexOutOfBoundsException("Invalid range: " + start + " to " + end);
        }
        
        return prefixSum[end + 1] - prefixSum[start];
    }
    
    /**
     * Get the sum of elements from index 0 to end (inclusive)
     * Time Complexity: O(1)
     */
    public double getPrefixSum(int end) {
        if (end < 0 || end >= size) {
            throw new IndexOutOfBoundsException("Invalid index: " + end);
        }
        
        return prefixSum[end + 1];
    }
    
    /**
     * Get the sum of all elements
     * Time Complexity: O(1)
     */
    public double getTotalSum() {
        return prefixSum[size];
    }
    
    /**
     * Get the average of all elements
     * Time Complexity: O(1)
     */
    public double getAverage() {
        if (size == 0) {
            return 0.0;
        }
        return getTotalSum() / size;
    }
    
    /**
     * Get the maximum sum in any subarray
     * Time Complexity: O(n)
     */
    public double getMaxSubarraySum() {
        if (size == 0) {
            return 0.0;
        }
        
        double maxSum = Double.NEGATIVE_INFINITY;
        double minPrefixSum = 0.0;
        
        for (int i = 1; i <= size; i++) {
            maxSum = Math.max(maxSum, prefixSum[i] - minPrefixSum);
            minPrefixSum = Math.min(minPrefixSum, prefixSum[i]);
        }
        
        return maxSum;
    }
    
    /**
     * Get the minimum sum in any subarray
     * Time Complexity: O(n)
     */
    public double getMinSubarraySum() {
        if (size == 0) {
            return 0.0;
        }
        
        double minSum = Double.POSITIVE_INFINITY;
        double maxPrefixSum = 0.0;
        
        for (int i = 1; i <= size; i++) {
            minSum = Math.min(minSum, prefixSum[i] - maxPrefixSum);
            maxPrefixSum = Math.max(maxPrefixSum, prefixSum[i]);
        }
        
        return minSum;
    }
    
    /**
     * Check if there exists a subarray with given sum
     * Time Complexity: O(n)
     */
    public boolean hasSubarrayWithSum(double targetSum) {
        Set<Double> prefixSums = new HashSet<>();
        prefixSums.add(0.0);
        
        for (int i = 1; i <= size; i++) {
            if (prefixSums.contains(prefixSum[i] - targetSum)) {
                return true;
            }
            prefixSums.add(prefixSum[i]);
        }
        
        return false;
    }
    
    /**
     * Get the number of subarrays with given sum
     * Time Complexity: O(n)
     */
    public int countSubarraysWithSum(double targetSum) {
        Map<Double, Integer> prefixSumCount = new HashMap<>();
        prefixSumCount.put(0.0, 1);
        
        int count = 0;
        for (int i = 1; i <= size; i++) {
            double diff = prefixSum[i] - targetSum;
            count += prefixSumCount.getOrDefault(diff, 0);
            prefixSumCount.put(prefixSum[i], prefixSumCount.getOrDefault(prefixSum[i], 0) + 1);
        }
        
        return count;
    }
    
    /**
     * Get the size of the array
     */
    public int size() {
        return size;
    }
    
    /**
     * Check if the array is empty
     */
    public boolean isEmpty() {
        return size == 0;
    }
    
    /**
     * Clear all elements
     */
    public void clear() {
        size = 0;
        prefixSum = new double[10]; // Reset to default capacity
    }
    
    /**
     * Get a copy of the original values
     * Time Complexity: O(n)
     */
    public double[] getOriginalValues() {
        double[] values = new double[size];
        for (int i = 0; i < size; i++) {
            values[i] = prefixSum[i + 1] - prefixSum[i];
        }
        return values;
    }
    
    /**
     * Get statistics about the data
     */
    public Statistics getStatistics() {
        if (size == 0) {
            return new Statistics(0, 0, 0, 0, 0);
        }
        
        double total = getTotalSum();
        double average = getAverage();
        double max = Double.NEGATIVE_INFINITY;
        double min = Double.POSITIVE_INFINITY;
        
        for (int i = 0; i < size; i++) {
            double value = prefixSum[i + 1] - prefixSum[i];
            max = Math.max(max, value);
            min = Math.min(min, value);
        }
        
        return new Statistics(size, total, average, min, max);
    }
    
    /**
     * Ensure the array has enough capacity
     */
    private void ensureCapacity(int requiredCapacity) {
        if (requiredCapacity > prefixSum.length - 1) {
            int newCapacity = Math.max(prefixSum.length * 2, requiredCapacity + 1);
            double[] newPrefixSum = new double[newCapacity];
            System.arraycopy(prefixSum, 0, newPrefixSum, 0, prefixSum.length);
            prefixSum = newPrefixSum;
        }
    }
    
    /**
     * Statistics class for data analysis
     */
    public static class Statistics {
        public final int count;
        public final double total;
        public final double average;
        public final double min;
        public final double max;
        
        public Statistics(int count, double total, double average, double min, double max) {
            this.count = count;
            this.total = total;
            this.average = average;
            this.min = min;
            this.max = max;
        }
        
        @Override
        public String toString() {
            return String.format("Statistics{count=%d, total=%.2f, average=%.2f, min=%.2f, max=%.2f}",
                    count, total, average, min, max);
        }
    }
}
