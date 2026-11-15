package bench;
import detection.KeywordTrie;

public class Benchmark {
    public static void main(String[] args) {
        // Long text: 2000 letters 'a', then one 'b'
        String text = "a".repeat(2000) + "b";

        int[] lengths = {5, 10, 20, 40};
        System.out.println("Phrase length | Aho-Corasick steps | Naive steps");
        for (int len : lengths) {
            KeywordTrie trie = new KeywordTrie();
            trie.addKeyword("a".repeat(len - 1) + "b", "Test");
            trie.buildFailureLinks();

            int fast = trie.findAll(text);
            int slow = trie.findAllNaive(text);
            System.out.println(len + " | " + fast + " | " + slow);
        }
    }
}
