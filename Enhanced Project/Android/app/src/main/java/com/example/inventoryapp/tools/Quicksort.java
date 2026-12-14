package com.example.inventoryapp.tools;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class Quicksort {

    /**
     * Partitions a list of various data types into two groups around a pivot
     * @param <T> the data model of the elements
     * @param list a list of elements to be sorted
     * @param begin an index representing the beginning position of the partition
     * @param end an index representing the ending position of the partition
     * @param comparator the comparator method used for comparison between two elements
     */
    private static <T> int partition(List<T> list, int begin, int end, Comparator<T> comparator) {
        // Set low and high equal to begin and end
        int low = begin;
        int high = end;
        // Calculate the middle element as middlePoint (int)
        int middlePoint = begin + (end - begin) / 2;
        // Set pivot as middlePoint element to compare (list Item)
        T pivot = list.get(middlePoint);

        // Continue loop until low and high meet
        while (true) {
            // Keep incrementing low index while list[low] < Pivot
            while (comparator.compare(list.get(low), pivot) < 0) {
                low++;
            }
            // Keep decrementing high index while Pivot < list[high]
            while(comparator.compare(list.get(high), pivot) > 0) {
                high--;
            }
            // If there are zero or one elements remaining, all items are partitioned, return high
            if (low >= high) {
                return high;
            }
            // If not, swap the low and high items
            Collections.swap(list, low, high);
            low++;
            high--;
        }
    }

    /**
     * Performs a quicksort on lists of various data types using a specified comparator
     * Average performance: O(n log(n))
     * Worst Case performance: O(n^2)
     *
     * @param <T> the data model of elements to be sorted
     * @param list a list of elements to be sorted
     * @param begin an index representing the beginning position to sort through
     * @param end an index representing the ending position to sort through
     * @param comparator the comparator method used for comparison in sort
     */
    public static <T> void quicksort( List<T> list, int begin, int end, Comparator<T> comparator) {
        // Base case: If there are 1 or zero items to sort, partition is already sorted otherwise if begin is greater than or equal to end then return
        if (begin >= end) {
            return;
        }
        // Partition bids into low and high such that midpoint is location of last element in low
        int mid = partition(list, begin, end, comparator);
        // Recursively sort low partition (begin to mid)
        quicksort(list, begin, mid, comparator);
        // Recursively sort high partition (mid+1 to end)
        quicksort(list, mid + 1, end, comparator);
    }
}
