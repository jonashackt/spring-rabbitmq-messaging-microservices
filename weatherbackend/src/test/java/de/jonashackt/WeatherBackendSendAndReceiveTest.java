package de.jonashackt;

import com.fasterxml.jackson.core.JsonProcessingException;
import de.jonashackt.messaging.EventSimple;
import de.jonashackt.messaging.MessageSender;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.utility.DockerImageName;

import static de.jonashackt.common.ModelUtil.exampleEventGetOutlook;
import static de.jonashackt.messaging.Queues.QUEUE_WEATHER_BACKEND;
import static de.jonashackt.messaging.Queues.QUEUE_WEATHER_SIMPLE;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

@ExtendWith(OutputCaptureExtension.class)
@SpringBootTest(classes = WeatherBackendApplication.class)
public class WeatherBackendSendAndReceiveTest {

    static GenericContainer<?> rabbitMq = new GenericContainer<>(DockerImageName.parse("rabbitmq:management"))
            .withExposedPorts(5672)
            .waitingFor(Wait.forListeningPort());

    @BeforeAll
    static void startRabbitMq() {
        rabbitMq.start();
    }

    @AfterAll
    static void stopRabbitMq() {
        rabbitMq.stop();
    }

    @DynamicPropertySource
    static void rabbitProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.rabbitmq.host", rabbitMq::getHost);
        registry.add("spring.rabbitmq.port", () -> rabbitMq.getMappedPort(5672));
    }

    @Autowired
    private MessageSender messageSender;

    @Test
    public void is_EventSimple_send_and_received_by_MessageHandler(CapturedOutput output) throws JsonProcessingException, InterruptedException {

        EventSimple eventSimple = new EventSimple();
        eventSimple.setName("foo");

        messageSender.sendMessage(QUEUE_WEATHER_SIMPLE, eventSimple);

        Thread.sleep(2000);

        assertThat(output.getAll(), containsString("EventSimple received"));
    }

    @Test
    public void is_EventGetOutlook_send_and_received_by_MessageHandler(CapturedOutput output) throws JsonProcessingException, InterruptedException {

        messageSender.sendMessage(QUEUE_WEATHER_BACKEND, exampleEventGetOutlook());

        Thread.sleep(2000);

        assertThat(output.getAll(), containsString("EventGetOutlook received"));
    }

    @Test
    public void is_EventGetOutlook_send_and_EventGeneralOutlook_received(CapturedOutput output) throws JsonProcessingException, InterruptedException {

        messageSender.sendMessage(QUEUE_WEATHER_BACKEND, exampleEventGetOutlook());

        Thread.sleep(4000);

        assertThat(output.getAll(), containsString("EventGeneralOutlook received."));
    }
}
