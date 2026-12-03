package com.twitter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import com.twitter.service.JwtService;
import com.twitter.model.Post;
import com.twitter.model.User;
import com.twitter.repository.PostRepository;
import com.twitter.repository.UserRepository;

import jakarta.servlet.http.Cookie;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class PostFlowIntegrationTest {

    private static final String COOKIE = "pulse_token";

    @Autowired
    MockMvc mvc;

    @Autowired
    UserRepository users;

    @Autowired
    PostRepository posts;

    @Autowired
    JwtService jwtService;

    private User anna;
    private User bob;

    @BeforeEach
    void seed() {
        posts.deleteAll();
        users.deleteAll();
        anna = users.save(new User("anna", "anna@example.com", "HASH", "Anna"));
        bob = users.save(new User("bob", "bob@example.com", "HASH", "Bob"));
    }

    private Cookie loginAs(String username) {
        return new Cookie(COOKIE, jwtService.generateToken(username));
    }

    private Post postAs(User author, String text) {
        return posts.save(new Post(author, text));
    }

    // --- creating posts ---

    @Test
    void aValidPostReturnsTheCardForTheTimeline() throws Exception {
        mvc.perform(post("/posts").with(csrf()).cookie(loginAs("anna")).param("text", "hello pulse"))
                .andExpect(status().isOk())
                .andExpect(header().doesNotExist("HX-Retarget"))
                .andExpect(content().string(Matchers.containsString("hello pulse")));

        assertEquals(1, posts.count());
    }

    @Test
    void aPostWithoutTheCsrfTokenIsRejected() throws Exception {
        mvc.perform(post("/posts").cookie(loginAs("anna")).param("text", "sneaky"))
                .andExpect(status().isForbidden());

        assertEquals(0, posts.count());
    }

    @Test
    void anAnonymousPostIsSentToLogin() throws Exception {
        mvc.perform(post("/posts").with(csrf()).param("text", "anonymous"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));

        assertEquals(0, posts.count());
    }

    @Test
    void anEmptyPostRetargetsTheComposerWithAMessage() throws Exception {
        mvc.perform(post("/posts").with(csrf()).cookie(loginAs("anna")).param("text", "   "))
                .andExpect(status().isOk())
                .andExpect(header().string("HX-Retarget", "#composer"))
                .andExpect(content().string(Matchers.containsString("Write something first")));

        assertEquals(0, posts.count());
    }

    @Test
    void aPostLongerThan280CharactersIsRejected() throws Exception {
        mvc.perform(post("/posts").with(csrf()).cookie(loginAs("anna")).param("text", "a".repeat(281)))
                .andExpect(status().isOk())
                .andExpect(header().string("HX-Retarget", "#composer"))
                .andExpect(content().string(Matchers.containsString("at most 280 characters")));

        assertEquals(0, posts.count());
    }

    // --- deleting posts ---

    @Test
    void theAuthorCanDeleteTheirPost() throws Exception {
        Post post = postAs(anna, "to be removed");

        mvc.perform(delete("/posts/{id}", post.getId()).with(csrf()).cookie(loginAs("anna")))
                .andExpect(status().isOk());

        assertEquals(0, posts.count());
    }

    @Test
    void someoneElseCannotDeleteThePost() throws Exception {
        Post post = postAs(anna, "not yours one");

        mvc.perform(delete("/posts/{id}", post.getId()).with(csrf()).cookie(loginAs("bob")))
                .andExpect(status().isForbidden());

        assertEquals(1, posts.count());
    }

    @Test
    void deletingAMissingPostIsNotFound() throws Exception {
        mvc.perform(delete("/posts/{id}", 999_999L).with(csrf()).cookie(loginAs("anna")))
                .andExpect(status().isNotFound());
    }

    @Test
    void homeListsTheViewersOwnPostsAndTheComposer() throws Exception {
        postAs(anna, "anna thought one");
        postAs(bob, "bob thought one");

        mvc.perform(get("/").cookie(loginAs("anna")))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("anna thought one")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("bob thought one"))))
                .andExpect(content().string(Matchers.containsString("id=\"composer\"")))
                .andExpect(content().string(Matchers.containsString("name=\"_csrf\"")));
    }

    @Test
    void theProfileShowsThatUsersPosts() throws Exception {
        postAs(anna, "profile post");

        mvc.perform(get("/users/anna").cookie(loginAs("bob")))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("profile post")))
                .andExpect(content().string(Matchers.containsString("Anna")));
    }

    @Test
    void theDeleteButtonAppearsOnlyOnYourOwnPosts() throws Exception {
        postAs(anna, "anna post one");

        mvc.perform(get("/users/anna").cookie(loginAs("anna")))
                .andExpect(content().string(Matchers.containsString("hx-delete")));

        mvc.perform(get("/users/anna").cookie(loginAs("bob")))
                .andExpect(content().string(Matchers.not(Matchers.containsString("hx-delete"))));
    }

    @Test
    void theProfileOfAnUnknownUserIsNotFound() throws Exception {
        mvc.perform(get("/users/nobody").cookie(loginAs("anna")))
                .andExpect(status().isNotFound());
    }
}
