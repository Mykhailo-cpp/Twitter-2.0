package com.twitter;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
import com.twitter.service.JwtService;
import com.twitter.service.LikeService;

import jakarta.servlet.http.Cookie;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class LikeFlowIntegrationTest {

    private static final String COOKIE = "pulse_token";

    @Autowired
    MockMvc mvc;

    @Autowired
    UserRepository users;

    @Autowired
    PostRepository posts;

    @Autowired
    LikeService likes;

    @Autowired
    JwtService jwtService;

    private User anna;
    private User bob;
    private Post bobsPost;

    @BeforeEach
    void seed() {
        posts.deleteAll();
        users.deleteAll();
        anna = users.save(new User("anna", "anna@example.com", "HASH", "Anna"));
        bob = users.save(new User("bob", "bob@example.com", "HASH", "Bob"));
        bobsPost = posts.save(new Post(bob, "bob's post"));
    }

    private Cookie loginAs(String username) {
        return new Cookie(COOKIE, jwtService.generateToken(username));
    }

    private String likeUrl() {
        return "/posts/" + bobsPost.getId() + "/like";
    }

    @Test
    void likingReturnsTheLikedButtonWithTheCount() throws Exception {
        mvc.perform(post(likeUrl()).with(csrf()).cookie(loginAs("anna")))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("hx-delete=\"" + likeUrl() + "\"")))
                .andExpect(content().string(Matchers.containsString(">1</span>")));

        assertEquals(1, likes.likeCount(bobsPost.getId()));
    }

    @Test
    void likingTwiceCountsOnce() throws Exception {
        mvc.perform(post(likeUrl()).with(csrf()).cookie(loginAs("anna"))).andExpect(status().isOk());
        mvc.perform(post(likeUrl()).with(csrf()).cookie(loginAs("anna"))).andExpect(status().isOk());

        assertEquals(1, likes.likeCount(bobsPost.getId()));
    }

    @Test
    void unlikingReturnsTheLikeButtonWithTheCountGoneDown() throws Exception {
        likes.like("anna", bobsPost.getId());

        mvc.perform(delete(likeUrl()).with(csrf()).cookie(loginAs("anna")))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("hx-post=\"" + likeUrl() + "\"")))
                .andExpect(content().string(Matchers.containsString(">0</span>")));

        assertEquals(0, likes.likeCount(bobsPost.getId()));
    }

    @Test
    void unlikingAPostYouNeverLikedIsNotAnError() throws Exception {
        mvc.perform(delete(likeUrl()).with(csrf()).cookie(loginAs("anna")))
                .andExpect(status().isOk());
    }

    @Test
    void likingAMissingPostIsNotFound() throws Exception {
        mvc.perform(post("/posts/999999/like").with(csrf()).cookie(loginAs("anna")))
                .andExpect(status().isNotFound());
    }

    @Test
    void likingWithoutTheCsrfTokenIsRejected() throws Exception {
        mvc.perform(post(likeUrl()).cookie(loginAs("anna")))
                .andExpect(status().isForbidden());

        assertEquals(0, likes.likeCount(bobsPost.getId()));
    }

    @Test
    void anAnonymousVisitorCannotLike() throws Exception {
        mvc.perform(post(likeUrl()).with(csrf()))
                .andExpect(status().is3xxRedirection());

        assertEquals(0, likes.likeCount(bobsPost.getId()));
    }

    @Test
    void eachViewerSeesTheirOwnLikeState() throws Exception {
        likes.like("anna", bobsPost.getId());

        mvc.perform(get("/users/bob").cookie(loginAs("anna")))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("hx-delete=\"" + likeUrl() + "\"")))
                .andExpect(content().string(Matchers.containsString(">1</span>")));

        mvc.perform(get("/users/bob").cookie(loginAs("bob")))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("hx-post=\"" + likeUrl() + "\"")));
    }
}
