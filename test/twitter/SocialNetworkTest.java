/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package twitter;

import static org.junit.Assert.*;

import java.time.Instant;
import java.util.*;

import org.junit.Test;

public class SocialNetworkTest {

    /*
     * Testing strategy for guessFollowsGraph():
     * 
     * Partition the inputs as follows:
     * - tweets.size(): 0, 1, >1
     * - mentions in tweets: 0, 1, >1
     * - mentions per tweet: 0, 1, >1
     * - self-mentions: present, absent
     * - case sensitivity: mixed case usernames
     * - duplicate mentions: same user mentioned multiple times by same author
     * 
     * Cover each part testing coverage.
     * 
     * Testing strategy for influencers():
     * 
     * Partition the inputs as follows:
     * - followsGraph.size(): 0, 1, >1
     * - follower counts: 0, 1, >1
     * - ties in follower count: present, absent
     * - users with no followers vs users with followers
     * 
     * Cover each part testing coverage.
     */
    
    private static final Instant d1 = Instant.parse("2016-02-17T10:00:00Z");
    private static final Instant d2 = Instant.parse("2016-02-17T11:00:00Z");
    private static final Instant d3 = Instant.parse("2016-02-17T12:00:00Z");
    
    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }
    
    // ============= Tests for guessFollowsGraph() =============
    
    /**
     * Test Case 1: Empty list of tweets
     * Covers: tweets.size() = 0
     */
    @Test
    public void testGuessFollowsGraphEmpty() {
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(new ArrayList<>());
        
        assertTrue("expected empty graph", followsGraph.isEmpty());
    }
    
    /**
     * Test Case 2: Tweets without mentions
     * Covers: tweets.size() > 0, mentions = 0
     */
    @Test
    public void testGuessFollowsGraphNoMentions() {
        Tweet tweet1 = new Tweet(1, "alice", "This is a tweet with no mentions", d1);
        Tweet tweet2 = new Tweet(2, "bob", "Another tweet without mentions", d2);
        List<Tweet> tweets = Arrays.asList(tweet1, tweet2);
        
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(tweets);
        
        assertTrue("expected empty graph when no mentions", followsGraph.isEmpty());
    }
    
    /**
     * Test Case 3: Single mention in one tweet
     * Covers: tweets.size() = 1, mentions = 1
     */
    @Test
    public void testGuessFollowsGraphSingleMention() {
        Tweet tweet = new Tweet(1, "alice", "Hey @bob how are you?", d1);
        List<Tweet> tweets = Arrays.asList(tweet);
        
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(tweets);
        
        assertEquals("expected one entry in graph", 1, followsGraph.size());
        assertTrue("alice should be in graph", followsGraph.containsKey("alice"));
        assertTrue("alice should follow bob", followsGraph.get("alice").contains("bob"));
        assertEquals("alice should follow exactly one person", 1, followsGraph.get("alice").size());
    }
    
    /**
     * Test Case 4: Multiple mentions in one tweet
     * Covers: mentions per tweet > 1
     */
    @Test
    public void testGuessFollowsGraphMultipleMentions() {
        Tweet tweet = new Tweet(1, "alice", "Hey @bob and @charlie, check this out @dave!", d1);
        List<Tweet> tweets = Arrays.asList(tweet);
        
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(tweets);
        
        assertEquals("expected one entry in graph", 1, followsGraph.size());
        assertTrue("alice should be in graph", followsGraph.containsKey("alice"));
        assertEquals("alice should follow three people", 3, followsGraph.get("alice").size());
        assertTrue("alice should follow bob", followsGraph.get("alice").contains("bob"));
        assertTrue("alice should follow charlie", followsGraph.get("alice").contains("charlie"));
        assertTrue("alice should follow dave", followsGraph.get("alice").contains("dave"));
    }
    
    /**
     * Test Case 5: Multiple tweets from one user
     * Covers: tweets.size() > 1, same author
     */
    @Test
    public void testGuessFollowsGraphMultipleTweetsOneUser() {
        Tweet tweet1 = new Tweet(1, "alice", "Hey @bob", d1);
        Tweet tweet2 = new Tweet(2, "alice", "Hi @charlie", d2);
        Tweet tweet3 = new Tweet(3, "alice", "Hello @bob and @dave", d3);
        List<Tweet> tweets = Arrays.asList(tweet1, tweet2, tweet3);
        
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(tweets);
        
        assertEquals("expected one entry in graph", 1, followsGraph.size());
        assertTrue("alice should be in graph", followsGraph.containsKey("alice"));
        assertEquals("alice should follow three unique people", 3, followsGraph.get("alice").size());
        assertTrue("alice should follow bob", followsGraph.get("alice").contains("bob"));
        assertTrue("alice should follow charlie", followsGraph.get("alice").contains("charlie"));
        assertTrue("alice should follow dave", followsGraph.get("alice").contains("dave"));
    }
    
    /**
     * Test Case 6: Multiple users tweeting
     * Covers: multiple authors
     */
    @Test
    public void testGuessFollowsGraphMultipleUsers() {
        Tweet tweet1 = new Tweet(1, "alice", "Hey @bob", d1);
        Tweet tweet2 = new Tweet(2, "charlie", "Hi @bob", d2);
        Tweet tweet3 = new Tweet(3, "dave", "Hello @alice", d3);
        List<Tweet> tweets = Arrays.asList(tweet1, tweet2, tweet3);
        
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(tweets);
        
        assertEquals("expected three entries in graph", 3, followsGraph.size());
        assertTrue("alice should follow bob", followsGraph.get("alice").contains("bob"));
        assertTrue("charlie should follow bob", followsGraph.get("charlie").contains("bob"));
        assertTrue("dave should follow alice", followsGraph.get("dave").contains("alice"));
    }
    
    /**
     * Test Case 7: Case insensitivity
     * Covers: mixed case usernames
     */
    @Test
    public void testGuessFollowsGraphCaseInsensitive() {
        Tweet tweet1 = new Tweet(1, "Alice", "Hey @BOB", d1);
        Tweet tweet2 = new Tweet(2, "CHARLIE", "Hi @bob", d2);
        List<Tweet> tweets = Arrays.asList(tweet1, tweet2);
        
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(tweets);
        
        // All usernames should be lowercase
        assertTrue("alice (lowercase) should be in graph", followsGraph.containsKey("alice"));
        assertTrue("charlie (lowercase) should be in graph", followsGraph.containsKey("charlie"));
        assertTrue("alice should follow bob (lowercase)", followsGraph.get("alice").contains("bob"));
        assertTrue("charlie should follow bob (lowercase)", followsGraph.get("charlie").contains("bob"));
    }
    
    /**
     * Test Case 8: Self-mentions should be ignored
     * Covers: self-mentions present
     */
    @Test
    public void testGuessFollowsGraphSelfMention() {
        Tweet tweet = new Tweet(1, "alice", "Check out my profile @alice and @bob", d1);
        List<Tweet> tweets = Arrays.asList(tweet);
        
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(tweets);
        
        assertEquals("expected one entry in graph", 1, followsGraph.size());
        assertTrue("alice should be in graph", followsGraph.containsKey("alice"));
        assertFalse("alice should not follow herself", followsGraph.get("alice").contains("alice"));
        assertTrue("alice should follow bob", followsGraph.get("alice").contains("bob"));
        assertEquals("alice should follow exactly one person", 1, followsGraph.get("alice").size());
    }
    
    /**
     * Test Case 9: Email addresses should not create mentions
     * Covers: @ in email addresses
     */
    @Test
    public void testGuessFollowsGraphEmailNotMention() {
        Tweet tweet = new Tweet(1, "alice", "Email me at alice@example.com or @bob", d1);
        List<Tweet> tweets = Arrays.asList(tweet);
        
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(tweets);
        
        assertEquals("expected one entry in graph", 1, followsGraph.size());
        assertTrue("alice should follow bob only", followsGraph.get("alice").contains("bob"));
        assertFalse("example.com should not be a mention", followsGraph.get("alice").contains("example.com"));
        assertEquals("alice should follow exactly one person", 1, followsGraph.get("alice").size());
    }
    
    // ============= Tests for influencers() =============
    
    /**
     * Test Case 10: Empty graph
     * Covers: followsGraph.size() = 0
     */
    @Test
    public void testInfluencersEmpty() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        List<String> influencers = SocialNetwork.influencers(followsGraph);
        
        assertTrue("expected empty list", influencers.isEmpty());
    }
    
    /**
     * Test Case 11: Single user with no followers
     * Covers: user with 0 followers
     */
    @Test
    public void testInfluencersSingleUserNoFollowers() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        followsGraph.put("alice", new HashSet<>(Arrays.asList("bob")));
        
        List<String> influencers = SocialNetwork.influencers(followsGraph);
        
        assertEquals("expected two users", 2, influencers.size());
        assertEquals("bob should be most influential", "bob", influencers.get(0));
        assertEquals("alice should be least influential", "alice", influencers.get(1));
    }
    
    /**
     * Test Case 12: Single clear influencer
     * Covers: one user with most followers
     */
    @Test
    public void testInfluencersSingleInfluencer() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        followsGraph.put("alice", new HashSet<>(Arrays.asList("bob")));
        followsGraph.put("charlie", new HashSet<>(Arrays.asList("bob")));
        followsGraph.put("dave", new HashSet<>(Arrays.asList("bob")));
        
        List<String> influencers = SocialNetwork.influencers(followsGraph);
        
        assertEquals("bob should be first", "bob", influencers.get(0));
    }
    
    /**
     * Test Case 13: Multiple influencers with different follower counts
     * Covers: multiple users, different follower counts
     */
    @Test
    public void testInfluencersMultipleDifferentCounts() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        followsGraph.put("alice", new HashSet<>(Arrays.asList("bob", "charlie")));
        followsGraph.put("dave", new HashSet<>(Arrays.asList("bob")));
        followsGraph.put("eve", new HashSet<>(Arrays.asList("charlie")));
        
        List<String> influencers = SocialNetwork.influencers(followsGraph);
        
        // bob has 2 followers, charlie has 2 followers, alice/dave/eve have 0
        assertTrue("list should contain all users", influencers.size() >= 3);
        // bob and charlie should be at top (both have 2 followers)
        assertTrue("bob or charlie should be first", 
                   influencers.get(0).equals("bob") || influencers.get(0).equals("charlie"));
        assertTrue("bob or charlie should be second", 
                   influencers.get(1).equals("bob") || influencers.get(1).equals("charlie"));
    }
    
    /**
     * Test Case 14: Tied influence
     * Covers: multiple users with same follower count
     */
    @Test
    public void testInfluencersTiedInfluence() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        followsGraph.put("alice", new HashSet<>(Arrays.asList("bob")));
        followsGraph.put("charlie", new HashSet<>(Arrays.asList("dave")));
        
        List<String> influencers = SocialNetwork.influencers(followsGraph);
        
        assertEquals("expected four users", 4, influencers.size());
        // bob and dave both have 1 follower, alice and charlie have 0
        // The exact order of tied users is implementation-dependent,
        // but higher follower counts should come first
        Set<String> topTwo = new HashSet<>(influencers.subList(0, 2));
        assertTrue("bob should be in top two", topTwo.contains("bob"));
        assertTrue("dave should be in top two", topTwo.contains("dave"));
    }
    
    
    
    /**
     * Test Case 15: Complex social network
     * Covers: realistic scenario with multiple relationships
     */
    @Test
    public void testInfluencersComplexNetwork() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        followsGraph.put("alice", new HashSet<>(Arrays.asList("celebrity")));
        followsGraph.put("bob", new HashSet<>(Arrays.asList("celebrity", "charlie")));
        followsGraph.put("charlie", new HashSet<>(Arrays.asList("celebrity")));
        followsGraph.put("dave", new HashSet<>(Arrays.asList("charlie")));
        
        List<String> influencers = SocialNetwork.influencers(followsGraph);
        
        // celebrity: 3 followers, charlie: 2 followers, others: 0
        assertEquals("celebrity should be first", "celebrity", influencers.get(0));
        assertEquals("charlie should be second", "charlie", influencers.get(1));
    }

 
}