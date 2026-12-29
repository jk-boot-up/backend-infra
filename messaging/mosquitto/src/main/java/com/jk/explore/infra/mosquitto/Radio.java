package com.jk.explore.infra.mosquitto;

import com.hivemq.client.mqtt.MqttGlobalPublishFilter;
import com.hivemq.client.mqtt.datatypes.MqttQos;
import com.hivemq.client.mqtt.mqtt5.Mqtt5BlockingClient;
import com.hivemq.client.mqtt.mqtt5.Mqtt5Client;
import com.hivemq.client.mqtt.mqtt5.message.disconnect.Mqtt5DisconnectReasonCode;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

/** One small device: a thermometer, a lamp, or a phone. It sends messages, and hears those it has asked for. */
final class Radio implements AutoCloseable {

    /** A message as it arrived. "Kept" means that the broker had it in store. */
    record Heard(String topic, String text, boolean kept) {
        @Override
        public String toString() {
            return topic + " = " + text;
        }
    }

    private final Mqtt5BlockingClient client;
    private final BlockingQueue<Heard> arriving = new LinkedBlockingQueue<>();
    private final List<Heard> all = new CopyOnWriteArrayList<>();

    private Radio(Mqtt5BlockingClient client) {
        this.client = client;
        client.toAsync().publishes(MqttGlobalPublishFilter.ALL, message -> {
            Heard heard = new Heard(message.getTopic().toString(), new String(message.getPayloadAsBytes(), StandardCharsets.UTF_8), message.isRetain());
            all.add(heard);
            arriving.add(heard);
        });
    }

    private static Mqtt5BlockingClient client(String name, int port) {
        return Mqtt5Client.builder().identifier(name).serverHost("127.0.0.1").serverPort(port).buildBlocking();
    }

    /** Switches on. What was missed in the meantime is lost. */
    static Radio on(String name, int port) {
        Radio radio = new Radio(client(name, port));
        radio.client.connectWith().cleanStart(true).keepAlive(5).send();
        return radio;
    }

    /** Switches on with a name that the broker remembers for an hour. Important messages wait for it. */
    static Radio remembered(String name, int port) {
        Radio radio = new Radio(client(name, port));
        radio.client.connectWith().cleanStart(false).sessionExpiryInterval(3600).keepAlive(5).send();
        return radio;
    }

    /** Leaves a last message with the broker. It is sent if this device disappears without saying goodbye. */
    static Radio withLastWords(String name, int port, String topic, String text) {
        Radio radio = new Radio(client(name, port));
        radio.client.connectWith().cleanStart(true).keepAlive(5)
                .willPublish().topic(topic).payload(text.getBytes(StandardCharsets.UTF_8)).qos(MqttQos.AT_LEAST_ONCE).retain(true).applyWillPublish()
                .send();
        return radio;
    }

    Radio listenTo(String topics) {
        client.subscribeWith().topicFilter(topics).qos(MqttQos.AT_LEAST_ONCE).send();
        return this;
    }

    void say(String topic, String text) {
        client.publishWith().topic(topic).payload(text.getBytes(StandardCharsets.UTF_8)).qos(MqttQos.AT_LEAST_ONCE).send();
    }

    /** The broker keeps the last one of these for each topic, for everybody who comes later. */
    void sayAndKeep(String topic, String text) {
        client.publishWith().topic(topic).payload(text.getBytes(StandardCharsets.UTF_8)).qos(MqttQos.AT_LEAST_ONCE).retain(true).send();
    }

    /** Waits for the next message that fits. */
    Heard hear(Predicate<Heard> wanted) throws InterruptedException {
        long end = System.nanoTime() + TimeUnit.SECONDS.toNanos(20);
        while (System.nanoTime() < end) {
            Heard heard = arriving.poll(500, TimeUnit.MILLISECONDS);
            if (heard != null && wanted.test(heard)) {
                return heard;
            }
        }
        throw new IllegalStateException("nothing heard, only " + all);
    }

    List<Heard> all() {
        return all;
    }

    /**
     * Leaves, and lets the broker send the last words at once. When a battery is really empty, the broker does the same,
     * but only after it has heard nothing for one and a half times the keep-alive time. The story does not wait for that.
     */
    void die() {
        client.toAsync().disconnectWith().reasonCode(
                Mqtt5DisconnectReasonCode.DISCONNECT_WITH_WILL_MESSAGE).send().join();
    }

    @Override
    public void close() {
        if (client.getState().isConnected()) {
            client.disconnect();
        }
    }
}
