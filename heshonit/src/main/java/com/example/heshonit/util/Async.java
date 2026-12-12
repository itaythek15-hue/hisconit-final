package com.example.heshonit.util;

import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Room ו-הרשת אסורים על ה-UI thread. io מריץ ברקע, ui חוזר למסך. */
public final class Async {
    private static final ExecutorService IO = Executors.newSingleThreadExecutor();
    private static final Handler UI = new Handler(Looper.getMainLooper());

    private Async() {}

    public static void io(Runnable r) { IO.execute(r); }

    public static void ui(Runnable r) { UI.post(r); }
}
