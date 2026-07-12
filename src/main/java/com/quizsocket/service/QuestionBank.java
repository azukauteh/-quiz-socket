package com.quizsocket.service;

import com.quizsocket.model.Question;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

@Component
public class QuestionBank {

    private final Random random = new Random();

    private final List<Question> questions = List.of(
            new Question("q1", "Which language does Spring Boot primarily target?",
                    List.of("Python", "Java", "Ruby", "Go"), 1, 15),
            new Question("q2", "What protocol does STOMP run over in this project?",
                    List.of("Raw TCP", "WebSocket", "gRPC", "MQTT"), 1, 15),
            new Question("q3", "Which data structure guards against double-answer race conditions here?",
                    List.of("ArrayList", "HashMap", "ConcurrentHashMap", "LinkedList"), 2, 15),
            new Question("q4", "What HTTP method creates a new room in this API?",
                    List.of("GET", "POST", "PUT", "DELETE"), 1, 10),
            new Question("q5", "In this game, who decides if an answer is correct?",
                    List.of("The client", "The server", "Majority vote", "First responder"), 1, 10),
            new Question("q6", "Which annotation maps a WebSocket destination to a method?",
                    List.of("@GetMapping", "@MessageMapping", "@Subscribe", "@EventListener"), 1, 15),
            new Question("q7", "What does STOMP stand for in this context?",
                    List.of("Simple Text Oriented Messaging Protocol", "Stream Transfer Object Model Protocol",
                            "State Transfer Over Messaging Pipeline", "Stateful TCP Message Protocol"), 0, 20),
            new Question("q8", "Which Spring stereotype is used for service classes?",
                    List.of("@Controller", "@Service", "@Component", "@Repository"), 1, 10),
            new Question("q9", "What collection type stores players in a room?",
                    List.of("List", "Set", "Map", "Queue"), 0, 10),
            new Question("q10", "Which logging library is used here?",
                    List.of("Log4j", "SLF4J", "java.util.logging", "Commons Logging"), 1, 10),
            new Question("q11", "What keyword prevents multiple threads from corrupting shared state?",
                    List.of("volatile", "synchronized", "transient", "static"), 1, 15),
            new Question("q12", "Which Spring Boot annotation starts the application?",
                    List.of("@SpringBootApplication", "@EnableAutoConfiguration", "@Configuration", "@BootApp"), 0, 10),
            new Question("q13", "Which HTTP status code indicates success?",
                    List.of("200", "404", "500", "302"), 0, 5),
            new Question("q14", "Which Java feature allows multiple threads?",
                    List.of("Streams", "Threads", "Lambdas", "Records"), 1, 10),
            new Question("q15", "Which keyword defines a constant in Java?",
                    List.of("final", "const", "static", "immutable"), 0, 5),
            new Question("q16", "Which collection is best for fast lookups?",
                    List.of("ArrayList", "LinkedList", "HashMap", "TreeSet"), 2, 10),
            new Question("q17", "Which Spring annotation maps REST endpoints?",
                    List.of("@RestController", "@Service", "@Bean", "@Autowired"), 0, 10),
            new Question("q18", "Which Maven command builds the project?",
                    List.of("mvn run", "mvn build", "mvn package", "mvn install"), 2, 10),
            new Question("q19", "Which keyword is used to inherit a class?",
                    List.of("extends", "implements", "inherits", "super"), 0, 5),
            new Question("q20", "Which Java type is immutable by default?",
                    List.of("String", "ArrayList", "HashMap", "Date"), 0, 10)
    );

    public List<Question> all() {
        return questions;
    }

    /**
     * Full question set, shuffled. Each call returns a new list instance so
     * shuffling one room's copy never touches another room's order or the
     * canonical list above.
     */
    public List<Question> shuffled() {
        List<Question> copy = new ArrayList<>(questions);
        Collections.shuffle(copy, random);
        return copy;
    }
}

