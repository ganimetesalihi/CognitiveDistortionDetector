package bench;

import java.util.List;

// Two simpler ways to find many phrases in a text, used only to compare with Aho-Corasick.
// Both search for every phrase separately, so their time grows with the number of phrases.
public class BaselineMatchers {

    // Naive: try every phrase at every position of the text. O(n * total phrase length)
    public static int naiveCount(String text, List<String> phrases) {
        int count = 0;
        for (String p : phrases) {
            for (int i = 0; i + p.length() <= text.length(); i++) {
                int j = 0;
                while (j < p.length() && text.charAt(i + j) == p.charAt(j)) {
                    j++;
                }
                if (j == p.length()) {
                    count++;
                }
            }
        }
        return count;
    }

    // Knuth-Morris-Pratt, run once per phrase. O(k * n + total phrase length) for k phrases
    public static int kmpCount(String text, List<String> phrases) {
        int count = 0;
        for (String p : phrases) {
            int[] fail = prefixFunction(p);
            int j = 0;
            for (int i = 0; i < text.length(); i++) {
                while (j > 0 && text.charAt(i) != p.charAt(j)) {
                    j = fail[j - 1];
                }
                if (text.charAt(i) == p.charAt(j)) {
                    j++;
                }
                if (j == p.length()) {
                    count++;
                    j = fail[j - 1];
                }
            }
        }
        return count;
    }

    // fail[i] = length of the longest proper prefix of p[0..i] that is also a suffix of it
    private static int[] prefixFunction(String p) {
        int[] fail = new int[p.length()];
        int k = 0;
        for (int i = 1; i < p.length(); i++) {
            while (k > 0 && p.charAt(i) != p.charAt(k)) {
                k = fail[k - 1];
            }
            if (p.charAt(i) == p.charAt(k)) {
                k++;
            }
            fail[i] = k;
        }
        return fail;
    }
}