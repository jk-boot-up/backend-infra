package com.jk.explore.infra.s3;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.testcontainers.containers.wait.strategy.Wait;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.BucketVersioningStatus;
import software.amazon.awssdk.services.s3.model.CommonPrefix;
import software.amazon.awssdk.services.s3.model.CompletedPart;
import software.amazon.awssdk.services.s3.model.ExpirationStatus;
import software.amazon.awssdk.services.s3.model.LifecycleRule;
import software.amazon.awssdk.services.s3.model.ObjectVersion;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.model.TransitionStorageClass;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

/** A wedding photographer who never loses a picture. */
public final class WeddingPhotos {

    static final String IMAGE = "motoserver/moto:5.2.7";
    private static final String BUCKET = "wedding-photos";
    private static final StaticCredentialsProvider MADE_UP =
            StaticCredentialsProvider.create(AwsBasicCredentials.create("story", "story"));

    private final S3Client s3;
    private final Story story = new Story();

    private WeddingPhotos(S3Client s3) {
        this.s3 = s3;
    }

    public static void main(String[] args) throws Exception {
        System.out.print(run());
    }

    public static String run() throws Exception {
        try (var server = Servers.local(IMAGE, 200, 5000).waitingFor(Wait.forHttp("/moto-api/").forPort(5000))) {
            server.start();
            URI address = URI.create("http://127.0.0.1:" + server.getMappedPort(5000));
            S3Configuration paths = S3Configuration.builder().pathStyleAccessEnabled(true).build();
            try (S3Client s3 = S3Client.builder().endpointOverride(address).region(Region.EU_NORTH_1).credentialsProvider(MADE_UP)
                    .serviceConfiguration(paths).httpClient(UrlConnectionHttpClient.create()).build();
                    S3Presigner links = S3Presigner.builder().endpointOverride(address).region(Region.EU_NORTH_1).credentialsProvider(MADE_UP)
                            .serviceConfiguration(paths).build()) {
                WeddingPhotos photos = new WeddingPhotos(s3);
                photos.season(links);
                return photos.story.text();
            }
        }
    }

    private void season(S3Presigner links) throws Exception {
        story.moment("HANDING IN THE PHOTOS");
        s3.createBucket(b -> b.bucket(BUCKET).createBucketConfiguration(c -> c.locationConstraint("eu-north-1")));
        s3.putBucketVersioning(b -> b.bucket(BUCKET).versioningConfiguration(v -> v.status(BucketVersioningStatus.ENABLED)));
        for (String name : List.of("mia-and-tom/rings.jpg", "mia-and-tom/dance.jpg", "eva-and-lars/cake.jpg")) {
            put(name, "photo of " + name);
        }
        story.say("weddings: " + s3.listObjectsV2(b -> b.bucket(BUCKET).delimiter("/")).commonPrefixes().stream().map(CommonPrefix::prefix).toList());
        story.say("Mia and Tom: " + s3.listObjectsV2(b -> b.bucket(BUCKET).prefix("mia-and-tom/")).contents().stream().map(o -> o.key()).toList());

        film();

        story.moment("DELETED BY MISTAKE");
        s3.deleteObject(b -> b.bucket(BUCKET).key("mia-and-tom/dance.jpg"));
        story.say("the dance is deleted, still there: " + exists("mia-and-tom/dance.jpg"));
        ObjectVersion kept = s3.listObjectVersions(b -> b.bucket(BUCKET).prefix("mia-and-tom/dance.jpg")).versions().getFirst();
        s3.copyObject(b -> b.sourceBucket(BUCKET).sourceKey(kept.key()).sourceVersionId(kept.versionId())
                .destinationBucket(BUCKET).destinationKey(kept.key()));
        story.say("the old version is brought back: " + read("mia-and-tom/dance.jpg"));

        story.moment("TWO ASSISTANTS, ONE NAME");
        story.say("the first saves group.jpg: " + putIfNew("mia-and-tom/group.jpg", "by the first"));
        story.say("the second saves group.jpg: " + putIfNew("mia-and-tom/group.jpg", "by the second"));
        story.say("group.jpg is " + read("mia-and-tom/group.jpg"));

        story.moment("A LINK FOR THE COUPLE");
        var link = links.presignGetObject(b -> b.signatureDuration(Duration.ofHours(1)).getObjectRequest(g -> g.bucket(BUCKET).key("mia-and-tom/rings.jpg")));
        story.say("the couple opens the link without an account: " + Http.get(link.url().toString()).body());
        story.say("the link says how long it works, in seconds: " + link.url().getQuery().replaceAll(".*X-Amz-Expires=(\\d+).*", "$1"));

        story.moment("OLD PHOTOS COST LESS");
        s3.putBucketLifecycleConfiguration(b -> b.bucket(BUCKET).lifecycleConfiguration(l -> l.rules(LifecycleRule.builder()
                .id("old weddings").status(ExpirationStatus.ENABLED).filter(f -> f.prefix(""))
                .transitions(t -> t.days(90).storageClass(TransitionStorageClass.GLACIER))
                .noncurrentVersionExpiration(n -> n.noncurrentDays(30)).build())));
        LifecycleRule rule = s3.getBucketLifecycleConfiguration(b -> b.bucket(BUCKET)).rules().getFirst();
        story.say("after " + rule.transitions().getFirst().days() + " days a photo moves to the cheap archive: " + rule.transitions().getFirst().storageClass());
        story.say("deleted and replaced photos are kept for " + rule.noncurrentVersionExpiration().noncurrentDays() + " days");
    }

    private void film() {
        story.moment("THE BIG FILM");
        int piece = 5 * 1024 * 1024;
        String film = "mia-and-tom/film.mp4";
        String upload = s3.createMultipartUpload(b -> b.bucket(BUCKET).key(film)).uploadId();
        List<CompletedPart> parts = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            int number = i;
            byte[] bytes = new byte[i == 3 ? 1024 : piece];
            java.util.Arrays.fill(bytes, (byte) ('0' + i));
            String tag = s3.uploadPart(b -> b.bucket(BUCKET).key(film).uploadId(upload).partNumber(number), RequestBody.fromBytes(bytes)).eTag();
            parts.add(CompletedPart.builder().partNumber(number).eTag(tag).build());
        }
        s3.completeMultipartUpload(b -> b.bucket(BUCKET).key(film).uploadId(upload).multipartUpload(m -> m.parts(parts)));
        story.say("sent in " + parts.size() + " pieces, if one fails only that one is sent again");
        story.say("size of the film in bytes: " + s3.headObject(b -> b.bucket(BUCKET).key(film)).contentLength());
        String middle = s3.getObjectAsBytes(b -> b.bucket(BUCKET).key(film).range("bytes=" + (piece - 3) + "-" + (piece + 2))).asUtf8String();
        story.say("only six bytes from the middle are read: " + middle);
    }

    private void put(String name, String content) {
        s3.putObject(b -> b.bucket(BUCKET).key(name), RequestBody.fromString(content));
    }

    private String putIfNew(String name, String content) {
        try {
            s3.putObject(b -> b.bucket(BUCKET).key(name).ifNoneMatch("*"), RequestBody.fromString(content));
            return "SAVED";
        } catch (S3Exception e) {
            if (e.statusCode() != 412) {
                throw e;
            }
            return "REFUSED, there is one already";
        }
    }

    private String read(String name) {
        return s3.getObjectAsBytes(b -> b.bucket(BUCKET).key(name)).asString(StandardCharsets.UTF_8);
    }

    private boolean exists(String name) {
        try {
            s3.headObject(b -> b.bucket(BUCKET).key(name));
            return true;
        } catch (S3Exception e) {
            if (e.statusCode() != 404) {
                throw e;
            }
            return false;
        }
    }
}
