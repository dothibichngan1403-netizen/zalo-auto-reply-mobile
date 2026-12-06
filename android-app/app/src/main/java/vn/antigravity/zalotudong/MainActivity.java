package vn.antigravity.zalotudong;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.List;

public class MainActivity extends Activity {
    private TextView tvPhone;
    private TextView tvOwnerBanner;
    private Button btnPerm;
    private Button btnToggle;
    private EditText etOwner;
    private EditText etWait;
    private EditText etMsg11;
    private EditText etMsgGrp;
    private LinearLayout leadsContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildUI();
        if (ZaloPrefs.isFirstRun(this)) {
            showChangePhoneDialog(true);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshUI();
    }

    private int dp(int v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }

    private GradientDrawable roundedBg(int color, int radiusDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(color);
        gd.setCornerRadius(dp(radiusDp));
        return gd;
    }

    private void buildUI() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#F1F5F9"));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(root);

        // Header Banner
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setBackgroundColor(Color.parseColor("#0052CC"));
        header.setPadding(dp(20), dp(24), dp(20), dp(24));

        TextView title = new TextView(this);
        title.setText("📱 ZALO TỰ ĐỘNG ĐA SỐ");
        title.setTextColor(Color.WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 23);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        header.addView(title);

        TextView sub = new TextView(this);
        sub.setText("Số Zalo đang sử dụng trên máy:");
        sub.setTextColor(Color.parseColor("#DBEAFE"));
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        sub.setPadding(0, dp(10), 0, 0);
        header.addView(sub);

        tvPhone = new TextView(this);
        tvPhone.setTextColor(Color.parseColor("#FEF08A"));
        tvPhone.setTextSize(TypedValue.COMPLEX_UNIT_SP, 30);
        tvPhone.setTypeface(Typeface.DEFAULT_BOLD);
        header.addView(tvPhone);

        tvOwnerBanner = new TextView(this);
        tvOwnerBanner.setTextColor(Color.WHITE);
        tvOwnerBanner.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        tvOwnerBanner.setPadding(0, 0, 0, dp(12));
        header.addView(tvOwnerBanner);

        Button btnChangePhone = new Button(this);
        btnChangePhone.setText("🔄 ĐỔI SỐ ĐIỆN THOẠI ZALO");
        btnChangePhone.setAllCaps(false);
        btnChangePhone.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        btnChangePhone.setTypeface(Typeface.DEFAULT_BOLD);
        btnChangePhone.setTextColor(Color.parseColor("#1E1B4B"));
        btnChangePhone.setBackground(roundedBg(Color.parseColor("#FBBF24"), 14));
        btnChangePhone.setPadding(dp(14), dp(12), dp(14), dp(12));
        btnChangePhone.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showChangePhoneDialog(false);
            }
        });
        header.addView(btnChangePhone);
        root.addView(header);

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(16), dp(16), dp(16), dp(32));
        root.addView(body);

        // Card 1: Quyền & Bật/Tắt
        LinearLayout cardControl = makeCard();
        btnPerm = new Button(this);
        btnPerm.setAllCaps(false);
        btnPerm.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        btnPerm.setTypeface(Typeface.DEFAULT_BOLD);
        btnPerm.setTextColor(Color.WHITE);
        btnPerm.setPadding(dp(14), dp(14), dp(14), dp(14));
        btnPerm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));
            }
        });
        cardControl.addView(btnPerm);

        View spacer = new View(this);
        spacer.setMinimumHeight(dp(12));
        cardControl.addView(spacer);

        btnToggle = new Button(this);
        btnToggle.setAllCaps(false);
        btnToggle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        btnToggle.setTypeface(Typeface.DEFAULT_BOLD);
        btnToggle.setTextColor(Color.WHITE);
        btnToggle.setPadding(dp(14), dp(14), dp(14), dp(14));
        btnToggle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean next = !ZaloPrefs.isAutoEnabled(MainActivity.this);
                ZaloPrefs.setAutoEnabled(MainActivity.this, next);
                refreshUI();
                Toast.makeText(MainActivity.this, next ? "Đã BẬT trả lời tự động!" : "Đã TẠM DỪNG!", Toast.LENGTH_SHORT).show();
            }
        });
        cardControl.addView(btnToggle);
        body.addView(cardControl);

        // Card 2: Cấu hình
        LinearLayout cardCfg = makeCard();
        cardCfg.addView(makeLabel("👤 Tên Zalo chính chủ (để bắt Tag @ trong Nhóm):"));
        etOwner = makeInput(false);
        cardCfg.addView(etOwner);

        cardCfg.addView(makeLabel("⏱ Thời gian chờ tự trả lời (giây):"));
        etWait = makeInput(true);
        cardCfg.addView(etWait);

        cardCfg.addView(makeLabel("📩 Câu trả lời Cá nhân (1-1):"));
        etMsg11 = makeMultilineInput();
        cardCfg.addView(etMsg11);

        cardCfg.addView(makeLabel("👥 Câu trả lời Nhóm (khi được Tag @):"));
        etMsgGrp = makeMultilineInput();
        cardCfg.addView(etMsgGrp);

        Button btnSave = new Button(this);
        btnSave.setText("💾 LƯU CẤU HÌNH CHO SỐ NÀY");
        btnSave.setAllCaps(false);
        btnSave.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        btnSave.setTypeface(Typeface.DEFAULT_BOLD);
        btnSave.setTextColor(Color.WHITE);
        btnSave.setBackground(roundedBg(Color.parseColor("#0052CC"), 14));
        LinearLayout.LayoutParams lpSave = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lpSave.topMargin = dp(16);
        btnSave.setLayoutParams(lpSave);
        btnSave.setPadding(dp(14), dp(14), dp(14), dp(14));
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String phone = ZaloPrefs.getActivePhone(MainActivity.this);
                int w = 30;
                try { w = Integer.parseInt(etWait.getText().toString().trim()); } catch (Exception ignored) {}
                ZaloPrefs.saveConfigForPhone(
                        MainActivity.this,
                        phone,
                        etOwner.getText().toString().trim(),
                        w,
                        etMsg11.getText().toString().trim(),
                        etMsgGrp.getText().toString().trim()
                );
                refreshUI();
                Toast.makeText(MainActivity.this, "✅ Đã lưu cấu hình cho số " + phone, Toast.LENGTH_SHORT).show();
            }
        });
        cardCfg.addView(btnSave);
        body.addView(cardCfg);

        // Card 3: Danh sách SĐT khách hàng
        LinearLayout cardLeads = makeCard();
        cardLeads.addView(makeLabel("📊 Khách Hàng & SĐT Đã Ghi Nhận:"));

        Button btnShare = new Button(this);
        btnShare.setText("📤 XUẤT / CHIA SẺ BÁO CÁO EXCEL (.CSV)");
        btnShare.setAllCaps(false);
        btnShare.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        btnShare.setTypeface(Typeface.DEFAULT_BOLD);
        btnShare.setTextColor(Color.WHITE);
        btnShare.setBackground(roundedBg(Color.parseColor("#0D9488"), 12));
        btnShare.setPadding(dp(12), dp(12), dp(12), dp(12));
        btnShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareCsvReport();
            }
        });
        cardLeads.addView(btnShare);

        leadsContainer = new LinearLayout(this);
        leadsContainer.setOrientation(LinearLayout.VERTICAL);
        leadsContainer.setPadding(0, dp(12), 0, 0);
        cardLeads.addView(leadsContainer);
        body.addView(cardLeads);

        setContentView(scroll);
    }

    private LinearLayout makeCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(roundedBg(Color.WHITE, 18));
        card.setPadding(dp(18), dp(18), dp(18), dp(18));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(16);
        card.setLayoutParams(lp);
        return card;
    }

    private TextView makeLabel(String txt) {
        TextView tv = new TextView(this);
        tv.setText(txt);
        tv.setTextColor(Color.parseColor("#0F172A"));
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(0, dp(12), 0, dp(6));
        return tv;
    }

    private EditText makeInput(boolean number) {
        EditText et = new EditText(this);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        et.setBackground(roundedBg(Color.parseColor("#F8FAFC"), 12));
        et.setPadding(dp(14), dp(12), dp(14), dp(12));
        et.setInputType(number ? InputType.TYPE_CLASS_NUMBER : InputType.TYPE_CLASS_TEXT);
        return et;
    }

    private EditText makeMultilineInput() {
        EditText et = new EditText(this);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        et.setBackground(roundedBg(Color.parseColor("#F8FAFC"), 12));
        et.setPadding(dp(14), dp(12), dp(14), dp(12));
        et.setMinLines(3);
        et.setGravity(Gravity.TOP | Gravity.START);
        return et;
    }

    private boolean hasNotificationPermission() {
        String flat = Settings.Secure.getString(getContentResolver(), "enabled_notification_listeners");
        return flat != null && flat.contains(getPackageName());
    }

    private void refreshUI() {
        String phone = ZaloPrefs.getActivePhone(this);
        String owner = ZaloPrefs.getOwnerName(this, phone);
        tvPhone.setText(phone);
        tvOwnerBanner.setText("Tên chính chủ: " + owner);

        etOwner.setText(owner);
        etWait.setText(String.valueOf(ZaloPrefs.getWaitSec(this, phone)));
        etMsg11.setText(ZaloPrefs.getMsg11(this, phone));
        etMsgGrp.setText(ZaloPrefs.getMsgGroup(this, phone));

        if (hasNotificationPermission()) {
            btnPerm.setText("✅ ĐÃ CẤP QUYỀN THÔNG BÁO ZALO");
            btnPerm.setBackground(roundedBg(Color.parseColor("#059669"), 14));
        } else {
            btnPerm.setText("⚠️ BẤM ĐỂ BẬT QUYỀN THÔNG BÁO ZALO (1 LẦN)");
            btnPerm.setBackground(roundedBg(Color.parseColor("#D97706"), 14));
        }

        if (ZaloPrefs.isAutoEnabled(this)) {
            btnToggle.setText("🟢 ĐANG BẬT TRẢ LỜI TỰ ĐỘNG (Bấm để Tạm dừng)");
            btnToggle.setBackground(roundedBg(Color.parseColor("#10B981"), 14));
        } else {
            btnToggle.setText("⏸ ĐANG TẠM DỪNG (Bấm để Bật lại)");
            btnToggle.setBackground(roundedBg(Color.parseColor("#64748B"), 14));
        }

        leadsContainer.removeAllViews();
        JSONArray leads = ZaloPrefs.getLeads(this, phone);
        if (leads.length() == 0) {
            TextView empty = new TextView(this);
            empty.setText("Chưa có tin nhắn tự động nào được ghi nhận cho số " + phone + ".");
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
            empty.setTextColor(Color.parseColor("#64748B"));
            leadsContainer.addView(empty);
        } else {
            for (int i = 0; i < Math.min(leads.length(), 20); i++) {
                JSONObject item = leads.optJSONObject(i);
                if (item == null) continue;
                TextView row = new TextView(this);
                row.setBackground(roundedBg(Color.parseColor("#F8FAFC"), 12));
                row.setPadding(dp(12), dp(10), dp(12), dp(10));
                row.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
                row.setTextColor(Color.parseColor("#1E293B"));
                row.setText("👤 " + item.optString("sender") + "  |  📞 " + item.optString("phones")
                        + "\n💬 " + item.optString("message")
                        + "\n🕒 " + item.optString("time") + " • " + item.optString("note"));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                lp.bottomMargin = dp(8);
                row.setLayoutParams(lp);
                leadsContainer.addView(row);
            }
        }
    }

    private void showChangePhoneDialog(boolean firstRun) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(12), dp(20), dp(8));

        final List<String> saved = ZaloPrefs.getSavedPhones(this);
        final EditText inputPhone = makeInput(true);
        inputPhone.setHint("Nhập số Zalo (VD: 0902652225)");
        inputPhone.setText(ZaloPrefs.getActivePhone(this));

        final EditText inputOwner = makeInput(false);
        inputOwner.setHint("Tên hiển thị Zalo (VD: Ngân Đỗ Jenifer)");
        inputOwner.setText(ZaloPrefs.getOwnerName(this, ZaloPrefs.getActivePhone(this)));

        if (!saved.isEmpty()) {
            TextView lblSaved = new TextView(this);
            lblSaved.setText("Chạm chọn nhanh số đã lưu:");
            lblSaved.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            box.addView(lblSaved);

            for (final String sp : saved) {
                Button chip = new Button(this);
                chip.setAllCaps(false);
                chip.setText("📱 " + sp + " (" + ZaloPrefs.getOwnerName(this, sp) + ")");
                chip.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        inputPhone.setText(sp);
                        inputOwner.setText(ZaloPrefs.getOwnerName(MainActivity.this, sp));
                    }
                });
                box.addView(chip);
            }
        }

        box.addView(makeLabel("Số điện thoại Zalo:"));
        box.addView(inputPhone);
        box.addView(makeLabel("Tên Zalo chính chủ:"));
        box.addView(inputOwner);

        AlertDialog.Builder b = new AlertDialog.Builder(this);
        b.setTitle(firstRun ? "👋 Nhập số Zalo 1 lần để bắt đầu" : "🔄 Đổi Số Điện Thoại Zalo");
        b.setView(box);
        b.setCancelable(!firstRun);
        b.setPositiveButton("Lưu & Sử Dụng", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String p = inputPhone.getText().toString().replaceAll("\\D", "");
                if (p.length() < 9) p = ZaloPrefs.DEFAULT_PHONE;
                ZaloPrefs.setActivePhone(MainActivity.this, p, inputOwner.getText().toString().trim());
                refreshUI();
                Toast.makeText(MainActivity.this, "✅ Đang sử dụng số Zalo: " + p, Toast.LENGTH_SHORT).show();
            }
        });
        if (!firstRun) {
            b.setNegativeButton("Đóng", null);
        }
        b.show();
    }

    private void shareCsvReport() {
        String phone = ZaloPrefs.getActivePhone(this);
        JSONArray leads = ZaloPrefs.getLeads(this, phone);
        StringBuilder csv = new StringBuilder("\uFEFFSTT,Ngày Giờ,Tên Khách Hàng,SĐT Trích Xuất,Nội Dung,Ghi Chú\n");
        for (int i = 0; i < leads.length(); i++) {
            JSONObject o = leads.optJSONObject(i);
            if (o == null) continue;
            csv.append(i + 1).append(",")
                    .append("\"").append(o.optString("time")).append("\",")
                    .append("\"").append(o.optString("sender").replace("\"", "\"\"")).append("\",")
                    .append("\"'").append(o.optString("phones")).append("\",")
                    .append("\"").append(o.optString("message").replace("\"", "\"\"")).append("\",")
                    .append("\"").append(o.optString("note").replace("\"", "\"\"")).append("\"\n");
        }
        Intent sendIntent = new Intent(Intent.ACTION_SEND);
        sendIntent.setType("text/plain");
        sendIntent.putExtra(Intent.EXTRA_SUBJECT, "BaoCao_Zalo_" + phone + ".csv");
        sendIntent.putExtra(Intent.EXTRA_TEXT, csv.toString());
        startActivity(Intent.createChooser(sendIntent, "Chia sẻ báo cáo Zalo " + phone));
    }
}
