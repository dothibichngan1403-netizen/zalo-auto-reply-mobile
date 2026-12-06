package vn.antigravity.zalotudong;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ZaloPrefs {
    private static final String PREF_NAME = "zalo_tu_dong_prefs";
    public static final String DEFAULT_PHONE = "0902652225";
    public static final String DEFAULT_OWNER = "Ngân Đỗ Jenifer";
    public static final String DEFAULT_MSG_11 = "Dạ chào anh/chị, hiện mình đang bận một chút nên chưa kịp phản hồi ngay. Anh/chị vui lòng để lại lời nhắn, khi trở lại mình sẽ phản hồi nhé!";
    public static final String DEFAULT_MSG_GROUP = "Dạ chào anh/chị, hiện mình đang bận một chút nên chưa kịp phản hồi ngay. Anh/chị vui lòng để lại lời nhắn hoặc nhắn riêng với mình, khi trở lại mình sẽ phản hồi nhé!";

    private static final Pattern VN_PHONE = Pattern.compile("(?<!\\d)(?:\\+?84|0)[\\s.\\-]*(?:3|5|7|8|9)(?:[\\s.\\-]*\\d){8}(?!\\d)");

    public static SharedPreferences sp(Context ctx) {
        return ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static boolean isFirstRun(Context ctx) {
        return !sp(ctx).getBoolean("initialized_once", false);
    }

    public static String getActivePhone(Context ctx) {
        return sp(ctx).getString("active_phone", DEFAULT_PHONE);
    }

    public static void setActivePhone(Context ctx, String phone, String ownerName) {
        String cleanPhone = phone.replaceAll("\\D", "");
        if (cleanPhone.isEmpty()) cleanPhone = DEFAULT_PHONE;
        SharedPreferences prefs = sp(ctx);
        SharedPreferences.Editor ed = prefs.edit();
        ed.putString("active_phone", cleanPhone);
        ed.putBoolean("initialized_once", true);
        if (ownerName != null && !ownerName.trim().isEmpty()) {
            ed.putString("owner_" + cleanPhone, ownerName.trim());
        } else if (!prefs.contains("owner_" + cleanPhone)) {
            ed.putString("owner_" + cleanPhone, cleanPhone.equals(DEFAULT_PHONE) ? DEFAULT_OWNER : "Chính chủ Zalo");
        }
        List<String> list = getSavedPhones(ctx);
        if (!list.contains(cleanPhone)) {
            list.add(cleanPhone);
            JSONArray arr = new JSONArray(list);
            ed.putString("saved_phones_json", arr.toString());
        }
        ed.apply();
    }

    public static List<String> getSavedPhones(Context ctx) {
        List<String> out = new ArrayList<>();
        out.add(DEFAULT_PHONE);
        try {
            JSONArray arr = new JSONArray(sp(ctx).getString("saved_phones_json", "[]"));
            for (int i = 0; i < arr.length(); i++) {
                String p = arr.optString(i, "");
                if (!p.isEmpty() && !out.contains(p)) out.add(p);
            }
        } catch (Exception ignored) {}
        return out;
    }

    public static boolean isAutoEnabled(Context ctx) {
        return sp(ctx).getBoolean("auto_enabled", true);
    }

    public static void setAutoEnabled(Context ctx, boolean val) {
        sp(ctx).edit().putBoolean("auto_enabled", val).apply();
    }

    public static String getOwnerName(Context ctx, String phone) {
        return sp(ctx).getString("owner_" + phone, phone.equals(DEFAULT_PHONE) ? DEFAULT_OWNER : "Chính chủ Zalo");
    }

    public static int getWaitSec(Context ctx, String phone) {
        return sp(ctx).getInt("wait_" + phone, 30);
    }

    public static String getMsg11(Context ctx, String phone) {
        return sp(ctx).getString("msg11_" + phone, DEFAULT_MSG_11);
    }

    public static String getMsgGroup(Context ctx, String phone) {
        return sp(ctx).getString("msggrp_" + phone, DEFAULT_MSG_GROUP);
    }

    public static void saveConfigForPhone(Context ctx, String phone, String owner, int waitSec, String m11, String mGrp) {
        sp(ctx).edit()
                .putString("owner_" + phone, owner)
                .putInt("wait_" + phone, Math.max(5, waitSec))
                .putString("msg11_" + phone, m11)
                .putString("msggrp_" + phone, mGrp)
                .apply();
    }

    public static String extractPhones(String text) {
        if (text == null || text.isEmpty()) return "Chưa để lại SĐT";
        Matcher m = VN_PHONE.matcher(text);
        List<String> found = new ArrayList<>();
        while (m.find()) {
            String d = m.group().replaceAll("\\D", "");
            if (d.startsWith("84") && d.length() == 11) d = "0" + d.substring(2);
            if (d.length() == 10 && !found.contains(d)) found.add(d);
        }
        if (found.isEmpty()) return "Chưa để lại SĐT";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < found.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(found.get(i));
        }
        return sb.toString();
    }

    public static void appendLead(Context ctx, String activePhone, String sender, String message, String note) {
        try {
            String key = "leads_" + activePhone;
            JSONArray arr = new JSONArray(sp(ctx).getString(key, "[]"));
            JSONObject obj = new JSONObject();
            obj.put("time", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date()));
            obj.put("sender", sender);
            obj.put("phones", extractPhones(message));
            obj.put("message", message);
            obj.put("note", note);

            JSONArray next = new JSONArray();
            next.put(obj);
            for (int i = 0; i < Math.min(arr.length(), 99); i++) {
                next.put(arr.getJSONObject(i));
            }
            sp(ctx).edit().putString(key, next.toString()).apply();
        } catch (Exception ignored) {}
    }

    public static JSONArray getLeads(Context ctx, String activePhone) {
        try {
            return new JSONArray(sp(ctx).getString("leads_" + activePhone, "[]"));
        } catch (Exception e) {
            return new JSONArray();
        }
    }
}
