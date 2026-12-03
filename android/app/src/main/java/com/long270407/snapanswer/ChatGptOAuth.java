package com.long270407.snapanswer;

import android.net.Uri;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigInteger;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.Signature;
import java.security.spec.RSAPublicKeySpec;
import java.util.Base64;
import java.util.concurrent.TimeUnit;

final class ChatGptOAuth implements AutoCloseable {
    static final String PLAN_SCOPE = "chatgpt.tokens.use.direct";
    private static final String SCOPES = "openid profile email offline_access resource.invoke " + PLAN_SCOPE;
    private static final String DYNAMIC = "dynamic_agent_client";
    private static final String CALLBACK_PATH = "/auth/callback";
    private static final Base64.Encoder BASE64_URL = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder BASE64_DECODER = Base64.getUrlDecoder();
    private static final SecureRandom RANDOM = new SecureRandom();

    record Authorization(String clientId, JSONObject identity, JSONObject tokens) {}
    private record Callback(String code, String clientId) {}

    private final String state = random();
    private final String nonce = random();
    private final String verifier = random();
    private final ServerSocket listener;
    private final String redirect;
    private final Uri authorizationUrl;
    private final String existingClient;
    private final String existingSubject;

    ChatGptOAuth(String host, String clientId, String subject, boolean renewConsent) throws Exception {
        existingClient = clientId;
        existingSubject = subject;
        String challenge = BASE64_URL.encodeToString(MessageDigest.getInstance("SHA-256")
                .digest(verifier.getBytes(StandardCharsets.US_ASCII)));
        listener = new ServerSocket();
        try {
            listener.bind(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), 0));
            listener.setSoTimeout(1_000);
        } catch (Exception exception) {
            close();
            throw exception;
        }
        redirect = "http://127.0.0.1:" + listener.getLocalPort() + CALLBACK_PATH;
        Uri.Builder builder = Uri.parse(ChatGptApi.ISSUER + "/api/accounts/authorize").buildUpon()
                .appendQueryParameter("client_id", clientId.isEmpty() ? DYNAMIC : clientId)
                .appendQueryParameter("ext_agent_host_id", host)
                .appendQueryParameter("redirect_uri", redirect)
                .appendQueryParameter("response_type", "code")
                .appendQueryParameter("scope", SCOPES)
                .appendQueryParameter("resource", ChatGptApi.RESOURCE)
                .appendQueryParameter("state", state)
                .appendQueryParameter("nonce", nonce)
                .appendQueryParameter("code_challenge_method", "S256")
                .appendQueryParameter("code_challenge", challenge);
        if (clientId.isEmpty()) builder.appendQueryParameter("agent_name_hint", "SnapAnswer");
        if (renewConsent) builder.appendQueryParameter("prompt", "consent");
        authorizationUrl = builder.build();
    }

    Uri authorizationUrl() { return authorizationUrl; }

    Authorization await() throws Exception {
        Callback callback;
        try {
            callback = waitForCallback();
        } finally {
            close();
        }
        JSONObject tokens = ChatGptApi.token("grant_type", "authorization_code", "client_id", callback.clientId(),
                "code", callback.code(), "code_verifier", verifier, "redirect_uri", redirect,
                "resource", ChatGptApi.RESOURCE);
        JSONObject identity = verifyIdentity(tokens.getString("id_token"), callback.clientId(), nonce, ChatGptApi.keys());
        if (!existingSubject.isEmpty() && !existingSubject.equals(identity.getString("sub"))) {
            throw new AnswerClient.RequestError("Bạn đã chọn tài khoản khác. Hãy chọn Thêm tài khoản để kết nối tài khoản đó.");
        }
        return new Authorization(callback.clientId(), identity, tokens);
    }

    private Callback waitForCallback() throws Exception {
        long deadline = System.nanoTime() + TimeUnit.MINUTES.toNanos(3);
        while (System.nanoTime() < deadline) {
            try (Socket browser = listener.accept()) {
                browser.setSoTimeout(500);
                Uri request = readCallback(browser.getInputStream());
                if (request == null || !same(state, request.getQueryParameter("state"))) {
                    respond(browser, 400, "Liên kết không khớp yêu cầu đăng nhập SnapAnswer.");
                    continue;
                }
                if (request.getQueryParameter("error") != null) {
                    respond(browser, 200, "Chưa cấp quyền. Bạn có thể quay lại SnapAnswer.");
                    throw new AnswerClient.RequestError("Chưa cấp quyền ChatGPT. Bạn có thể vào Kết nối ChatGPT để thử lại.");
                }

                String code = request.getQueryParameter("code");
                String issued = request.getQueryParameter("client_id");
                String client = existingClient.isEmpty() ? issued : existingClient;
                if (code == null || code.isEmpty() || client == null || !client.matches("[A-Za-z0-9_-]{4,160}")
                        || DYNAMIC.equals(client) || (issued != null && !issued.equals(client))) {
                    respond(browser, 400, "Phản hồi đăng nhập chưa đầy đủ. Hãy quay lại SnapAnswer.");
                    throw new AnswerClient.RequestError("ChatGPT trả về thông tin đăng nhập chưa đầy đủ.");
                }
                respond(browser, 200, "Đã nhận xác nhận từ ChatGPT. Quay lại SnapAnswer để xem kết quả kết nối.");
                return new Callback(code, client);
            } catch (SocketTimeoutException exception) {
                // Chờ trình duyệt trả về trong giới hạn thời gian ở trên.
            }
        }
        throw new AnswerClient.RequestError("Đã hết thời gian kết nối. Hãy mở Kết nối ChatGPT và thử lại.");
    }

    private static Uri readCallback(InputStream input) throws IOException {
        // Chỉ đọc dòng yêu cầu và không lưu mã OAuth vào lịch sử của ứng dụng.
        byte[] header = new byte[16_384];
        int endOfLine = -1;
        int endOfHeader = 0;
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
        while (endOfHeader < header.length && System.nanoTime() < deadline) {
            int count = input.read(header, endOfHeader, header.length - endOfHeader);
            if (count <= 0) return null;
            int start = Math.max(0, endOfHeader - 3);
            endOfHeader += count;
            for (int index = start; index < endOfHeader; index++) {
                if (header[index] == '\n' && endOfLine == -1) endOfLine = index;
                if (index >= 3 && header[index - 3] == '\r' && header[index - 2] == '\n'
                        && header[index - 1] == '\r' && header[index] == '\n') {
                    return parseCallback(new String(header, 0, endOfLine, StandardCharsets.US_ASCII));
                }
            }
        }
        return null;
    }

    private static Uri parseCallback(String line) {
        String[] parts = line.trim().split(" ", 3);
        if (parts.length != 3 || !"GET".equals(parts[0]) || !parts[1].startsWith(CALLBACK_PATH + "?")) return null;
        Uri uri = Uri.parse(parts[1]);
        return CALLBACK_PATH.equals(uri.getPath()) ? uri : null;
    }

    private static void respond(Socket browser, int code, String message) throws IOException {
        byte[] body = message.getBytes(StandardCharsets.UTF_8);
        String header = "HTTP/1.1 " + code + (code == 200 ? " OK" : " Bad Request")
                + "\r\nContent-Type: text/plain; charset=UTF-8\r\nContent-Length: " + body.length
                + "\r\nCache-Control: no-store\r\nReferrer-Policy: no-referrer\r\nConnection: close\r\n\r\n";
        var output = browser.getOutputStream();
        output.write(header.getBytes(StandardCharsets.US_ASCII));
        output.write(body);
        output.flush();
    }

    static JSONObject verifyIdentity(String jwt, String client, String expectedNonce, JSONObject keys) throws Exception {
        String[] parts = jwt.split("\\.", -1);
        if (parts.length != 3 || jwt.length() > 32_768) throw invalidIdentity();
        JSONObject header = jsonPart(parts[0]);
        if (!"RS256".equals(header.optString("alg"))) throw invalidIdentity();
        String kid = header.getString("kid");
        if (kid.isEmpty()) throw invalidIdentity();
        JSONArray candidates = keys.getJSONArray("keys");
        boolean valid = false;
        for (int index = 0; index < candidates.length(); index++) {
            JSONObject key = candidates.getJSONObject(index);
            if (!kid.equals(key.optString("kid")) || !"RSA".equals(key.optString("kty"))
                    || !"RS256".equals(key.optString("alg", "RS256")) || !"sig".equals(key.optString("use", "sig"))) continue;
            BigInteger n = new BigInteger(1, BASE64_DECODER.decode(key.getString("n")));
            BigInteger e = new BigInteger(1, BASE64_DECODER.decode(key.getString("e")));
            if (n.bitLength() < 2_048) throw invalidIdentity();
            Signature signature = Signature.getInstance("SHA256withRSA");
            signature.initVerify(KeyFactory.getInstance("RSA").generatePublic(new RSAPublicKeySpec(n, e)));
            signature.update((parts[0] + "." + parts[1]).getBytes(StandardCharsets.US_ASCII));
            valid = signature.verify(BASE64_DECODER.decode(parts[2]));
            break;
        }
        JSONObject payload = jsonPart(parts[1]);
        long now = System.currentTimeMillis() / 1_000L;
        JSONArray audience = payload.optJSONArray("aud");
        boolean intended = client.equals(payload.optString("aud"));
        if (audience != null) {
            for (int index = 0; index < audience.length(); index++) {
                intended |= client.equals(audience.optString(index));
            }
            if (audience.length() > 1) intended &= client.equals(payload.optString("azp"));
        }
        if (!valid || !intended || !ChatGptApi.ISSUER.equals(payload.optString("iss"))
                || payload.getLong("exp") <= now || payload.optLong("nbf", 0) > now + 60
                || payload.optString("sub").isEmpty() || !same(expectedNonce, payload.optString("nonce"))) {
            throw invalidIdentity();
        }
        return payload;
    }

    private static JSONObject jsonPart(String encoded) throws Exception {
        return new JSONObject(new String(BASE64_DECODER.decode(encoded), StandardCharsets.UTF_8));
    }

    private static AnswerClient.RequestError invalidIdentity() {
        return new AnswerClient.RequestError("Không xác minh được đăng nhập ChatGPT. Hãy bắt đầu lại từ SnapAnswer.");
    }

    private static String random() {
        byte[] entropy = new byte[32];
        RANDOM.nextBytes(entropy);
        return BASE64_URL.encodeToString(entropy);
    }

    private static boolean same(String expected, String actual) {
        return actual != null && MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                actual.getBytes(StandardCharsets.UTF_8));
    }

    @Override public void close() {
        try {
            listener.close();
        } catch (IOException ignored) { }
    }
}
