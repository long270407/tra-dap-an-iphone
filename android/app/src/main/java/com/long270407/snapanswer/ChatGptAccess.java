package com.long270407.snapanswer;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

final class ChatGptAccess {
    record Profile(String client, String subject, String email, String idToken, String access, String refresh,
                   String scopes, long expiresAt, boolean welcomed) {
        boolean enabled() {
            if (access.isEmpty()) return false;
            for (String scope : scopes.split("\\s+")) {
                if (ChatGptOAuth.PLAN_SCOPE.equals(scope)) return true;
            }
            return false;
        }

        String label() { return email.isEmpty() ? "Tài khoản ChatGPT" : email; }

        Profile disconnected() {
            return new Profile(client, subject, email, "", "", "", "", 0, welcomed);
        }

        JSONObject json() throws Exception {
            return new JSONObject().put("client", client).put("subject", subject).put("email", email)
                    .put("id_token", idToken).put("access", access).put("refresh", refresh)
                    .put("scope", scopes).put("expires_at", expiresAt).put("welcomed", welcomed);
        }

        static Profile fromJson(JSONObject row) {
            return new Profile(row.optString("client"), row.optString("subject"), row.optString("email"),
                    row.optString("id_token"), row.optString("access"), row.optString("refresh"),
                    row.optString("scope"), row.optLong("expires_at"), row.optBoolean("welcomed"));
        }
    }

    private record Session(List<Profile> profiles, String activeClient) {}

    private final EncryptedValue storage;
    private final SharedPreferences preferences;
    private final Map<String, String> modelByClient = new HashMap<>();
    private volatile Session session;

    ChatGptAccess(Context context) {
        storage = new EncryptedValue(context, "chatgpt-session", "snapanswer-chatgpt-session");
        preferences = context.getSharedPreferences("chatgpt", Context.MODE_PRIVATE);
        session = restore();
    }

    private Session restore() {
        try {
            String data = storage.load();
            if (!data.isEmpty()) {
                JSONObject object = new JSONObject(data);
                JSONArray saved = object.getJSONArray("profiles");
                List<Profile> profiles = new ArrayList<>();
                for (int index = 0; index < saved.length(); index++) profiles.add(Profile.fromJson(saved.getJSONObject(index)));
                return new Session(Collections.unmodifiableList(profiles), object.optString("active"));
            }
        } catch (Exception exception) {
            // Android Keystore can discard credentials after a device reset or transfer.
        }
        return new Session(Collections.emptyList(), "");
    }

    List<Profile> profiles() { return session.profiles(); }

    Profile active() {
        Session current = session;
        for (Profile profile : current.profiles()) {
            if (profile.client().equals(current.activeClient())) return profile;
        }
        return null;
    }

    boolean preferred() { return preferences.getBoolean("prefer-chatgpt", false); }

    void preferChatGpt(boolean enabled) {
        preferences.edit().putBoolean("prefer-chatgpt", enabled).apply();
    }

    String hostId() throws AnswerClient.RequestError {
        String host = preferences.getString("host", "");
        if (!host.isEmpty()) return host;
        host = "urn:uuid:" + UUID.randomUUID();
        if (!preferences.edit().putString("host", host).commit()) {
            throw new AnswerClient.RequestError("Không lưu được thông tin thiết bị để kết nối ChatGPT.");
        }
        return host;
    }

    synchronized boolean register(ChatGptOAuth.Authorization result) throws Exception {
        Profile previous = null;
        for (Profile profile : session.profiles()) {
            if (profile.client().equals(result.clientId())) previous = profile;
        }
        JSONObject tokens = result.tokens();
        JSONObject identity = result.identity();
        Profile profile = new Profile(result.clientId(), identity.getString("sub"), identity.optString("email"),
                tokens.getString("id_token"), tokens.optString("access_token"), tokens.optString("refresh_token"),
                tokens.optString("scope"), expiry(tokens), previous != null && previous.welcomed());
        boolean firstUse = profile.enabled() && !profile.welcomed();
        if (firstUse) {
            profile = new Profile(profile.client(), profile.subject(), profile.email(), profile.idToken(),
                    profile.access(), profile.refresh(), profile.scopes(), profile.expiresAt(), true);
        }
        update(profile, profile.client());
        modelByClient.remove(profile.client());
        if (profile.enabled()) preferChatGpt(true);
        return firstUse;
    }

    synchronized void activate(Profile selected) throws Exception {
        for (Profile profile : session.profiles()) {
            if (profile.client().equals(selected.client()) && profile.enabled()) {
                update(profile, profile.client());
                preferChatGpt(true);
                return;
            }
        }
        throw new AnswerClient.RequestError("Hãy đăng nhập lại để bật tra tự động cho tài khoản này.");
    }

    synchronized boolean signOut() throws Exception {
        Profile profile = active();
        if (profile == null) return true;
        boolean revoked = true;
        if (!profile.refresh().isEmpty()) {
            try {
                ChatGptApi.revoke(profile.client(), profile.refresh());
            } catch (Exception exception) {
                revoked = false;
            }
        }
        update(profile.disconnected(), profile.client());
        modelByClient.remove(profile.client());
        return revoked;
    }

    synchronized String lookup(String text, String expectedClient) throws Exception {
        Profile profile = active();
        if (profile == null || !profile.enabled() || !profile.client().equals(expectedClient) || !preferred()) {
            throw new AnswerClient.RequestError("Hãy kết nối và cấp quyền dùng gói ChatGPT trong SnapAnswer.");
        }
        if (profile.expiresAt() <= System.currentTimeMillis() + 30_000) profile = refresh(profile);
        try {
            String model = modelByClient.get(profile.client());
            if (model == null) {
                model = ChatGptApi.findModel(profile.access());
                modelByClient.put(profile.client(), model);
            }
            return ChatGptApi.lookup(profile.access(), model, text);
        } catch (ChatGptApi.ResponseError error) {
            if (error.status == 400 || error.status == 404) modelByClient.remove(profile.client());
            throw error;
        }
    }

    private Profile refresh(Profile profile) throws Exception {
        if (profile.refresh().isEmpty()) throw new AnswerClient.RequestError("Phiên ChatGPT đã hết hạn. Hãy kết nối lại.");
        try {
            JSONObject tokens = ChatGptApi.token("grant_type", "refresh_token", "client_id", profile.client(),
                    "refresh_token", profile.refresh(), "resource", ChatGptApi.RESOURCE);
            Profile next = new Profile(profile.client(), profile.subject(), profile.email(), profile.idToken(),
                    tokens.getString("access_token"), tokens.getString("refresh_token"),
                    tokens.optString("scope", profile.scopes()), expiry(tokens), profile.welcomed());
            update(next, profile.client());
            if (!next.enabled()) throw new AnswerClient.RequestError("Quyền dùng gói ChatGPT đã thay đổi. Hãy kết nối lại.");
            return next;
        } catch (ChatGptApi.ResponseError error) {
            if (error.code.equals("invalid_grant") || error.code.equals("invalid_refresh_token")
                    || error.code.equals("token_expired") || error.code.startsWith("refresh_token_")) {
                update(profile.disconnected(), profile.client());
                throw new AnswerClient.RequestError("Phiên ChatGPT đã hết hạn. Hãy kết nối lại.");
            }
            throw error;
        }
    }

    private void update(Profile profile, String activeClient) throws Exception {
        List<Profile> profiles = new ArrayList<>(session.profiles());
        int index = 0;
        while (index < profiles.size() && !profiles.get(index).client().equals(profile.client())) index++;
        if (index == profiles.size()) profiles.add(profile);
        else profiles.set(index, profile);
        JSONArray records = new JSONArray();
        for (Profile row : profiles) records.put(row.json());
        storage.save(new JSONObject().put("profiles", records).put("active", activeClient).toString());
        session = new Session(Collections.unmodifiableList(profiles), activeClient);
    }

    private static long expiry(JSONObject tokens) {
        return System.currentTimeMillis() + Math.max(0, Math.min(86_400, tokens.optLong("expires_in", 0))) * 1_000L;
    }
}
