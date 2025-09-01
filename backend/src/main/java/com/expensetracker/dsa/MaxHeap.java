package com.expensetracker.dsa;

import java.util.*;

/**
 * Max Heap implementation for quick top spending categories retrieval
 * Time Complexity: O(log n) for insertion, O(1) for max retrieval, O(log n) for deletion
 * Space Complexity: O(n) where n is the number of elements
 */
public class MaxHeap<T extends Comparable<T>> {
    
    private List<T> heap;
    private int size;
    
    public MaxHeap() {
        heap = new ArrayList<>();
        size = 0;
    }
    
    public MaxHeap(int initialCapacity) {
        heap = new ArrayList<>(initialCapacity);
        size = 0;
    }
    
    /**
     * Insert an element into the max heap
     * Time Complexity: O(log n)
     */
    public void insert(T element) {
        if (element == null) {
            throw new IllegalArgumentException("Cannot insert null element");
        }
        
        heap.add(element);
        size++;
        heapifyUp(size - 1);
    }
    
    /**
     * Get the maximum element (root) without removing it
     * Time Complexity: O(1)
     */
    public T peek() {
        if (isEmpty()) {
            throw new NoSuchElementException("Heap is empty");
        }
        return heap.get(0);
    }
    
    /**
     * Remove and return the maximum element
     * Time Complexity: O(log n)
     */
    public T extractMax() {
        if (isEmpty()) {
            throw new NoSuchElementException("Heap is empty");
        }
        
        T max = heap.get(0);
        heap.set(0, heap.get(size - 1));
        heap.remove(size - 1);
        size--;
        
        if (size > 0) {
            heapifyDown(0);
        }
        
        return max;
    }
    
    /**
     * Get the top k elements from the heap
     * Time Complexity: O(k log n)
     */
    public List<T> getTopK(int k) {
        if (k <= 0) {
            return new ArrayList<>();
        }
        
        if (k >= size) {
            return new ArrayList<>(heap);
        }
        
        List<T> result = new ArrayList<>();
        MaxHeap<T> tempHeap = new MaxHeap<>(heap);
        
        for (int i = 0; i < k && !tempHeap.isEmpty(); i++) {
            result.add(tempHeap.extractMax());
        }
        
        return result;
    }
    
    /**
     * Check if the heap is empty
     */
    public boolean isEmpty() {
        return size == 0;
    }
    
    /**
     * Get the size of the heap
     */
    public int size() {
        return size;
    }
    
    /**
     * Clear all elements from the heap
     */
    public void clear() {
        heap.clear();
        size = 0;
    }
    
    /**
     * Build a max heap from an array
     * Time Complexity: O(n)
     */
    public void buildHeap(List<T> elements) {
        heap = new ArrayList<>(elements);
        size = elements.size();
        
        // Start from the last non-leaf node and heapify down
        for (int i = size / 2 - 1; i >= 0; i--) {
            heapifyDown(i);
        }
    }
    
    /**
     * Sort the heap in descending order (max to min)
     * Time Complexity: O(n log n)
     */
    public List<T> heapSort() {
        List<T> sorted = new ArrayList<>();
        MaxHeap<T> tempHeap = new MaxHeap<>(heap);
        
        while (!tempHeap.isEmpty()) {
            sorted.add(tempHeap.extractMax());
        }
        
        return sorted;
    }
    
    /**
     * Update the value at a specific index
     * Time Complexity: O(log n)
     */
    public void update(int index, T newValue) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index out of bounds");
        }
        
        T oldValue = heap.get(index);
        heap.set(index, newValue);
        
        if (newValue.compareTo(oldValue) > 0) {
            heapifyUp(index);
        } else if (newValue.compareTo(oldValue) < 0) {
            heapifyDown(index);
        }
    }
    
    /**
     * Remove element at a specific index
     * Time Complexity: O(log n)
     */
    public T remove(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index out of bounds");
        }
        
        T removed = heap.get(index);
        
        if (index == size - 1) {
            heap.remove(size - 1);
            size--;
        } else {
            heap.set(index, heap.get(size - 1));
            heap.remove(size - 1);
            size--;
            heapifyDown(index);
        }
        
        return removed;
    }
    
    /**
     * Check if the heap property is maintained
     */
    public boolean isMaxHeap() {
        for (int i = 0; i < size / 2; i++) {
            int leftChild = 2 * i + 1;
            int rightChild = 2 * i + 2;
            
            if (leftChild < size && heap.get(i).compareTo(heap.get(leftChild)) < 0) {
                return false;
            }
            
            if (rightChild < size && heap.get(i).compareTo(heap.get(rightChild)) < 0) {
                return false;
            }
        }
        return true;
    }
    
    // Helper methods
    private void heapifyUp(int index) {
        int parent = (index - 1) / 2;
        
        while (index > 0 && heap.get(index).compareTo(heap.get(parent)) > 0) {
            swap(index, parent);
            index = parent;
            parent = (index - 1) / 2;
        }
    }
    
    private void heapifyDown(int index) {
        int largest = index;
        int leftChild = 2 * index + 1;
        int rightChild = 2 * index + 2;
        
        if (leftChild < size && heap.get(leftChild).compareTo(heap.get(largest)) > 0) {
            largest = leftChild;
        }
        
        if (rightChild < size && heap.get(rightChild).compareTo(heap.get(largest)) > 0) {
            largest = rightChild;
        }
        
        if (largest != index) {
            swap(index, largest);
            heapifyDown(largest);
        }
    }
    
    private void swap(int i, int j) {
        T temp = heap.get(i);
        heap.set(i, heap.get(j));
        heap.set(j, temp);
    }
    
    // Copy constructor
    public MaxHeap(MaxHeap<T> other) {
        this.heap = new ArrayList<>(other.heap);
        this.size = other.size;
    }
    
    // Constructor from list
    public MaxHeap(List<T> elements) {
        buildHeap(elements);
    }
}
