package com.jk.explore.infra.sqssns;

import java.net.URI;
import java.util.List;
import java.util.Map;
import org.testcontainers.containers.GenericContainer;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.Message;
import software.amazon.awssdk.services.sqs.model.QueueAttributeName;

/** A morning at a bakery that takes orders online. */
public final class Bakery {

    static final String IMAGE = "motoserver/moto:5.2.7";

    private Bakery() {
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        Story story = new Story();
        try (var server = Servers.local(IMAGE, 200, 5000)) {
            server.start();
            // Made-up names: the stand-in accepts anything.
            var anyone = StaticCredentialsProvider.create(AwsBasicCredentials.create("local", "local"));
            URI here = URI.create("http://127.0.0.1:" + server.getMappedPort(5000));
            try (SqsClient sqs = SqsClient.builder().endpointOverride(here).region(Region.EU_WEST_1).credentialsProvider(anyone)
                            .httpClient(UrlConnectionHttpClient.create()).build();
                    SnsClient sns = SnsClient.builder().endpointOverride(here).region(Region.EU_WEST_1).credentialsProvider(anyone)
                            .httpClient(UrlConnectionHttpClient.create()).build()) {
                line(story, sqs);
                neverWorks(story, sqs);
                clicks(story, sqs);
                ready(story, sqs, sns);
            }
        }
        return story.text();
    }

    private static void line(Story story, SqsClient sqs) throws InterruptedException {
        story.moment("AN ORDER WAITS IN LINE");
        String oven = queue(sqs, "oven", Map.of(QueueAttributeName.VISIBILITY_TIMEOUT, "1"));
        sqs.sendMessage(m -> m.queueUrl(oven).messageBody("lemon cake"));
        Message order = take(sqs, oven);
        story.say("the baker takes: " + order.body());
        sqs.deleteMessage(d -> d.queueUrl(oven).receiptHandle(order.receiptHandle()));
        story.say("it is baked and crossed off, orders waiting: " + waiting(sqs, oven));

        story.moment("THE BAKER FAINTS");
        sqs.sendMessage(m -> m.queueUrl(oven).messageBody("apple pie"));
        story.say("the baker takes: " + take(sqs, oven).body() + ", and faints");
        story.say("right now nobody else can see the order: " + (take(sqs, oven) == null));
        Thread.sleep(1500);
        Message again = take(sqs, oven);
        story.say("a moment later the second baker finds: " + again.body());
        sqs.deleteMessage(d -> d.queueUrl(oven).receiptHandle(again.receiptHandle()));
    }

    private static void neverWorks(Story story, SqsClient sqs) throws InterruptedException {
        story.moment("A CAKE THAT NEVER WORKS");
        String problems = queue(sqs, "problems", Map.of());
        String oven = queue(sqs, "big-oven", Map.of(QueueAttributeName.VISIBILITY_TIMEOUT, "1",
                QueueAttributeName.REDRIVE_POLICY, "{\"deadLetterTargetArn\":\"" + arn(sqs, problems) + "\",\"maxReceiveCount\":\"2\"}"));
        sqs.sendMessage(m -> m.queueUrl(oven).messageBody("cake with 90 candles"));
        int tries = 0;
        for (int i = 0; i < 4; i++) {
            tries += take(sqs, oven) != null ? 1 : 0;
            Thread.sleep(1200);
        }
        story.say("taken out of the oven burnt, tries: " + tries);
        story.say("put aside for the boss: " + take(sqs, problems).body());
    }

    private static void clicks(Story story, SqsClient sqs) {
        story.moment("CLICK, CLICK, CLICK");
        String orders = queue(sqs, "orders.fifo", Map.of(QueueAttributeName.FIFO_QUEUE, "true"));
        for (int click = 0; click < 3; click++) {
            sqs.sendMessage(m -> m.queueUrl(orders).messageBody("carrot cake").messageGroupId("web").messageDeduplicationId("order 55"));
        }
        story.say("an impatient customer clicks three times, orders in line: " + waiting(sqs, orders));
    }

    private static void ready(Story story, SqsClient sqs, SnsClient sns) {
        story.moment("\"THE CAKE IS READY!\"");
        String topic = sns.createTopic(t -> t.name("ready")).topicArn();
        String shop = queue(sqs, "shop", Map.of());
        String driver = queue(sqs, "driver", Map.of());
        sns.subscribe(s -> s.topicArn(topic).protocol("sqs").endpoint(arn(sqs, shop))
                .attributes(Map.of("RawMessageDelivery", "true")));
        sns.subscribe(s -> s.topicArn(topic).protocol("sqs").endpoint(arn(sqs, driver))
                .attributes(Map.of("RawMessageDelivery", "true", "FilterPolicy", "{\"how\":[\"delivery\"]}")));
        shout(sns, topic, "lemon cake", "pickup");
        shout(sns, topic, "apple pie", "delivery");
        story.say("the lemon cake is picked up, the apple pie is delivered");
        story.say("messages for the shop: " + waiting(sqs, shop));

        story.moment("ONLY DELIVERIES, PLEASE");
        story.say("messages for the driver: " + waiting(sqs, driver) + ", about the " + take(sqs, driver).body());
    }

    private static void shout(SnsClient sns, String topic, String what, String how) {
        sns.publish(p -> p.topicArn(topic).message(what)
                .messageAttributes(Map.of("how", software.amazon.awssdk.services.sns.model.MessageAttributeValue.builder()
                        .dataType("String").stringValue(how).build())));
    }

    private static String queue(SqsClient sqs, String name, Map<QueueAttributeName, String> attributes) {
        return sqs.createQueue(q -> q.queueName(name).attributes(attributes)).queueUrl();
    }

    private static String arn(SqsClient sqs, String queue) {
        return sqs.getQueueAttributes(a -> a.queueUrl(queue).attributeNames(QueueAttributeName.QUEUE_ARN))
                .attributes().get(QueueAttributeName.QUEUE_ARN);
    }

    private static String waiting(SqsClient sqs, String queue) {
        return sqs.getQueueAttributes(a -> a.queueUrl(queue).attributeNames(QueueAttributeName.APPROXIMATE_NUMBER_OF_MESSAGES))
                .attributes().get(QueueAttributeName.APPROXIMATE_NUMBER_OF_MESSAGES);
    }

    private static Message take(SqsClient sqs, String queue) {
        List<Message> messages = sqs.receiveMessage(r -> r.queueUrl(queue).maxNumberOfMessages(1)).messages();
        return messages.isEmpty() ? null : messages.getFirst();
    }
}
