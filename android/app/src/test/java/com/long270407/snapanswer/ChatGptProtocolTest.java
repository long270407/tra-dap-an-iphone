package com.long270407.snapanswer;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.BeforeClass;
import org.junit.Test;

import java.io.BufferedReader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Signature;
import java.security.interfaces.RSAPublicKey;
import java.util.Base64;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public final class ChatGptProtocolTest {
    private static final Base64.Encoder URL64 = Base64.getUrlEncoder().withoutPadding();
    private static KeyPair keyPair;
    private static JSONObject keys;

    @BeforeClass public static void prepareSigningKey() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        keyPair = generator.generateKeyPair();
        RSAPublicKey publicKey = (RSAPublicKey) keyPair.getPublic();
        JSONObject key = new JSONObject().put("kid", "fixture").put("kty", "RSA")
                .put("n", URL64.encodeToString(publicKey.getModulus().toByteArray()))
                .put("e", URL64.encodeToString(publicKey.getPublicExponent().toByteArray()));
        keys = new JSONObject().put("keys", new JSONArray().put(key));
    }

    @Test public void verifiesSignedIdentityAndRejectsAnotherClientOrNonce() throws Exception {
        String token = signedIdentity(System.currentTimeMillis() / 1_000L + 60);
        assertEquals("example-subject", ChatGptOAuth.verifyIdentity(token, "oaiapp_fixture", "nonce-fixture", keys).getString("sub"));
        assertThrows(ChatGptApi.RequestError.class,
                () -> ChatGptOAuth.verifyIdentity(token, "oaiapp_wrong", "nonce-fixture", keys));
        assertThrows(ChatGptApi.RequestError.class,
                () -> ChatGptOAuth.verifyIdentity(token, "oaiapp_fixture", "wrong", keys));
    }

    @Test public void rejectsExpiredOrTamperedIdentity() throws Exception {
        String expired = signedIdentity(System.currentTimeMillis() / 1_000L - 10);
        assertThrows(ChatGptApi.RequestError.class,
                () -> ChatGptOAuth.verifyIdentity(expired, "oaiapp_fixture", "nonce-fixture", keys));
        String token = signedIdentity(System.currentTimeMillis() / 1_000L + 60);
        String[] pieces = token.split("\\.");
        JSONObject claims = new JSONObject(new String(Base64.getUrlDecoder().decode(pieces[1]), StandardCharsets.UTF_8));
        claims.put("email", "attacker@example.com");
        String tampered = pieces[0] + "." + encode(claims) + "." + pieces[2];
        assertThrows(ChatGptApi.RequestError.class,
                () -> ChatGptOAuth.verifyIdentity(tampered, "oaiapp_fixture", "nonce-fixture", keys));
    }

    @Test public void acceptsOnlyCompletedAnswerStreams() throws Exception {
        String first = event("{\"type\":\"response.output_text.delta\",\"delta\":\"1. B\"}");
        String second = event("{\"type\":\"response.output_text.delta\",\"delta\":\" – 256\"}");
        String completed = event("{\"type\":\"response.completed\"}");
        assertEquals("1. B – 256", ChatGptApi.readAnswer(reader(first + second + completed)));
        assertThrows(ChatGptApi.RequestError.class, () -> ChatGptApi.readAnswer(reader(first + second)));
        var error = assertThrows(ChatGptApi.ResponseError.class, () -> ChatGptApi.readAnswer(reader(first + event(
                "{\"type\":\"response.failed\",\"response\":{\"error\":{\"code\":\"subscription_sharing_usage_limit_exceeded\"}}}"))));
        assertEquals("subscription_sharing_usage_limit_exceeded", error.code);
    }

    @Test public void readsFinalAnswerWhenThereAreNoTextDeltas() throws Exception {
        String completed = event("{\"type\":\"response.completed\",\"response\":{\"output\":["
                + "{\"type\":\"message\",\"role\":\"assistant\",\"content\":["
                + "{\"type\":\"output_text\",\"text\":\"1. B\"}]}]}}");
        assertEquals("1. B", ChatGptApi.readAnswer(reader(completed)));
        assertThrows(ChatGptApi.RequestError.class, () -> ChatGptApi.readAnswer(reader(
                event("{\"type\":\"response.completed\",\"response\":{\"output\":[]}}"))));
    }

    private static String signedIdentity(long expiry) throws Exception {
        JSONObject header = new JSONObject().put("alg", "RS256").put("kid", "fixture");
        JSONObject claims = new JSONObject().put("iss", ChatGptApi.ISSUER).put("aud", "oaiapp_fixture")
                .put("sub", "example-subject").put("nonce", "nonce-fixture").put("exp", expiry);
        String parts = encode(header) + "." + encode(claims);
        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initSign(keyPair.getPrivate());
        signature.update(parts.getBytes(StandardCharsets.US_ASCII));
        return parts + "." + URL64.encodeToString(signature.sign());
    }

    private static String encode(JSONObject value) {
        return URL64.encodeToString(value.toString().getBytes(StandardCharsets.UTF_8));
    }

    private static String event(String data) { return "data: " + data + "\n\n"; }

    private static BufferedReader reader(String text) { return new BufferedReader(new StringReader(text)); }
}
