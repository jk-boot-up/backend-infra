package com.jk.explore.infra.minio;

import io.minio.BucketExistsArgs;
import io.minio.GetObjectArgs;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.ListObjectsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.SetBucketPolicyArgs;
import io.minio.SetObjectRetentionArgs;
import io.minio.errors.ErrorResponseException;
import io.minio.errors.MinioException;
import io.minio.messages.Retention;
import io.minio.messages.RetentionMode;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.testcontainers.containers.wait.strategy.Wait;

/** The archive of a small town, on the town's own computer. */
public final class TownArchive {

    static final String IMAGE = "pgsty/silo:RELEASE.2026-12-16T00-00-00Z";

    private final MinioClient archive;
    private final String address;
    private final Story story = new Story();

    private TownArchive(MinioClient archive, String address) {
        this.archive = archive;
        this.address = address;
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        String password = UUID.randomUUID().toString();
        try (var server = Servers.local(IMAGE, 256, 9000).withEnv("MINIO_ROOT_USER", "archivist").withEnv("MINIO_ROOT_PASSWORD", password)
                .withCommand("server", "/data").waitingFor(Wait.forHttp("/minio/health/live").forPort(9000))) {
            server.start();
            String address = "http://127.0.0.1:" + server.getMappedPort(9000);
            try (MinioClient client = MinioClient.builder().endpoint(address).credentials("archivist", password).build()) {
                TownArchive town = new TownArchive(client, address);
                town.century();
                return town.story.text();
            }
        }
    }

    private void century() throws Exception {
        story.moment("THE FIRST MAP");
        archive.makeBucket(MakeBucketArgs.builder().bucket("maps").build());
        put("maps", "1720/harbour.txt", "the harbour in 1720");
        put("maps", "1850/railway.txt", "the first railway");
        story.say("in the archive: " + list("maps"));
        story.say("1720/harbour.txt: " + read("maps", "1720/harbour.txt"));

        story.moment("MAPS FOR EVERYBODY");
        archive.makeBucket(MakeBucketArgs.builder().bucket("council").build());
        put("council", "minutes.txt", "not public yet");
        story.say("a citizen opens a map: " + Http.get(address + "/maps/1720/harbour.txt").statusCode());
        archive.setBucketPolicy(SetBucketPolicyArgs.builder().bucket("maps").config("""
                {"Version": "2012-10-17", "Statement": [{"Effect": "Allow", "Principal": {"AWS": ["*"]},
                 "Action": ["s3:GetObject"], "Resource": ["arn:aws:s3:::maps/*"]}]}
                """).build());
        story.say("the town makes the maps public, the citizen reads: " + Http.get(address + "/maps/1720/harbour.txt").body());
        story.say("the council's papers stay closed: " + Http.get(address + "/council/minutes.txt").statusCode());

        story.moment("PAPERS NOBODY CAN CHANGE");
        archive.makeBucket(MakeBucketArgs.builder().bucket("contracts").objectLock(true).build());
        String version = archive.putObject(PutObjectArgs.builder().bucket("contracts").object("bridge.txt")
                .data("the bridge belongs to the town".getBytes(StandardCharsets.UTF_8), 30).build()).versionId();
        archive.setObjectRetention(SetObjectRetentionArgs.builder().bucket("contracts").object("bridge.txt").versionId(version)
                .config(new Retention(RetentionMode.COMPLIANCE, ZonedDateTime.now().plusYears(10))).build());
        try {
            archive.removeObject(RemoveObjectArgs.builder().bucket("contracts").object("bridge.txt").versionId(version).build());
            story.say("the mayor removes the contract: GONE");
        } catch (ErrorResponseException e) {
            story.say("the mayor, with all rights, removes the contract: REFUSED, it is locked for ten years");
        }
        put("contracts", "bridge.txt", "the bridge belongs to me");
        story.say("somebody writes a new contract over it, the first one is still there: "
                + text(GetObjectArgs.builder().bucket("contracts").object("bridge.txt").versionId(version).build()));

        story.moment("THE SCHOOL BRINGS ITS DRAWINGS");
        String link = archive.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder().method(io.minio.Http.Method.PUT)
                .bucket("council").object("school/drawing.txt").expiry(10, TimeUnit.MINUTES).build());
        story.say("the school uses its link: " + Http.send("PUT", link, "our town, drawn by class 3").statusCode());
        story.say("it uses the same link for another name: " + Http.send("PUT", link.replace("drawing.txt", "prank.txt"), "ha ha").statusCode());
        story.say("in the archive: " + read("council", "school/drawing.txt"));

        story.moment("MOVING HOUSE");
        story.say("this program knows only an address, a name and a password, and the language of S3");
        story.say("the archive is where we left it: " + archive.bucketExists(BucketExistsArgs.builder().bucket("maps").build()));
    }

    private void put(String bucket, String name, String content) throws MinioException {
        byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
        archive.putObject(PutObjectArgs.builder().bucket(bucket).object(name).data(bytes, bytes.length).build());
    }

    private String read(String bucket, String name) throws MinioException, IOException {
        return text(GetObjectArgs.builder().bucket(bucket).object(name).build());
    }

    private String text(GetObjectArgs what) throws MinioException, IOException {
        try (InputStream in = archive.getObject(what)) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private List<String> list(String bucket) throws MinioException {
        List<String> names = new ArrayList<>();
        for (var item : archive.listObjects(ListObjectsArgs.builder().bucket(bucket).recursive(true).build())) {
            names.add(item.get().objectName());
        }
        return names;
    }
}
