//Umesh Dhakal
//Lab1
//MSCS630
//Date:09/01/2025

//Imports
import java.io.*;
import java.util.*;

// Costume class to count the word in the text

class TextCounter extends Thread {
    String text;
    //Map to store word count
    
    Map<String, Integer> output = new HashMap<>();
    int threadid;

    TextCounter(int threadid, String text) {
        this.threadid = threadid;
        this.text = text;
    }
//Thread override methode
    public void run() { 
	    // If the word is not assign to thread skip
        if (text.isEmpty()) return; 

        String[] words = text.split("\\s+"); 
        for (String a : words) {
            if (a.isEmpty()) continue;
	    // converting all the word in upper case
            a = a.toUpperCase(); 
            if (output.containsKey(a)) {
                output.put(a, output.get(a) + 1);
            } else {
                output.put(a, 1);
            }
        }

        // Printing all the word that each thread find our
        System.out.println("\nWord frequency after running Thread"+threadid);
        for (String a : output.keySet()) {
            System.out.println(a + ": " + output.get(a));
        }
    }
}

public class Wordfrequencylab {
    public static void main(String[] inputs) throws Exception {
        if (inputs.length != 2) {
            System.out.println("Usage: java Wordfrequencylab <filename> <numThreads>");
            return;
        }

        String filename = inputs[0];
        int n = Integer.parseInt(inputs[1]);

        // Read the text file we created
        String text = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(filename)));


        String[] allWords = text.split("\\s+");
        int totalWords = allWords.length;

        TextCounter[] threads = new TextCounter[n];
        int start = 0;

        // Dynamically assignings words to threads so that each thread get equal word
        for (int a = 0; a < n; a++) {
            int remainingThreads = n - a;
            int remainingWords = totalWords - start;
            int wordsForThisThread = (int) Math.ceil((double) remainingWords / remainingThreads);

            StringBuilder partBuilder = new StringBuilder();
            for (int j = start; j < start + wordsForThisThread && j < totalWords; j++) {
                partBuilder.append(allWords[j]).append(" ");
            }

            threads[a] = new TextCounter(a, partBuilder.toString());
            threads[a].start();

            start += wordsForThisThread;
        }

        // Waiting for all threads to finish counting words
        for (int a = 0; a < n; a++) {
            threads[a].join();
        }

        // Combining the output from all threads to get total frequency of the word in the textfile
        Map<String, Integer> totals = new HashMap<>();
        for (int a = 0; a < n; a++) {
            for (String word : threads[a].output.keySet()) {
                int count = threads[a].output.get(word);
                if (totals.containsKey(word)) {
                    totals.put(word, totals.get(word) + count);
                } else {
                    totals.put(word, count);
                }
            }
        }

        // Combining all the threads to get signal output
        System.out.println("\nTotal number of words after running all the threads");
        for (String word : totals.keySet()) {
            System.out.println(word + ": " + totals.get(word));
        }
    }
}

