# spring-cloud-stream-kafka-elasticsearch

[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)
[![Buy Me A Coffee](https://img.shields.io/badge/Buy%20Me%20A%20Coffee-ivan.franchin-FFDD00?logo=buymeacoffee&logoColor=black)](https://buymeacoffee.com/ivan.franchin)

The goal of this project is to implement a "News" processing pipeline composed of five [`Spring Boot`](https://docs.spring.io/spring-boot/index.html) applications: `producer-api`, `categorizer-service`, `collector-service`, `publisher-api` and `news-client`.

## Proof-of-Concepts & Articles

On [ivangfr.github.io](https://ivangfr.github.io), I have compiled my Proof-of-Concepts (PoCs) and articles. You can easily search for the technology you are interested in by using the filter. Who knows, perhaps I have already implemented a PoC or written an article about what you are looking for.

## Additional Readings

- **Medium**: [**Implementing a Kafka Producer and Consumer using Spring Cloud Stream**](https://medium.com/@ivangfr/implementing-a-kafka-producer-and-consumer-using-spring-cloud-stream-d4b9a6a9eab1)
- **Medium**: [**Implementing Unit Tests for a Kafka Producer and Consumer that uses Spring Cloud Stream**](https://medium.com/@ivangfr/implementing-unit-tests-for-a-kafka-producer-and-consumer-that-uses-spring-cloud-stream-f7a98a89fcf2)
- **Medium**: [**Implementing End-to-End Testing for a Kafka Producer and Consumer that uses Spring Cloud Stream**](https://medium.com/@ivangfr/implementing-end-to-end-testing-for-a-kafka-producer-and-consumer-that-uses-spring-cloud-stream-fbf5e666899e)
- **Medium**: [**Configuring Distributed Tracing with Zipkin in a Kafka Producer and Consumer that uses Spring Cloud Stream**](https://medium.com/@ivangfr/configuring-distributed-tracing-with-zipkin-in-a-kafka-producer-and-consumer-that-uses-spring-cloud-9f1e55468b9e)
- **Medium**: [**Using CloudEvents in a Kafka Producer and Consumer that uses Spring Cloud Stream**](https://medium.com/@ivangfr/using-cloudevents-in-a-kafka-producer-and-consumer-that-uses-spring-cloud-stream-9c51670b5566)

## Technologies used

- [`Spring Cloud Stream`](https://docs.spring.io/spring-cloud-stream/docs/current/reference/html/) to build highly scalable event-driven applications connected with shared messaging systems.
- [`Spring Cloud Schema Registry`](https://docs.spring.io/spring-cloud-schema-registry/docs/current/reference/html/spring-cloud-schema-registry.html) that supports schema evolution so that the data can be evolved over time; besides, it lets you store schema information in a textual format (typically JSON) and makes that information accessible to various applications that need it to receive and send data in binary format.
- [`Spring Data Elasticsearch`](https://docs.spring.io/spring-data/elasticsearch/reference/) to persist data in [`Elasticsearch`](https://www.elastic.co/elasticsearch).
- [`Spring Cloud OpenFeign`](https://docs.spring.io/spring-cloud-openfeign/docs/current/reference/html/) to write web service clients easily.
- [`Thymeleaf`](https://www.thymeleaf.org/) as HTML template.
- [`Zipkin`](https://zipkin.io) to visualize traces between and within applications.
- [`Eureka`](https://github.com/Netflix/eureka) as service registration and discovery.

> **Note:** In [`docker-swarm-environment`](https://github.com/ivangfr/docker-swarm-environment) repository, it is shown how to deploy this project into a cluster of Docker Engines in swarm mode.

## Project Overview

![Project Overview](documentation/project-overview.png)

## Applications

- **producer-api**

  `Spring Boot` Web Java application that creates news and pushes news events to the `producer.news` topic in `Kafka`.

- **categorizer-service**

  `Spring Boot` Web Java application that listens to news events in the `producer.news` topic in `Kafka`, categorizes and pushes them to the `categorizer.news` topic.

- **collector-service**

  `Spring Boot` Web Java application that listens for news events in the `categorizer.news` topic in `Kafka`, saves them in `Elasticsearch` and pushes the news events to the `collector.news` topic.

- **publisher-api**

  `Spring Boot` Web Java application that reads directly from `Elasticsearch` and exposes a REST API. It doesn't listen to `Kafka`.

- **news-client**

  `Spring Boot` Web java application that provides a User Interface to see the news. It implements a `Websocket` that consumes news events from the topic `collector.news`. So, news is updated on the fly on the main page. Besides, `news-client` communicates directly with `publisher-api` whenever searching for a specific news item or updating it is needed.

  The `Websocket` operation is shown in the short gif below. News is created in `producer-api` and, immediately, it appears in `news-client`.

  ![Websocket operation](documentation/websocket-operation.gif)

## Prerequisites

- [`Java 25`](https://www.oracle.com/java/technologies/downloads/#java25) or higher.
- A containerization tool such as [`Docker`](https://www.docker.com/), [`Podman`](https://podman.io/), etc.

## Generate NewsEvent

- Open a terminal and navigate to the `spring-cloud-stream-kafka-elasticsearch` root folder.

- Run the following command to generate `NewsEvent`:
  ```bash
  ./mvnw clean install --projects commons-news
  ```

  It will install `commons-news-1.0.0.jar` in your local `Maven` repository, so that it can be visible by all services.

## Start Environment

- In a terminal, navigate to the `spring-cloud-stream-kafka-elasticsearch` root folder, and run:
  ```bash
  docker compose up -d
  ```

- Wait for Docker containers to be up and running. To check it, run:
  ```bash
  docker ps -a
  ```

## Running Applications with Maven

Inside the `spring-cloud-stream-kafka-elasticsearch` root folder, run the following `Maven` commands in different terminals:

- **eureka-server**

  ```bash
  ./mvnw clean spring-boot:run --projects eureka-server
  ```

- **producer-api**

  ```bash
  ./mvnw clean spring-boot:run --projects producer-api -Dspring-boot.run.jvmArguments="-Dserver.port=9080"
  ```

- **categorizer-service**

  ```bash
  ./mvnw clean spring-boot:run --projects categorizer-service -Dspring-boot.run.jvmArguments="-Dserver.port=9081"
  ```

- **collector-service**

  ```bash
  ./mvnw clean spring-boot:run --projects collector-service -Dspring-boot.run.jvmArguments="-Dserver.port=9082"
  ```

- **publisher-api**

  ```bash
  ./mvnw clean spring-boot:run --projects publisher-api -Dspring-boot.run.jvmArguments="-Dserver.port=9083"
  ```

- **news-client**

  ```bash
  ./mvnw clean spring-boot:run --projects news-client
  ```

## Running Applications as Docker containers

### Build Application's Docker Image

- In a terminal, make sure you are in the `spring-cloud-stream-kafka-elasticsearch` root folder.
- To build the application's Docker images, run the following script:
  ```bash
  ./build-docker-images.sh
  ```

### Application's Environment Variables

- **producer-api**

  | Environment Variable | Description |
  |----------------------|-------------|
  | `KAFKA_HOST` | Specify the host of the `Kafka` message broker to use (default `localhost`) |
  | `KAFKA_PORT` | Specify the port of the `Kafka` message broker to use (default `29092`) |
  | `SCHEMA_REGISTRY_HOST` | Specify the host of the `Schema Registry` to use (default `localhost`) |
  | `SCHEMA_REGISTRY_PORT` | Specify the port of the `Schema Registry` to use (default `8081`) |
  | `EUREKA_HOST` | Specify the host of the `Eureka` service discovery to use (default `localhost`) |
  | `EUREKA_PORT` | Specify the port of the `Eureka` service discovery to use (default `8761`) |
  | `ZIPKIN_HOST` | Specify the host of the `Zipkin` distributed tracing system to use (default `localhost`) |
  | `ZIPKIN_PORT` | Specify the port of the `Zipkin` distributed tracing system to use (default `9411`) |

- **categorizer-service**

  | Environment Variable | Description |
  |----------------------|-------------|
  | `KAFKA_HOST` | Specify the host of the `Kafka` message broker to use (default `localhost`) |
  | `KAFKA_PORT` | Specify the port of the `Kafka` message broker to use (default `29092`) |
  | `SCHEMA_REGISTRY_HOST` | Specify the host of the `Schema Registry` to use (default `localhost`) |
  | `SCHEMA_REGISTRY_PORT` | Specify the port of the `Schema Registry` to use (default `8081`) |
  | `EUREKA_HOST` | Specify the host of the `Eureka` service discovery to use (default `localhost`) |
  | `EUREKA_PORT` | Specify the port of the `Eureka` service discovery to use (default `8761`) |
  | `ZIPKIN_HOST` | Specify the host of the `Zipkin` distributed tracing system to use (default `localhost`) |
  | `ZIPKIN_PORT` | Specify the port of the `Zipkin` distributed tracing system to use (default `9411`) |

- **collector-service**

  | Environment Variable | Description |
  |----------------------|-------------|
  | `ELASTICSEARCH_HOST` | Specify the host of the `Elasticsearch` search engine to use (default `localhost`) |
  | `ELASTICSEARCH_NODES_PORT` | Specify the node port of the `Elasticsearch` search engine to use (default `9300`) |
  | `ELASTICSEARCH_REST_PORT` | Specify the REST port of the `Elasticsearch` search engine to use (default `9200`) |
  | `KAFKA_HOST` | Specify the host of the `Kafka` message broker to use (default `localhost`) |
  | `KAFKA_PORT` | Specify the port of the `Kafka` message broker to use (default `29092`) |
  | `SCHEMA_REGISTRY_HOST` | Specify the host of the `Schema Registry` to use (default `localhost`) |
  | `SCHEMA_REGISTRY_PORT` | Specify the port of the `Schema Registry` to use (default `8081`) |
  | `EUREKA_HOST` | Specify the host of the `Eureka` service discovery to use (default `localhost`) |
  | `EUREKA_PORT` | Specify the port of the `Eureka` service discovery to use (default `8761`) |
  | `ZIPKIN_HOST` | Specify the host of the `Zipkin` distributed tracing system to use (default `localhost`) |
  | `ZIPKIN_PORT` | Specify the port of the `Zipkin` distributed tracing system to use (default `9411`) |

- **publisher-api**

  | Environment Variable | Description |
  |----------------------|-------------|
  | `ELASTICSEARCH_HOST` | Specify the host of the `Elasticsearch` search engine to use (default `localhost`) |
  | `ELASTICSEARCH_NODES_PORT` | Specify the node port of the `Elasticsearch` search engine to use (default `9300`) |
  | `ELASTICSEARCH_REST_PORT` | Specify the REST port of the `Elasticsearch` search engine to use (default `9200`) |
  | `EUREKA_HOST` | Specify the host of the `Eureka` service discovery to use (default `localhost`) |
  | `EUREKA_PORT` | Specify the port of the `Eureka` service discovery to use (default `8761`) |
  | `ZIPKIN_HOST` | Specify the host of the `Zipkin` distributed tracing system to use (default `localhost`) |
  | `ZIPKIN_PORT` | Specify the port of the `Zipkin` distributed tracing system to use (default `9411`) |

- **news-client**

  | Environment Variable | Description |
  |----------------------|-------------|
  | `KAFKA_HOST` | Specify the host of the `Kafka` message broker to use (default `localhost`) |
  | `KAFKA_PORT` | Specify the port of the `Kafka` message broker to use (default `29092`) |
  | `SCHEMA_REGISTRY_HOST` | Specify the host of the `Schema Registry` to use (default `localhost`) |
  | `SCHEMA_REGISTRY_PORT` | Specify the port of the `Schema Registry` to use (default `8081`) |
  | `EUREKA_HOST` | Specify the host of the `Eureka` service discovery to use (default `localhost`) |
  | `EUREKA_PORT` | Specify the port of the `Eureka` service discovery to use (default `8761`) |
  | `ZIPKIN_HOST` | Specify the host of the `Zipkin` distributed tracing system to use (default `localhost`) |
  | `ZIPKIN_PORT` | Specify the port of the `Zipkin` distributed tracing system to use (default `9411`) |

### Run Application's Docker Container

- In a terminal, make sure you are inside the `spring-cloud-stream-kafka-elasticsearch` root folder.
- Run the following script:
  ```bash
  ./start-apps.sh
  ```

## Application URLs

| Application | URL |
|-------------|-----|
| producer-api | http://localhost:9080/swagger-ui.html |
| publisher-api | http://localhost:9083/swagger-ui.html |
| news-client | http://localhost:8080 |

## Useful links

- **Eureka**

  `Eureka` can be accessed at http://localhost:8761

  ![Eureka](documentation/eureka.png)

- **Zipkin**

  `Zipkin` can be accessed at http://localhost:9411

  ![Zipkin](documentation/zipkin.png)

- **Kafdrop**

  `Kafdrop` can be accessed at http://localhost:9000

- **Schema Registry UI**

  `Schema Registry UI` can be accessed at http://localhost:8001

- **Elasticsearch REST API**

  Check if ES is up and running
  ```bash
  curl localhost:9200
  ```

  Check indexes
  ```bash
  curl "localhost:9200/_cat/indices?v"
  ```

  Check _news_ index mapping
  ```bash
  curl "localhost:9200/news/_mapping?pretty"
  ```

  Simple search
  ```bash
  curl "localhost:9200/news/_search?pretty"
  ```

  Delete _news_ index
  ```bash
  curl -X DELETE localhost:9200/news
  ```

## Shutdown

- To stop applications:
  - If they were started with `Maven`, go to the terminals where they are running and press `Ctrl+C`.
  - If they were started as Docker containers, in a terminal and inside the `spring-cloud-stream-kafka-elasticsearch` root folder, run the script below:
    ```bash
    ./stop-apps.sh
    ```

- To stop and remove Compose containers, network and volumes, in a terminal, navigate to the `spring-cloud-stream-kafka-elasticsearch` root folder, and run the following command:
  ```bash
  docker compose down -v
  ```

## Running Tests

To run all tests, in a terminal and inside the `spring-cloud-stream-kafka-elasticsearch` root folder, run the following command:
```bash
./mvnw clean test
```

To run the tests of one module, add `--projects <module>`. For instance, to run the `producer-api` tests:
```bash
./mvnw clean test --projects producer-api
```

## Cleanup

To remove the Docker images created by this project, in a terminal and inside the `spring-cloud-stream-kafka-elasticsearch` root folder, run the script below:
```bash
./remove-docker-images.sh
```

## Code Formatting

This project enforces consistent formatting using the [Spotless](https://github.com/diffplug/spotless/tree/main/plugin-maven) Maven plugin with [google-java-format](https://github.com/google/google-java-format) (GOOGLE style) for Java and [Prettier](https://prettier.io/) for JS/HTML (used by the `news-client`).

- **Check formatting**:
  ```bash
  ./mvnw spotless:check
  ```

- **Auto-fix formatting**:
  ```bash
  ./mvnw spotless:apply
  ```

Formatting is enforced automatically during `./mvnw test`.

## How to optimize GIFs and PNGs in documentation folder

\[**Medium**\]: [**How I Reduce GIF and Screenshot Sizes for My Technical Articles on macOS**](https://medium.com/itnext/how-i-reduce-gif-and-screenshot-sizes-for-my-technical-articles-on-macos-7fea331afc68)

## Support

If you find this useful, consider buying me a coffee:

<a href="https://buymeacoffee.com/ivan.franchin"><img src="https://cdn.buymeacoffee.com/buttons/v2/default-yellow.png" alt="Buy Me A Coffee" height="50"></a>

## License

This project is licensed under the [MIT License](./LICENSE).
