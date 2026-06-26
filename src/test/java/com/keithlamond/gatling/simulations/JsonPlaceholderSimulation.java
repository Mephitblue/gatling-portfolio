package com.keithlamond.gatling.simulations;

import io.gatling.javaapi.core.ScenarioBuilder;
import io.gatling.javaapi.core.Simulation;
import io.gatling.javaapi.http.HttpProtocolBuilder;
import static io.gatling.javaapi.http.HttpDsl.*;
import static io.gatling.javaapi.core.CoreDsl.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.keithlamond.gatling.models.Post;

/**
 * JsonPlaceholderSimulation is a Gatling performance test simulation targeting
 * the JSONPlaceholder public REST API (https://jsonplaceholder.typicode.com).
 *
 * This simulation demonstrates four load patterns commonly used in performance testing:
 *
 *   Browse posts      — 10 concurrent users hitting GET /posts simultaneously,
 *                       simulating a spike of users loading the same resource at once.
 *
 *   Read single post  — 20 users ramped up over 10 seconds hitting GET /posts/1,
 *                       simulating gradual traffic growth against a single resource.
 *
 *   Create post       — 5 concurrent users hitting POST /posts with a serialized
 *                       JSON request body, simulating concurrent write operations.
 *
 *   Mixed workload    — 5 concurrent users performing a GET /posts followed by a
 *                       GET /posts/1 with a 1 second think time between requests,
 *                       simulating realistic user browsing behavior.
 *
 * Assertions applied globally across all scenarios:
 *   - 95th percentile response time must be under 2000ms
 *   - Zero failed requests permitted
 *
 * Request bodies for POST requests are built using a Post POJO serialized
 * to JSON via Jackson ObjectMapper, demonstrating reusable test data modeling.
 */

public class JsonPlaceholderSimulation extends Simulation {

    private final String postBody;

    {
        try {
            Post newPost = new Post(1, "Test Post", "Test Body");
            postBody = new ObjectMapper().writeValueAsString(newPost);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize Post to JSON", e);
        }
    }

    HttpProtocolBuilder httpProtocol = http
            .baseUrl("https://jsonplaceholder.typicode.com")
            .acceptHeader("application/json");

    ScenarioBuilder browsePosts = scenario("GET /posts with 10 concurrent users")
            .exec(http("GET /posts")
                .get("/posts")
                .check(status().is(200)));


    ScenarioBuilder readSinglePost = scenario("GET /posts/1 with ramp-up")
            .exec(http("GET /posts/1")
                .get("/posts/1")
                .check(status().is(200)));

    ScenarioBuilder createPost = scenario("POST /posts with 5 concurrent users")
            .exec(http("POST /posts")
                .post("/posts")
                .header("Content-Type", "application/json")
                .body(StringBody(postBody))
                .check(status().is(201)));

    ScenarioBuilder mixedWorkload = scenario("Mixed workload - browse then read")
            .exec(http("GET /posts")
                .get("/posts")
                .check(status().is(200)))
            .pause(1)
            .exec(http("GET /posts/1")
                .get("/posts/1")
                .check(status().is(200)));

    {
        setUp(browsePosts.injectOpen(
            atOnceUsers(10)
        ),
        readSinglePost.injectOpen(
            rampUsers(20).during(10)
        ),
        createPost.injectOpen(
            atOnceUsers(5)
        ),
        mixedWorkload.injectOpen(
            atOnceUsers(5)
        )
        ).protocols(httpProtocol)
        .assertions(
            global().responseTime().percentile(95).lt(2000),
            global().failedRequests().count().is(0L)
        );
    }
}
