package com.twitter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import com.twitter.model.Post;
import com.twitter.model.User;
import com.twitter.repository.PostRepository;
import com.twitter.repository.UserRepository;
import com.twitter.service.FollowService;
import com.twitter.service.JwtService;
import com.twitter.dto.timeline.TimelineCursor;
import com.twitter.service.TimelineService;

import jakarta.servlet.http.Cookie;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class FollowFlowIntegrationTest {

    private static final String COOKIE = "pulse_token";

    @Autowired
    MockMvc mvc;

    @Autowired
    UserRepository users;

    @Autowired
    PostRepository posts;

    @Autowired
    FollowService follows;

    @Autowired
    TimelineService timeline;

    @Autowired
    JwtService jwtService;

    private User anna;
    private User bob;
    private User carl;

    @BeforeEach
    void seed() {
        posts.deleteAll();
        users.deleteAll();
        anna = users.save(new User("anna", "anna@example.com", "HASH", "Anna"));
        bob = users.save(new User("bob", "bob@example.com", "HASH", "Bob"));
        carl = users.save(new User("carl", "carl@example.com", "HASH", "Carl"));
    }

    private Cookie loginAs(String username) {
        return new Cookie(COOKIE, jwtService.generateToken(username));
    }

    private Post postAs(User author, String text) {
        return posts.save(new Post(author, text));
    }


    @Test
    void followingReturnsTheBoxWithAnUnfollowButtonAndTheNewCount() throws Exception {
        mvc.perform(post("/users/bob/follow").with(csrf()).cookie(loginAs("anna")))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("hx-delete=\"/users/bob/follow\"")))
                .andExpect(content().string(Matchers.containsString("Unfollow")))
                .andExpect(content().string(Matchers.containsString("<strong>1</strong> followers")));

        assertTrue(follows.isFollowing("anna", "bob"));
    }

    @Test
    void followingWithoutTheCsrfTokenIsRejected() throws Exception {
        mvc.perform(post("/users/bob/follow").cookie(loginAs("anna")))
                .andExpect(status().isForbidden());

        assertFalse(follows.isFollowing("anna", "bob"));
    }

    @Test
    void anAnonymousVisitorCannotFollow() throws Exception {
        mvc.perform(post("/users/bob/follow").with(csrf()))
                .andExpect(status().is3xxRedirection());

        assertEquals(0, follows.countFollowers("bob"));
    }

    @Test
    void followingYourselfIsABadRequest() throws Exception {
        mvc.perform(post("/users/anna/follow").with(csrf()).cookie(loginAs("anna")))
                .andExpect(status().isBadRequest());

        assertEquals(0, follows.countFollowers("anna"));
    }

    @Test
    void followingAnUnknownUserIsNotFound() throws Exception {
        mvc.perform(post("/users/nobody/follow").with(csrf()).cookie(loginAs("anna")))
                .andExpect(status().isNotFound());
    }

    @Test
    void followingTwiceStillCountsOnce() throws Exception {
        mvc.perform(post("/users/bob/follow").with(csrf()).cookie(loginAs("anna"))).andExpect(status().isOk());
        mvc.perform(post("/users/bob/follow").with(csrf()).cookie(loginAs("anna"))).andExpect(status().isOk());

        assertEquals(1, follows.countFollowers("bob"));
    }

    @Test
    void unfollowingReturnsTheFollowButton() throws Exception {
        follows.follow("anna", "bob");

        mvc.perform(delete("/users/bob/follow").with(csrf()).cookie(loginAs("anna")))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("hx-post=\"/users/bob/follow\"")))
                .andExpect(content().string(Matchers.containsString("<strong>0</strong> followers")));

        assertFalse(follows.isFollowing("anna", "bob"));
    }

    @Test
    void theRowViewAnswersWithJustTheButton() throws Exception {
        mvc.perform(post("/users/bob/follow").param("view", "row").with(csrf()).cookie(loginAs("anna")))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("row-follow")))
                .andExpect(content().string(Matchers.containsString("hx-delete=\"/users/bob/follow?view=row\"")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("follow-box"))));
    }

    @Test
    void anotherUsersProfileOffersFollowAndYourOwnDoesNot() throws Exception {
        mvc.perform(get("/users/bob").cookie(loginAs("anna")))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("hx-post=\"/users/bob/follow\"")));

        mvc.perform(get("/users/anna").cookie(loginAs("anna")))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.not(Matchers.containsString("hx-post=\"/users/anna/follow\""))))
                .andExpect(content().string(Matchers.not(Matchers.containsString("hx-delete=\"/users/anna/follow\""))));
    }

    @Test
    void theProfileShowsTheCounts() throws Exception {
        follows.follow("anna", "bob");
        follows.follow("carl", "bob");
        follows.follow("bob", "anna");

        mvc.perform(get("/users/bob").cookie(loginAs("anna")))
                .andExpect(content().string(Matchers.containsString("<strong>2</strong> followers")))
                .andExpect(content().string(Matchers.containsString("<strong>1</strong> following")));
    }

    @Test
    void theFollowersPageListsWhoFollows() throws Exception {
        follows.follow("anna", "bob");

        mvc.perform(get("/users/bob/followers").cookie(loginAs("bob")))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("Anna")))
                .andExpect(content().string(Matchers.containsString("Followers of @bob")));
    }

    @Test
    void theFollowingPageListsWhomAUserFollows() throws Exception {
        follows.follow("anna", "bob");

        mvc.perform(get("/users/anna/following").cookie(loginAs("anna")))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("Bob")))
                .andExpect(content().string(Matchers.containsString("hx-delete=\"/users/bob/follow?view=row\"")));
    }

    @Test
    void anEmptyListShowsAMessage() throws Exception {
        mvc.perform(get("/users/carl/followers").cookie(loginAs("anna")))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("Nobody follows @carl yet.")));
    }

    @Test
    void yourOwnRowHasNoFollowButton() throws Exception {
        follows.follow("anna", "bob");

        mvc.perform(get("/users/bob/followers").cookie(loginAs("anna")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("/users/anna/follow"))));
    }

    @Test
    void theHomeTimelineShowsFollowedUsersPostsButNotStrangers() throws Exception {
        follows.follow("anna", "bob");
        postAs(bob, "bob wrote this");
        postAs(carl, "carl wrote this");

        mvc.perform(get("/").cookie(loginAs("anna")))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("bob wrote this")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("carl wrote this"))));
    }

    @Test
    void anEmptyTimelineExplainsWhatToDo() throws Exception {
        mvc.perform(get("/").cookie(loginAs("anna")))
                .andExpect(content().string(Matchers.containsString("follow someone")));
    }

    @Test
    void theFirstPageEndsWithALoadMoreElementAndTheNextPageHasTheRest() throws Exception {
        for (int i = 10; i < 35; i++) {
            postAs(anna, "entry " + i);
        }

        mvc.perform(get("/").cookie(loginAs("anna")))
                .andExpect(content().string(Matchers.containsString("hx-trigger=\"revealed\"")))
                .andExpect(content().string(Matchers.containsString("hx-get=\"/timeline?cursor=")))
                .andExpect(content().string(Matchers.containsString("entry 34")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("entry 10"))));

        TimelineCursor next = timeline.homeTimeline("anna", TimelineCursor.START).next().orElseThrow();

        mvc.perform(get("/timeline").param("cursor", next.encode()).cookie(loginAs("anna")))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("entry 10")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("entry 34"))))
                .andExpect(content().string(Matchers.not(Matchers.containsString("hx-trigger=\"revealed\""))));
    }

    @Test
    void anInvalidCursorIsABadRequest() throws Exception {
        mvc.perform(get("/timeline").param("cursor", "garbage").cookie(loginAs("anna")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void theTimelineFragmentNeedsLogin() throws Exception {
        mvc.perform(get("/timeline")).andExpect(status().is3xxRedirection());
    }

    @Test
    void aProfilesPostsLoadMoreToo() throws Exception {
        for (int i = 10; i < 35; i++) {
            postAs(anna, "entry " + i);
        }
        TimelineCursor next = timeline.userPosts("anna", TimelineCursor.START).next().orElseThrow();

        mvc.perform(get("/users/anna/posts").param("cursor", next.encode()).cookie(loginAs("bob")))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("entry 10")));

        mvc.perform(get("/users/nobody/posts").cookie(loginAs("bob")))
                .andExpect(status().isNotFound());
    }

    @Test
    void unfollowingSomeoneYouDoNotFollowIsNotAnError() throws Exception {
        mvc.perform(delete("/users/bob/follow").with(csrf()).cookie(loginAs("anna")))
                .andExpect(status().isOk());
    }
}
