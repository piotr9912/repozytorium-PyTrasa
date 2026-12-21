package pl.piotr.pytrasa;

import static pl.piotr.pytrasa.Cards.data;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.*;
import android.speech.*;
import android.speech.tts.*;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.net.*;
import java.util.*;
import org.json.JSONObject;

public class Main extends Activity {
  LinearLayout box;
  ScrollView scroll;
  TextView title, code, question, result, status;
  EditText reply, host, token;
  TextToSpeech voice;
  boolean ready, mirror;
  int i, revision;
  SharedPreferences prefs;
  NotificationManager nm;
  int mint = 0xff87f1c5, light = 0xffedf4ff, dim = 0xffaac0d7, dark = 0xff0c1421;

  int dp(int n) {
    return Math.round(n * getResources().getDisplayMetrics().density);
  }

  void add(View v) {
    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
    p.bottomMargin = dp(10);
    box.addView(v, p);
  }

  void bg(View v, int c) {
    GradientDrawable g = new GradientDrawable();
    g.setColor(c);
    g.setCornerRadius(dp(15));
    v.setBackground(g);
    v.setPadding(dp(15), dp(13), dp(15), dp(13));
  }

  TextView label(String t, int size, int c) {
    TextView v = new TextView(this);
    v.setText(t);
    v.setTextSize(size);
    v.setTextColor(c);
    add(v);
    return v;
  }

  EditText field(String s) {
    EditText e = new EditText(this);
    e.setHint(s);
    e.setTextColor(light);
    e.setHintTextColor(dim);
    bg(e, 0xff19283b);
    add(e);
    return e;
  }

  Button btn(String t, Runnable r) {
    Button b = new Button(this);
    b.setText(t);
    b.setAllCaps(false);
    b.setTextColor(light);
    bg(b, 0xff24374f);
    b.setOnClickListener(
        v -> {
          if (b != play && AudioLesson.active) stopLesson();
          r.run();
        });
    add(b);
    return b;
  }

  void hint(String s) {
    Toast.makeText(this, s, Toast.LENGTH_LONG).show();
  }

  public void onCreate(Bundle b) {
    super.onCreate(b);
    prefs = getSharedPreferences("Main", 0);
    i = prefs.getInt("card", 0) % data.length;
    nm = getSystemService(NotificationManager.class);
    nm.createNotificationChannel(
        new NotificationChannel("cards", "Lekcje", NotificationManager.IMPORTANCE_DEFAULT));
    scroll = new ScrollView(this);
    scroll.setBackgroundColor(dark);
    box = new LinearLayout(this);
    box.setOrientation(1);
    box.setPadding(dp(20), dp(24), dp(20), dp(30));
    scroll.addView(box);
    scroll.setOnApplyWindowInsetsListener(
        (v, w) -> {
          v.setPadding(0, w.getSystemWindowInsetTop(), 0, w.getSystemWindowInsetBottom());
          return w;
        });
    setContentView(scroll);
    label("PYTRASA     /     0.2", 14, mint).setLetterSpacing(.15f);
    filter = prefs.getInt("filter", 0);
    mirror = prefs.getBoolean("mirror", false);
    if (playlist().length == 0) filter = 0;
    if (!matches(i)) i = playlist()[0];
    topicButton = btn("", this::select);
    status = label("", 14, dim);
    title = label("", 29, light);
    code = label("", 17, mint);
    code.setTypeface(Typeface.MONOSPACE);
    bg(code, 0xff142e32);
    code.setTextIsSelectable(true);
    sql =
        btn(
            "Pokaż dane tabel SQL",
            () ->
                new AlertDialog.Builder(this)
                    .setTitle("Dane do zapytań")
                    .setMessage(table)
                    .setPositiveButton("Zamknij", null)
                    .show());
    question = label("", 18, light);
    result = label("", 16, mint);
    play = btn("▶   Słuchaj w tle", this::audio);
    Button mic = btn("Mów   ·   odpowiedź lub komenda", () -> listen(1));
    bg(mic, mint);
    mic.setTextColor(dark);
    label(
        "Podaj wynik lub powiedz „dalej”, „wstecz”, „powtórz”, „wyjaśnij”, „start” albo „stop”.",
        14,
        dim);
    btn("Czas i tempo lektora", this::config);
    btn("Odczytaj pytanie", () -> say(data[i][2]));
    reply = field("Liczba lub pytanie do AI");
    reply.setSaveEnabled(false);
    btn("Sprawdź odpowiedź", this::check);
    btn("Pokaż rozwiązanie", () -> explain(false));
    btn("Następne zadanie   →", () -> move(1));
    btn("←   Poprzednie", () -> move(-1));
    label("ChatGPT", 22, light);
    label(
        "Skopiuj zadanie z wpisanym tekstem i wklej do rozmowy. Możesz potem włączyć głos w"
            + " ChatGPT.",
        15,
        dim);
    btn(
        "Kopiuj i otwórz ChatGPT",
        () -> {
          voice.stop();
          copy(prompt());
          Intent a = getPackageManager().getLaunchIntentForPackage("com.openai.chatgpt");
          try {
            startActivity(
                a != null ? a : new Intent(Intent.ACTION_VIEW, Uri.parse("https://chatgpt.com/")));
          } catch (Exception e) {
            hint("Otwórz ChatGPT i wklej treść.");
          }
        });
    label("Okulary Rokid", 22, light);
    label(
        "Sparuj w Hi Rokid. Włącz przekazywanie powiadomień PyTrasa. W Androidzie wybierz okulary"
            + " jako wyjście multimediów.",
        15,
        dim);
    btn(
        "Test powiadomienia i dźwięku",
        () -> {
          say("Test dźwięku. Py Trasa.");
          send("Test PyTrasa", "Python  •  2 + 3 = 5");
        });
    CheckBox cb = new CheckBox(this);
    cb.setText("Wysyłaj kolejne zadania jako powiadomienia");
    cb.setTextColor(light);
    cb.setChecked(mirror);
    add(cb);
    cb.setOnCheckedChangeListener(
        (v, on) -> {
          mirror = on;
          prefs.edit().putBoolean("mirror", on).apply();
          if (on) cardNote();
          else nm.cancel(100);
        });
    btn("Kopiuj do telepromptera", () -> copy(data[i][1] + "\n\n" + data[i][2]));
    btn(
        "Ustawienia Bluetooth",
        () -> startActivity(new Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS)));
    label("Własny serwer AI", 22, light);
    label(
        "Opcjonalnie • osobne opłaty API. Wysyłasz zadanie i treść pola odpowiedzi na swój serwer"
            + " oraz do OpenAI. Nie wpisuj klucza OpenAI.",
        15,
        dim);
    host = field("https://twój-serwer/ask");
    host.setSingleLine();
    host.setSaveEnabled(false);
    token = field("Token serwera PyTrasa");
    token.setInputType(129);
    token.setSaveEnabled(false);
    token.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
    btn("Podyktuj pytanie do pola odpowiedzi", () -> listen(2));
    btn("Wyślij do serwera i odczytaj", this::ask);
    voice =
        new TextToSpeech(
            this,
            s -> {
              if (s == 0 && voice != null)
                ready = voice.setLanguage(Locale.forLanguageTag("pl-PL")) >= 0;
            });
    draw();
  }

  Button play, topicButton, sql;
  static final String table =
      "tx (amount, ccy, fee)\n"
          + "5, EUR, 1\n"
          + "10, EUR, 0\n"
          + "15, PLN, NULL\n"
          + "-10, USD, 2\n\n"
          + "rates (ccy)\n"
          + "EUR\n"
          + "PLN";

  int filter;

  boolean matches(int k) {
    return filter == 5
        || (filter == 4 ? prefs.getBoolean("miss" + k, false) : Cards.topic(k) == filter);
  }

  int[] playlist() {
    int[] a = new int[data.length];
    int n = 0;
    for (int j = 0; j < data.length; j++) {
      int k = (i + j) % data.length;
      if (matches(k)) a[n++] = k;
    }
    return Arrays.copyOf(a, n);
  }

  void select() {
    new AlertDialog.Builder(this)
        .setTitle("Wybierz zestaw")
        .setItems(
            Cards.topics,
            (d, n) -> {
              int old = filter;
              filter = n;
              if (playlist().length == 0) {
                filter = old;
                hint("Brak błędów do powtórki.");
                return;
              }
              prefs.edit().putInt("filter", filter).apply();
              i = 0;
              i = playlist()[0];
              draw();
            })
        .show();
  }

  void config() {
    String[] rows = {
      "Czas na odpowiedź   ·   " + prefs.getInt("seconds", 8) + " s",
      "Tempo lektora   ·   " + prefs.getInt("speed", 100) + "%"
    };
    new AlertDialog.Builder(this)
        .setTitle("Lekcja audio")
        .setItems(
            rows,
            (d, n) -> {
              int[] values =
                  n == 0 ? new int[] {4, 8, 12, 20, 30} : new int[] {70, 85, 100, 115, 130};
              String[] names = new String[values.length];
              for (int j = 0; j < names.length; j++) names[j] = values[j] + (n == 0 ? " s" : "%");
              new AlertDialog.Builder(this)
                  .setTitle(rows[n])
                  .setItems(
                      names,
                      (x, j) -> {
                        prefs.edit().putInt(n == 0 ? "seconds" : "speed", values[j]).apply();
                        hint("Zapisano " + names[j]);
                      })
                  .show();
            })
        .show();
  }

  void audio() {
    voice.stop();
    if (AudioLesson.active) {
      stopLesson();
      return;
    }
    int[] queue = playlist();
    if (queue.length == 0) {
      hint("Wszystkie błędy poprawione. Zmień zestaw.");
      return;
    }
    startForegroundService(
        new Intent(this, AudioLesson.class).setAction("start").putExtra("queue", queue));
  }

  void stopLesson() {
    stopService(new Intent(this, AudioLesson.class));
  }

  void sync() {
    play.setText(AudioLesson.active ? "■   Zatrzymaj lekcję" : "▶   Słuchaj w tle");
    if (AudioLesson.active) {
      i = AudioLesson.current;
      draw();
      result.setText(AudioLesson.caption);
    }
  }

  protected void onStart() {
    super.onStart();
    AudioLesson.observer = this::sync;
    sync();
  }

  protected void onStop() {
    AudioLesson.observer = null;
    super.onStop();
  }

  void score() {
    int solved = 0, miss = 0;
    for (int j = 0; j < data.length; j++) {
      if (prefs.getBoolean("ok" + j, false)) solved++;
      if (prefs.getBoolean("miss" + j, false)) miss++;
    }
    int tries = prefs.getInt("attempts", 0);
    topicButton.setText(Cards.topics[filter] + "    ▾");
    status.setText(
        "Rozwiązane "
            + solved
            + "/"
            + data.length
            + "    ·    Do powtórki "
            + miss
            + (tries == 0
                ? ""
                : "\nTrafność "
                    + Math.round(100f * prefs.getInt("hits", 0) / tries)
                    + "%    ·    Próby "
                    + tries));
  }

  void move(int step) {
    voice.stop();
    for (int j = 1; j <= data.length; j++) {
      int k = (i + step * j + data.length) % data.length;
      if (matches(k)) {
        i = k;
        draw();
        return;
      }
    }
    hint("Powtórka zakończona. Wybierz inny zestaw.");
    select();
  }

  void check() {
    String raw = reply.getText().toString();
    if (raw.trim().isEmpty()) {
      hint("Podaj liczbę.");
      return;
    }
    boolean ok = Cards.correct(i, raw);
    SharedPreferences.Editor e =
        prefs
            .edit()
            .putInt("attempts", prefs.getInt("attempts", 0) + 1)
            .putBoolean("miss" + i, !ok);
    if (ok) e.putBoolean("ok" + i, true).putInt("hits", prefs.getInt("hits", 0) + 1);
    e.apply();
    score();
    if (ok) explain(true);
    else {
      result.setText("Spróbuj ponownie. Zadanie trafiło do powtórek.");
      say(result.getText().toString());
    }
  }

  void command(String raw) {
    switch (Cards.clean(raw)) {
      case "dalej":
      case "następne":
        move(1);
        say(data[i][2]);
        break;
      case "wstecz":
      case "poprzednie":
        move(-1);
        say(data[i][2]);
        break;
      case "powtórz":
        say(data[i][2]);
        break;
      case "wyjaśnij":
      case "rozwiązanie":
        explain(false);
        break;
      case "start":
      case "słuchaj":
        audio();
        break;
      case "stop":
        voice.stop();
        stopLesson();
        break;
      default:
        reply.setText(raw);
        check();
    }
  }

  void draw() {
    sql.setVisibility(Cards.topic(i) == 2 ? View.VISIBLE : View.GONE);
    revision++;
    prefs.edit().putInt("card", i).apply();
    title.setText((i + 1) + "  /  " + data[i][0]);
    code.setText(data[i][1]);
    question.setText(data[i][2]);
    reply.setText("");
    result.setText("");
    score();
    scroll.post(() -> scroll.scrollTo(0, 0));
    if (mirror
        && !AudioLesson.active
        && (Build.VERSION.SDK_INT < 33
            || checkSelfPermission("android.permission.POST_NOTIFICATIONS") == 0)) cardNote();
  }

  void say(String s) {
    if (ready) voice.setSpeechRate(prefs.getInt("speed", 100) / 100f);
    if (!ready || voice.speak(s, 0, null, "lesson") < 0)
      hint("Sprawdź polski syntezator mowy w Androidzie.");
  }

  void explain(boolean ok) {
    String s = (ok ? "Dobrze! " : "Wynik to ") + data[i][3] + ". " + data[i][4];
    result.setText(s);
    say(s);
  }

  void listen(int req) {
    voice.stop();
    try {
      startActivityForResult(
          new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
              .putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pl-PL")
              .putExtra(
                  RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
              .putExtra(
                  RecognizerIntent.EXTRA_PROMPT,
                  req == 1 ? "Podaj wynik lub komendę" : "Zadaj pytanie"),
          req);
    } catch (Exception e) {
      hint("Brak rozpoznawania mowy. Wpisz tekst.");
    }
  }

  protected void onActivityResult(int req, int res, Intent d) {
    super.onActivityResult(req, res, d);
    if (res != RESULT_OK || d == null) return;
    ArrayList<String> a = d.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
    if (a != null && !a.isEmpty()) {
      if (req == 1) command(a.get(0));
      else {
        reply.setText(a.get(0));
        hint("Sprawdź tekst przed wysłaniem.");
      }
    }
  }

  void copy(String s) {
    getSystemService(ClipboardManager.class).setPrimaryClip(ClipData.newPlainText("Python", s));
    hint("Skopiowano do schowka.");
  }

  void cardNote() {
    send(data[i][0] + " • Jaki wynik?", data[i][1]);
  }

  void send(String title, String s) {
    if (Build.VERSION.SDK_INT >= 33
        && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != 0) {
      requestPermissions(new String[] {"android.permission.POST_NOTIFICATIONS"}, 7);
      return;
    }
    if (!nm.areNotificationsEnabled()) {
      hint("Włącz powiadomienia PyTrasa.");
      return;
    }
    nm.notify(
        100,
        new Notification.Builder(this, "cards")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(s)
            .setStyle(new Notification.BigTextStyle().bigText(s))
            .setTimeoutAfter(60000)
            .build());
    hint("Sprawdź powiadomienie na telefonie i okularach.");
  }

  public void onRequestPermissionsResult(int r, String[] p, int[] g) {
    super.onRequestPermissionsResult(r, p, g);
    if (g.length > 0 && g[0] == 0) {
      if (mirror) cardNote();
      else send("Test PyTrasa", "Python  •  2 + 3 = 5");
    } else hint("Powiadomienia wyłączone.");
  }

  String prompt() {
    return "Jesteś nauczycielem Pythona, SQL i uczenia maszynowego. Mów po polsku, krótko. Jeśli"
               + " brak odpowiedzi, daj wskazówkę bez wyniku. W przeciwnym razie omów odpowiedź lub"
               + " pytanie.\n"
        + (Cards.topic(i) == 2 ? table + "\n" : "")
        + data[i][1]
        + "\n"
        + data[i][2]
        + "\nMoja odpowiedź lub pytanie: "
        + reply.getText();
  }

  void ask() {
    String url = host.getText().toString().trim(),
        key = token.getText().toString().trim(),
        q = prompt();
    if (!url.startsWith("https://") || key.length() < 24 || key.startsWith("sk-")) {
      hint("Podaj adres HTTPS i własny token serwera (min. 24 znaki).");
      return;
    }
    int ticket = ++revision;
    result.setText("Czekam na odpowiedź…");
    scroll.scrollTo(0, 0);
    new Thread(
            () -> {
              HttpURLConnection c = null;
              try {
                c = (HttpURLConnection) new URL(url).openConnection();
                c.setInstanceFollowRedirects(false);
                c.setConnectTimeout(10000);
                c.setReadTimeout(45000);
                c.setRequestMethod("POST");
                c.setDoOutput(true);
                c.setRequestProperty("Authorization", "Bearer " + key);
                c.setRequestProperty("Content-Type", "application/json");
                try (OutputStream o = c.getOutputStream()) {
                  o.write(new JSONObject().put("question", q).toString().getBytes("UTF-8"));
                }
                try (Scanner sc = new Scanner(c.getInputStream(), "UTF-8")) {
                  String answer = new JSONObject(sc.useDelimiter("\\A").next()).getString("answer");
                  runOnUiThread(
                      () -> {
                        if (ticket == revision && !isFinishing()) {
                          result.setText(answer);
                          if (hasWindowFocus()) say(answer);
                        }
                      });
                }
              } catch (Exception e) {
                runOnUiThread(
                    () -> {
                      if (ticket == revision)
                        result.setText("Brak odpowiedzi. Sprawdź adres, token i serwer.");
                    });
              } finally {
                if (c != null) c.disconnect();
              }
            })
        .start();
  }

  protected void onDestroy() {
    revision++;
    if (voice != null) {
      voice.stop();
      voice.shutdown();
    }
    super.onDestroy();
  }
}
