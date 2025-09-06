package com.github.annarybina;

import java.util.*;

public class RobotRouteAnalyzer {
    public static final Map<Integer, Integer> sizeToFreq = new HashMap<>();

    public static void main(String[] args) throws InterruptedException {
        int threadsCount = 1000;
        Thread[] threads = new Thread[threadsCount];

        for (int i = 0; i < threadsCount; i++) {
            threads[i] = new Thread(new RouteAnalyzer());
            threads[i].start();
        }

        for (int i = 0; i < threadsCount; i++) {
            threads[i].join();
        }

        analyzeResults();
    }

    public static String generateRoute(String letters, int length) {
        Random random = new Random();
        StringBuilder route = new StringBuilder();
        for (int i = 0; i < length; i++) {
            route.append(letters.charAt(random.nextInt(letters.length())));
        }
        return route.toString();
    }

    private static void analyzeResults() {
        int maxFrequency = 0;
        int mostCommonCount = 0;

        for (Map.Entry<Integer, Integer> entry : sizeToFreq.entrySet()) {
            if (entry.getValue() > mostCommonCount) {
                mostCommonCount = entry.getValue();
                maxFrequency = entry.getKey();
            }
        }

        System.out.println("Самое частое количество повторений " + maxFrequency +
                " (встретилось " + mostCommonCount + " раз)");
        System.out.println("Другие размеры:");

        List<Integer> keys = new ArrayList<>(sizeToFreq.keySet());
        Collections.sort(keys);

        for (Integer key : keys) {
            if (!key.equals(maxFrequency)) {
                System.out.println("- " + key + " (" + sizeToFreq.get(key) + " раз)");
            }
        }
    }

    static class RouteAnalyzer implements Runnable {
        @Override
        public void run() {
            String route = generateRoute("RLRFR", 100);
            int rCount = countR(route);

            synchronized (sizeToFreq) {
                sizeToFreq.put(rCount, sizeToFreq.getOrDefault(rCount, 0) + 1);
            }

            System.out.println("Количество команд 'R': " + rCount);
        }

        private int countR(String route) {
            int count = 0;
            for (char c : route.toCharArray()) {
                if (c == 'R') {
                    count++;
                }
            }
            return count;
        }
    }
}