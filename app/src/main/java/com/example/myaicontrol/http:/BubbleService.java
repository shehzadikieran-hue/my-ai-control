package com.example.myaicontrol;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.WindowManager;
import android.widget.Button;

public class BubbleService extends Service {
    WindowManager wm;
    Button bubble;

    @Override
    public void onCreate() {
        super.onCreate();
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(
                "ai", "My AI Control", NotificationManager.IMPORTANCE_LOW);
            getSystemService(NotificationManager.class).createNotificationChannel(ch);
            Notification n = new Notification.Builder(this, "ai")
                .setContentTitle("My AI Control jaag rahi hai")
                .setContentText("Mic wala gola screen par hai")
                .setSmallIcon(android.R.drawable.ic_btn_speak_now)
                .build();
            startForeground(1, n);
        }

        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        bubble = new Button(this);
        bubble.setText("🎤");
        bubble.setTextSize(22);

        WindowManager.LayoutParams p = new WindowManager.LayoutParams(
            160, 160,
            Build.VERSION.SDK_INT >= 26
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.TOP | Gravity.START;
        p.x = 0;
        p.y = 350;

        bubble.setOnTouchListener(new android.view.View.OnTouchListener() {
            int startX, startY;
            float touchX, touchY;
            public boolean onTouch(android.view.View v, MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_DOWN) {
                    startX = p.x; startY = p.y;
                    touchX = e.getRawX(); touchY = e.getRawY();
                    return true;
                }
                if (e.getAction() == MotionEvent.ACTION_MOVE) {
                    p.x = startX + (int) (e.getRawX() - touchX);
                    p.y = startY + (int) (e.getRawY() - touchY);
                    wm.updateViewLayout(bubble, p);
                    return true;
                }
                if (e.getAction() == MotionEvent.ACTION_UP) {
                    if (Math.abs(e.getRawX() - touchX) < 15 &&
                        Math.abs(e.getRawY() - touchY) < 15) {
                        Intent i = new Intent(BubbleService.this, MainActivity.class);
                        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(i);
                    }
                    return true;
                }
                return false;
            }
        });

        wm.addView(bubble, p);
    }

    @Override
    public void onDestroy() {
        if (bubble != null) wm.removeView(bubble);
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent i) { return null; }
}
