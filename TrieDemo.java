public class TrieDemo {
    public static void main(String[] args) {
        KeywordTrie trie = new KeywordTrie();
        trie.addKeyword("always", "Overgeneralization");
        trie.addKeyword("never", "Overgeneralization");
        trie.addKeyword("ruined", "Catastrophizing");
        trie.addKeyword("my life is ruined", "Catastrophizing");
        trie.addKeyword("they think", "Mind reading");
        trie.buildFailureLinks();

        String text = "I always fail, they think I am stupid and my life is ruined.";

        System.out.println("--- Aho-Corasick (one pass) ---");
        int fast = trie.findAll(text);
        System.out.println("Steps: " + fast);

        System.out.println();
        System.out.println("--- Old version (restart at every position) ---");
        int slow = trie.findAllNaive(text);
        System.out.println("Steps: " + slow);
    }
}