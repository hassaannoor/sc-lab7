/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package twitter;

import java.util.*;

/**
 * SocialNetwork provides methods that operate on a social network.
 * 
 * A social network is represented by a Map<String, Set<String>> where map[A] is
 * the set of people that person A follows on Twitter, and all people are
 * represented by their Twitter usernames. Users can't follow themselves. If A
 * doesn't follow anybody, then map[A] may be the empty set, or A may not even exist
 * as a key in the map; this is true even if A is followed by other people in the network.
 * Twitter usernames are not case sensitive, so "ernie" is the same as "ERNie".
 * A username should appear at most once as a key in the map or in any given
 * map[A] set.
 * 
 * DO NOT change the method signatures and specifications of these methods, but
 * you should implement their method bodies, and you may add new public or
 * private methods or classes if you like.
 */
public class SocialNetwork {

    /**
     * Guess who might follow whom, from evidence found in tweets.
     * 
     * @param tweets
     *            a list of tweets providing the evidence, not modified by this
     *            method.
     * @return a social network (as defined above) in which Ernie follows Bert
     *         if and only if there is evidence for it in the given list of
     *         tweets.
     *         One kind of evidence that Ernie follows Bert is if Ernie
     *         @-mentions Bert in a tweet. This must be implemented. Other kinds
     *         of evidence may be used at the implementor's discretion.
     *         All the Twitter usernames in the returned social network must be
     *         either authors or @-mentions in the list of tweets.
     */
    public static Map<String, Set<String>> guessFollowsGraph(List<Tweet> tweets) {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        
        for (Tweet tweet : tweets) {
            String author = tweet.getAuthor().toLowerCase();
            Set<String> mentions = extractMentions(tweet.getText());
            
            // Only add to graph if there are mentions
            if (!mentions.isEmpty()) {
                // Remove self-mentions (users can't follow themselves)
                mentions.remove(author);
                
                if (!mentions.isEmpty()) {
                    // Get or create the set of people this author follows
                    followsGraph.putIfAbsent(author, new HashSet<>());
                    followsGraph.get(author).addAll(mentions);
                }
            }
        }
        
        return followsGraph;
    }

    /**
     * Extract mentions from tweet text.
     * 
     * @param text the tweet text
     * @return set of mentioned usernames (lowercase)
     */
    private static Set<String> extractMentions(String text) {
        Set<String> mentions = new HashSet<>();
        
        // Pattern: @ followed by valid username characters
        // Valid characters: A-Z, a-z, 0-9, _, -
        String[] words = text.split("\\s+");
        
        for (String word : words) {
            // Find @ symbol
            int atIndex = word.indexOf('@');
            
            while (atIndex != -1 && atIndex < word.length() - 1) {
                // Check that @ is not preceded by a valid username character
                if (atIndex > 0 && isValidUsernameChar(word.charAt(atIndex - 1))) {
                    atIndex = word.indexOf('@', atIndex + 1);
                    continue;
                }
                
                // Extract username after @
                StringBuilder username = new StringBuilder();
                int i = atIndex + 1;
                
                while (i < word.length() && isValidUsernameChar(word.charAt(i))) {
                    username.append(word.charAt(i));
                    i++;
                }
                
                // Add if username is non-empty
                if (username.length() > 0) {
                    mentions.add(username.toString().toLowerCase());
                }
                
                // Look for next @ in this word
                atIndex = word.indexOf('@', i);
            }
        }
        
        return mentions;
    }
    
    /**
     * Check if a character is valid in a Twitter username.
     * 
     * @param c the character to check
     * @return true if valid username character
     */
    private static boolean isValidUsernameChar(char c) {
        return Character.isLetterOrDigit(c) || c == '_' || c == '-';
    }

    /**
     * Find the people in a social network who have the greatest influence, in
     * the sense that they have the most followers.
     * 
     * @param followsGraph
     *            a social network (as defined above)
     * @return a list of all distinct Twitter usernames in followsGraph, in
     *         descending order of follower count.
     */
    public static List<String> influencers(Map<String, Set<String>> followsGraph) {
        // Count followers for each user
        Map<String, Integer> followerCount = new HashMap<>();
        
        // Initialize all users who follow someone with 0 followers
        for (String user : followsGraph.keySet()) {
            followerCount.putIfAbsent(user, 0);
        }
        
        // Count followers
        for (Set<String> following : followsGraph.values()) {
            for (String followedUser : following) {
                followerCount.put(followedUser, followerCount.getOrDefault(followedUser, 0) + 1);
            }
        }
        
        // Sort by follower count (descending)
        List<String> influencerList = new ArrayList<>(followerCount.keySet());
        influencerList.sort((a, b) -> {
            int countCompare = followerCount.get(b).compareTo(followerCount.get(a));
            if (countCompare != 0) {
                return countCompare;
            }
            // If tied, maintain consistent ordering by username
            return a.compareToIgnoreCase(b);
        });
        
        return influencerList;
    }
}