package com.jk.explore.infra.grpc;

import io.grpc.stub.StreamObserver;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/** Collects what the other side sends, so the story can wait for the next message. */
final class Inbox<T> implements StreamObserver<T> {

    private final BlockingQueue<T> messages = new LinkedBlockingQueue<>();

    @Override
    public void onNext(T message) {
        messages.add(message);
    }

    @Override
    public void onError(Throwable problem) {
        // The waiting side notices it, because no message comes.
    }

    @Override
    public void onCompleted() {
        // Nothing to do: everything has already arrived.
    }

    T next() throws InterruptedException {
        T message = messages.poll(10, TimeUnit.SECONDS);
        if (message == null) {
            throw new IllegalStateException("no message came");
        }
        return message;
    }
}
