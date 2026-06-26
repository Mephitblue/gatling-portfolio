# Gatling Performance Test Framework

A Java-based performance test framework built with Gatling, demonstrating common load testing patterns against a live REST API.

## Framework Design

The simulation is structured around four load patterns that represent real-world performance testing scenarios:

**Concurrent spike** — all virtual users start simultaneously, simulating a sudden burst of traffic against a single endpoint.

**Ramp-up load** — virtual users are introduced gradually over a defined time period, simulating organic traffic growth and allowing observation of how response times degrade under increasing load.

**Concurrent write operations** — multiple users performing POST requests simultaneously, simulating concurrent write load against the API.

**Mixed workload** — virtual users perform a sequence of requests with think time between them, simulating realistic browsing behavior rather than pure load.

## Project Structure

```
src/test/java/com/keithlamond/gatling/
├── models/
│   └── Post.java                          # POJO for POST request body serialization
└── simulations/
    └── JsonPlaceholderSimulation.