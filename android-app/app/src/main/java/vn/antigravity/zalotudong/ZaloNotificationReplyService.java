package vn.antigravity.zalotudong;

import android.app.Notification;
import android.app.RemoteInput;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import java.util.HashMap;
import java.util.Map;

public class ZaloNotificationReplyService extends NotificationListenerService {
    private static final String ZALO_PKG = "com.zing.zalo";
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Map<String, Runnable> pendingTasks = new HashMap<>();
    private final Map<String, String> lastRepliedSignature = new HashMap<>();

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        if (sbn == null || !ZALO_PKG.equals(sbn.getPackageName())) return;
        if (!ZaloPrefs.isAutoEnabled(this)) return;

        Notification notif = sbn.getNotification();
        if (notif == null || (notif.flags & Notification.FLAG_GROUP_SUMMARY) != 0) return;

        Bundle extras = notif.extras;
        if (extras == null) return;

        CharSequence titleCs = extras.getCharSequence(Notification.EXTRA_TITLE);
        CharSequence textCs = extras.getCharSequence(Notification.EXTRA_TEXT);
        CharSequence convTitleCs = extras.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE);
        if (titleCs == null || textCs == null) return;

        final String title = titleCs.toString().trim();
        final String text = textCs.toString().trim();
        if (title.isEmpty() || text.isEmpty()) return;

        final String activePhone = ZaloPrefs.getActivePhone(this);
        final String ownerName = ZaloPrefs.getOwnerName(this, activePhone);
        final String lowerTitle = title.toLowerCase();

        // Bỏ qua tin của chính mình hoặc danh sách ngoại lệ
        if (lowerTitle.equals("bạn") || lowerTitle.equals("nhựa vàng")
                || lowerTitle.equals("cloud của tôi") || lowerTitle.equals("my documents")
                || lowerTitle.equals("zalo") || lowerTitle.equals("zalo oa")
                || lowerTitle.equals("zalopay") || lowerTitle.equals(ownerName.toLowerCase())) {
            return;
        }
        if (text.toLowerCase().startsWith("bạn:")) return;

        final String msg11 = ZaloPrefs.getMsg11(this, activePhone);
        final String msgGroup = ZaloPrefs.getMsgGroup(this, activePhone);
        if (text.equals(msg11) || text.equals(msgGroup)) return;

        boolean isGroup = extras.getBoolean(Notification.EXTRA_IS_GROUP_CONVERSATION, false)
                || (convTitleCs != null && convTitleCs.length() > 0);
        final String groupName = convTitleCs != null ? convTitleCs.toString().trim() : title;

        if (isGroup) {
            String lowerText = text.toLowerCase();
            String lowerOwner = ownerName.toLowerCase().trim();
            boolean hasAtTag = (!lowerOwner.isEmpty() && lowerText.contains("@" + lowerOwner))
                    || lowerText.contains("nhắc đến bạn")
                    || lowerText.contains("bạn được nhắc tên");
            if (!hasAtTag) return;
        }

        final Notification.Action replyAction = findReplyAction(notif);
        if (replyAction == null) return;

        final String key = sbn.getKey();
        final String sig = key + "|" + text;
        if (sig.equals(lastRepliedSignature.get(key))) return;

        Runnable existing = pendingTasks.remove(key);
        if (existing != null) {
            handler.removeCallbacks(existing);
        }

        final boolean finalIsGroup = isGroup;
        int waitSec = ZaloPrefs.getWaitSec(this, activePhone);

        Runnable task = new Runnable() {
            @Override
            public void run() {
                pendingTasks.remove(key);
                if (!ZaloPrefs.isAutoEnabled(ZaloNotificationReplyService.this)) return;

                String replyText = finalIsGroup ? msgGroup : msg11;
                boolean sent = sendInlineReply(replyAction, replyText);
                if (sent) {
                    lastRepliedSignature.put(key, sig);
                    String note = finalIsGroup ? ("Nhóm: " + groupName + " - Tag @" + ownerName) : "Nhắn riêng 1-1";
                    ZaloPrefs.appendLead(ZaloNotificationReplyService.this, activePhone, title, text, note);
                }
            }
        };

        pendingTasks.put(key, task);
        handler.postDelayed(task, waitSec * 1000L);
    }

    @Override
    public void onNotificationRemoved(StatusBarNotification sbn) {
        if (sbn == null) return;
        String key = sbn.getKey();
        Runnable task = pendingTasks.remove(key);
        if (task != null) {
            // Chủ tài khoản đã mở xem / trả lời trên điện thoại trước 30 giây -> Hủy tự gửi
            handler.removeCallbacks(task);
        }
        lastRepliedSignature.remove(key);
    }

    private Notification.Action findReplyAction(Notification notif) {
        if (notif.actions == null) return null;
        for (Notification.Action act : notif.actions) {
            RemoteInput[] inputs = act.getRemoteInputs();
            if (inputs != null && inputs.length > 0 && act.actionIntent != null) {
                return act;
            }
        }
        return null;
    }

    private boolean sendInlineReply(Notification.Action action, String message) {
        try {
            RemoteInput[] remoteInputs = action.getRemoteInputs();
            if (remoteInputs == null || remoteInputs.length == 0) return false;
            Intent intent = new Intent();
            Bundle bundle = new Bundle();
            for (RemoteInput ri : remoteInputs) {
                bundle.putCharSequence(ri.getResultKey(), message);
            }
            RemoteInput.addResultsToIntent(remoteInputs, intent, bundle);
            action.actionIntent.send(this, 0, intent);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
