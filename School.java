package pl.piotr.pytrasa;

import android.content.*;
import com.google.gson.Gson;
import java.io.*;
import java.time.LocalDate;
import java.util.*;

class School {
  static Deck[] all;
  static String[][] terms;
  static SharedPreferences p;
  static int lang;

  static long day() {
    return LocalDate.now().toEpochDay();
  }

  static synchronized void init(Context c) {
    if (all != null) return;
    p = c.getSharedPreferences("Main", 0);
    lang = p.getInt("lang", 0);
    try (Reader a = new InputStreamReader(c.getAssets().open("deck.json"), "UTF-8");
        Reader b = new InputStreamReader(c.getAssets().open("terms.json"), "UTF-8")) {
      Gson g = new Gson();
      terms = g.fromJson(b, String[][].class);
      all = g.fromJson(a, Deck[].class);
      loadExtra();
    } catch (Exception e) {
      throw new IllegalStateException(e);
    }
  }

  static void loadExtra() {
    Deck[] extra = new Gson().fromJson(p.getString("extra", "[]"), Deck[].class);
    all = Arrays.copyOf(all, 500 + extra.length);
    System.arraycopy(extra, 0, all, 500, extra.length);
  }

  static void replace(List<Deck> extra) {
    SharedPreferences.Editor ed =
        p.edit()
            .putString("extra", new Gson().toJson(extra))
            .putInt("card", extra.isEmpty() ? 0 : 500);
    for (int i = 500; i < 550; i++)
      for (String k : new String[] {"ok", "miss", "stage", "due"}) ed.remove(k + i);
    ed.apply();
    loadExtra();
  }

  static boolean due(int i) {
    return p.getBoolean("miss" + i, false) || p.getLong("due" + i, Long.MAX_VALUE) <= day();
  }

  static void record(int i, boolean hit) {
    int stage = Deck.nextStage(p.getInt("stage" + i, 0), hit);
    if (hit && !due(i) && p.contains("due" + i)) stage = p.getInt("stage" + i, 1);
    long next = hit ? day() + Deck.gaps[stage - 1] : day();
    if (hit && !due(i) && p.contains("due" + i)) next = p.getLong("due" + i, next);
    String today = "tries" + day();
    SharedPreferences.Editor e =
        p.edit()
            .putInt("attempts", p.getInt("attempts", 0) + 1)
            .putInt(today, p.getInt(today, 0) + 1)
            .putInt("stage" + i, stage)
            .putLong("due" + i, next)
            .putBoolean("miss" + i, !hit);
    if (hit) e.putBoolean("ok" + i, true).putInt("hits", p.getInt("hits", 0) + 1);
    e.apply();
  }

  static void time(long ms) {
    String key = "time" + day();
    if (ms > 0) p.edit().putLong(key, p.getLong(key, 0) + ms).apply();
  }

  static String shortText(int i, boolean answer) {
    Deck c = all[i];
    String s = answer ? c.solution(lang) : c.code.isEmpty() ? c.question(lang) : c.code;
    return s.length() > 140 ? s.substring(0, 139) + "…" : s;
  }
}
