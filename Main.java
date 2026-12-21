package pl.piotr.pytrasa;

import static pl.piotr.pytrasa.School.*;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.*;
import android.speech.*;
import android.speech.tts.*;
import android.text.*;
import android.text.style.*;
import android.view.*;
import android.widget.*;
import java.time.*;
import java.util.*;
import java.util.function.*;
import java.util.regex.*;

public class Main extends Activity {
  static final int dark = 0xff0b1522,
      card = 0xff18293c,
      bright = 0xfff0f5ff,
      muted = 0xffb0bfd5,
      mint = 0xff69e5bd,
      blue = 0xff94beff,
      gold = 0xffffcb80;

  int d(int n) {
    return Math.round(n * getResources().getDisplayMetrics().density);
  }

  LinearLayout box, nav;
  ScrollView scroll;
  int page = -1, id, topic, level = -1, epoch, utterance, tries, passed;
  int[] queue;
  String endpoint = "", token = "", chat = "", last = "", transcript = "";
  TextView result, roc, live;
  EditText field;
  TextToSpeech tts;
  SpeechRecognizer mic;
  boolean ready, hands, answered, visible;
  Handler h = new Handler(Looper.getMainLooper());
  Runnable after;
  long start;
  int pdfPage = 1;
  int talk = 0;
  Consumer<String> sendAI;
  long earliest;
  static final String[] levels = {"Podstawy", "Praktyka", "Zaawansowany"};

  String tr(String pl, String en) {
    return lang == 0 ? pl : en;
  }

  void hint(String s) {
    Toast.makeText(this, s, Toast.LENGTH_LONG).show();
  }

  void style(View v, int c, int radius) {
    GradientDrawable g = new GradientDrawable();
    g.setColor(c);
    g.setCornerRadius(d(radius));
    v.setBackground(g);
  }

  LinearLayout row(LinearLayout parent) {
    LinearLayout r = new LinearLayout(this);
    r.setGravity(Gravity.CENTER_VERTICAL);
    parent.addView(r, new LinearLayout.LayoutParams(-1, -2));
    return r;
  }

  TextView text(LinearLayout parent, String s, int size, int color) {
    TextView v = new TextView(this);
    v.setTextColor(color);
    v.setTextSize(size);
    v.setText(s);
    v.setLineSpacing(d(2), 1);
    v.setPadding(0, d(4), 0, d(5));
    LinearLayout.LayoutParams lp =
        parent == box
            ? new LinearLayout.LayoutParams(-1, -2)
            : new LinearLayout.LayoutParams(0, -2, 1);
    lp.setMargins(d(3), d(3), d(3), d(4));
    parent.addView(v, lp);
    return v;
  }

  TextView label(String t, int size, int color) {
    return text(box, t, size, color);
  }

  void head(String t) {
    TextView v = label(t, 26, bright);
    v.setTypeface(Typeface.DEFAULT_BOLD);
  }

  void tag(String t) {
    TextView v = label(t, 12, mint);
    v.setLetterSpacing(.1f);
    v.setTypeface(Typeface.DEFAULT_BOLD);
  }

  TextView act(LinearLayout r, String s, int bg, Runnable fn) {
    TextView v = text(r, s, r == nav ? 12 : 15, bg == mint ? dark : bright);
    v.setGravity(Gravity.CENTER);
    v.setMinHeight(d(49));
    style(v, bg, 14);
    v.setPadding(d(5), d(10), d(5), d(10));
    v.setTypeface(Typeface.DEFAULT_BOLD);
    v.setClickable(true);
    v.setFocusable(true);
    v.setOnClickListener(x -> fn.run());
    return v;
  }

  void btn(String s, Runnable fn) {
    act(box, s, card, fn);
  }

  void main(String s, Runnable fn) {
    act(box, s, mint, fn);
  }

  void pair(String a, Runnable f, String b, Runnable g) {
    LinearLayout r = row(box);
    act(r, a, card, f);
    act(r, b, card, g);
  }

  EditText edit(String title, String s) {
    EditText v = new EditText(this);
    v.setTextSize(16);
    v.setTextColor(bright);
    v.setHintTextColor(muted);
    v.setHint(title);
    v.setText(s);
    v.setSaveEnabled(false);
    v.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
    style(v, 0xff233951, 12);
    v.setPadding(d(13), d(13), d(13), d(13));
    box.addView(v, new LinearLayout.LayoutParams(-1, -2));
    return v;
  }

  void pick(String title, String[] items, IntConsumer f) {
    new AlertDialog.Builder(this).setTitle(title).setItems(items, (x, k) -> f.accept(k)).show();
  }

  void confirm(String title, String s, Runnable f) {
    new AlertDialog.Builder(this)
        .setTitle(title)
        .setMessage(s)
        .setPositiveButton("Dalej", (x, k) -> f.run())
        .setNegativeButton("Anuluj", null)
        .show();
  }

  public void onCreate(Bundle b) {
    super.onCreate(b);
    School.init(this);
    id = Math.min(all.length - 1, p.getInt("card", 0));
    topic = all[id].t;
    getSystemService(NotificationManager.class)
        .createNotificationChannel(
            new NotificationChannel("cards", "Karty Rokid", NotificationManager.IMPORTANCE_LOW));
    LinearLayout root = new LinearLayout(this);
    root.setOrientation(1);
    root.setBackgroundColor(dark);
    root.setOnApplyWindowInsetsListener(
        (v, w) -> {
          v.setPadding(0, w.getSystemWindowInsetTop(), 0, w.getSystemWindowInsetBottom());
          return w;
        });
    scroll = new ScrollView(this);
    box = new LinearLayout(this);
    box.setOrientation(1);
    box.setPadding(d(15), d(12), d(15), d(24));
    scroll.addView(box);
    root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
    nav = row(root);
    nav.setPadding(d(3), d(6), d(3), d(7));
    setContentView(root);
    tts =
        new TextToSpeech(
            this,
            status ->
                h.post(
                    () -> {
                      if (isDestroyed()) return;
                      ready = status == 0;
                      tts.setOnUtteranceProgressListener(
                          new UtteranceProgressListener() {
                            public void onStart(String s) {}

                            public void onDone(String s) {
                              h.post(
                                  () -> {
                                    if (s.equals("" + utterance) && visible && after != null) {
                                      Runnable f = after;
                                      after = null;
                                      f.run();
                                    }
                                  });
                            }

                            public void onError(String s) {
                              h.post(
                                  () -> {
                                    if (s.equals("" + utterance)) {
                                      cancel();
                                      hint("Sprawdź głos systemowy.");
                                    }
                                  });
                            }
                          });
                    }));
    home();
  }

  void track() {
    if (start > 0 && !AudioLesson.active) time(SystemClock.elapsedRealtime() - start);
    start = 0;
  }

  void clear(int k) {
    track();
    cancel();
    talk = 0;
    sendAI = null;
    page = k;
    epoch++;
    box.removeAllViews();
    nav.removeAllViews();
    scroll.scrollTo(0, 0);
    roc = null;
    live = null;
    result = null;
    field = null;
    if (k == 2 && visible) start = SystemClock.elapsedRealtime();
    String[] menu = {"Start", "Kursy", "Lekcja", "Postęp", "Więcej"};
    Runnable[] actions = {
      this::home,
      this::courses,
      () -> {
        if (AudioLesson.active) player();
        else open(all[id].t, id);
      },
      this::stats,
      this::more
    };
    for (int j = 0; j < menu.length; j++) act(nav, menu[j], j == k ? mint : card, actions[j]);
    LinearLayout brand = row(box);
    text(brand, "◈   PyTrasa   1.0", 16, mint).setTypeface(Typeface.DEFAULT_BOLD);
    TextView r = text(brand, lang == 0 ? "PL   /   en" : "pl   /   EN", 14, blue);
    r.setGravity(Gravity.END);
    r.setOnClickListener(x -> language());
    if (AudioLesson.active && k != 5) btn("♫   Wróć do odtwarzacza", this::player);
  }

  void language() {
    if (AudioLesson.active) {
      hint("Najpierw zatrzymaj odtwarzanie.");
      return;
    }
    lang = 1 - lang;
    p.edit().putInt("lang", lang).apply();
    chat = last = "";
    if (page == 2) lesson(false);
    else home();
  }

  int count(int t, boolean solved) {
    int n = 0;
    for (int i = 0; i < all.length; i++)
      if ((t == -1 ? due(i) : t == -2 ? i < 500 : all[i].t == t)
          && (!solved || p.getBoolean("ok" + i, false))) n++;
    return n;
  }

  void bar(int n, int max) {
    ProgressBar v = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
    v.setMax(Math.max(1, max));
    v.setProgress(n);
    v.setProgressTintList(android.content.res.ColorStateList.valueOf(mint));
    box.addView(v, new LinearLayout.LayoutParams(-1, d(12)));
  }

  void home() {
    clear(0);
    head(tr("Czas na naukę", "Ready to learn?"));
    int n = p.getInt("tries" + day(), 0), goal = p.getInt("goal", 10);
    tag("DZISIAJ   •   " + n + " / " + goal + " PRÓB");
    bar(n, goal);
    label(
        count(-2, true) + " z 500 rozwiązanych   ·   " + count(-1, false) + " do powtórki",
        14,
        muted);
    tag("KONTYNUUJ   /   " + Deck.titles[all[id].t]);
    label(all[id].name[lang], 22, bright);
    label(all[id].q[lang], 16, muted);
    main(
        "Otwórz lekcję    →",
        () -> {
          level = -1;
          open(all[id].t, id);
        });
    pair(
        "♫   Podcast",
        () -> audio(true),
        "◉   Bez rąk",
        () -> {
          level = -1;
          open(all[id].t, id);
          begin();
        });
    pair(
        "Powtórki  ·  " + count(-1, false),
        () -> {
          level = -1;
          open(-1, -1);
        },
        "Rozmowa o pracę",
        this::interviews);
    tag("WŁASNE MATERIAŁY");
    btn("Importuj PDF lub plik z GitHuba", this::imports);
    btn("Nauczyciel AI", this::tutor);
  }

  void courses() {
    clear(1);
    head("Biblioteka");
    label("500 ćwiczeń   /   14 obszarów", 15, muted);
    btn(
        "Poziom   ·   " + (level < 0 ? "Wszystkie" : levels[level]) + "   ▾",
        () ->
            pick(
                "Poziom",
                new String[] {"Wszystkie", levels[0], levels[1], levels[2]},
                k -> {
                  level = k - 1;
                  courses();
                }));
    for (int k = 0; k < allTopics(); k += 2) {
      LinearLayout r = row(box);
      for (int j = k; j < Math.min(k + 2, allTopics()); j++) {
        int t = j;
        TextView v =
            act(
                r,
                Deck.titles[j] + "\n" + count(j, true) + " / " + count(j, false),
                card,
                () -> {
                  if (t == 13) interviews();
                  else open(t, -1);
                });
        v.setTextColor(new int[] {mint, blue, gold}[j % 3]);
        v.setMinHeight(d(82));
      }
    }
    btn("Słownik   ·   47 terminów", this::dictionary);
  }

  int allTopics() {
    return all.length > 500 ? 15 : 14;
  }

  int[] list(int t) {
    return java.util.stream.IntStream.range(0, all.length)
        .filter(i -> (t == -1 ? due(i) : all[i].t == t) && (level < 0 || all[i].l == level))
        .toArray();
  }

  void open(int t, int first) {
    if (AudioLesson.active) {
      stopAudio();
    }
    int[] q = list(t);
    if (q.length == 0) {
      hint(t == -1 ? "Nie masz zaległych powtórek." : "Zmień poziom lub wybierz inny kurs.");
      return;
    }
    topic = t;
    queue = q;
    id = q[0];
    for (int i : q)
      if (i == first) {
        id = i;
        break;
      } else if (first < 0 && !p.getBoolean("ok" + i, false)) {
        id = i;
        break;
      }
    lesson(false);
  }

  int position() {
    for (int i = 0; i < queue.length; i++) if (queue[i] == id) return i;
    return 0;
  }

  void move(int delta, boolean auto) {
    int k = position() + delta;
    if (k >= queue.length && auto) {
      home();
      hint("Koniec zestawu");
      return;
    }
    id = queue[(k + queue.length) % queue.length];
    lesson(auto);
  }

  void snippet(String s) {
    SpannableString str = new SpannableString(s);
    Matcher m =
        Pattern.compile(
                "(?i)\\b(print|sum|len|def|from|where|with|as|select|return|for|in|if|import|and|by|group|order|count|join|on|values|case|when|else|end|avg|distinct|between|limit)\\b|[0-9]+|'[^']*'")
            .matcher(s);
    while (m.find())
      str.setSpan(
          new ForegroundColorSpan(Character.isDigit(s.charAt(m.start())) ? gold : mint),
          m.start(),
          m.end(),
          33);
    TextView v = label("", 16, bright);
    style(v, 0xff112e36, 15);
    v.setText(str);
    v.setTypeface(Typeface.MONOSPACE);
    v.setPadding(d(14), d(14), d(14), d(14));
    v.setTextIsSelectable(true);
  }

  void lesson(boolean auto) {
    clear(2);
    answered = false;
    Deck c = all[id];
    chat = last = "";
    p.edit().putInt("card", id).apply();
    tag(
        Deck.titles[c.t]
            + "   /   "
            + (position() + 1)
            + " z "
            + queue.length
            + "   ·   "
            + levels[c.l]);
    bar(position() + 1, queue.length);
    head(c.name[lang]);
    if (!c.code.isEmpty()) snippet(c.code);
    label(c.q[lang], 18, bright);
    result = label("", 16, mint);
    if (c.options != null) {
      for (int j = 0; j < c.options[lang].length; j++) {
        String num = "" + (j + 1);
        btn(num + "   " + c.options[lang][j], () -> grade(num));
      }
    } else {
      field =
          edit(c.t == 13 ? "Twoja odpowiedź" : c.t == 14 ? "Brakujące słowo" : "Wpisz wynik", "");
      main(
          c.t == 13 ? "Porównaj z przykładem" : "Sprawdź", () -> grade(field.getText().toString()));
    }
    pair(
        "◉   Mów",
        () -> listen(false),
        "Bez rąk",
        () -> {
          if (hands) {
            cancel();
            result.setText("Tryb głosowy wyłączony");
          } else begin();
        });
    pair("←   Wstecz", () -> move(-1, false), "Dalej   →", () -> move(1, false));
    pair("Wyjaśnij", () -> solution(false), "Odczytaj", () -> say(c.question(lang), null));
    pair("♫   Lekcja w tle", () -> audio(false), "♫   Podcast", () -> audio(true));
    if (id >= 20 && id < 32)
      btn(
          "Dane SQL",
          () ->
              dialog(
                  "Transakcje",
                  "tx (amount, ccy, fee)\n"
                      + "5 EUR 1\n"
                      + "10 EUR 0\n"
                      + "15 PLN NULL\n"
                      + "-10 USD 2\n\n"
                      + "rates (ccy)\n"
                      + "EUR\n"
                      + "PLN"));
    btn("Zapytaj nauczyciela AI", this::tutor);
    btn(
        "Kopiuj i otwórz ChatGPT",
        () -> chatGPT(context() + "\n" + (field == null ? "" : field.getText())));
    btn(
        "Wybierz numer zadania",
        () -> {
          String[] names = new String[queue.length];
          for (int j = 0; j < queue.length; j++)
            names[j] = (j + 1) + ". " + all[queue[j]].name[lang];
          pick(
              "Zadanie",
              names,
              j -> {
                id = queue[j];
                lesson(false);
              });
        });
    label(
        "Komendy po sygnale: dalej, wstecz, powtórz, wyjaśnij, stop. W trybie angielskim: next,"
            + " back, repeat, explain, stop.",
        14,
        muted);
    mirror(false);
    if (auto) begin();
  }

  void dialog(String a, String b) {
    new AlertDialog.Builder(this).setTitle(a).setMessage(b).setPositiveButton("OK", null).show();
  }

  void solution(boolean auto) {
    String a = all[id].solution(lang);
    result.setText(a);
    mirror(true);
    say(a, auto ? () -> later(() -> move(1, true), 1200) : null);
  }

  void grade(String s) {
    if (s.trim().isEmpty()) {
      hint("Podaj odpowiedź");
      return;
    }
    Deck c = all[id];
    boolean auto = hands;
    if (c.t == 13) {
      cancel();
      String submitted = s;
      String sample = tr("Twoja odpowiedź", "Your answer") + ": " + s + "\n\n" + c.why[lang];
      new AlertDialog.Builder(this)
          .setTitle("Porównaj odpowiedzi")
          .setMessage(sample)
          .setPositiveButton("Znam", (d, k) -> interviewGrade(true, submitted, auto))
          .setNegativeButton("Do powtórki", (d, k) -> interviewGrade(false, submitted, auto))
          .setNeutralButton(
              "Oceń przez AI",
              (d, k) -> {
                last = submitted;
                tutor();
              })
          .show();
      return;
    }
    boolean ok = c.correct(s, lang);
    if (answered && !p.getBoolean("miss" + id, false)) {
      hint("Zadanie zaliczone. Przejdź do kolejnego.");
      return;
    }
    record(id, ok);
    answered = true;
    String msg =
        (ok ? tr("Dobrze! ", "Correct! ") : tr("Do powtórki. ", "Review this one. "))
            + c.solution(lang);
    result.setText(msg);
    result.setTextColor(ok ? mint : gold);
    mirror(true);
    say(msg, auto ? () -> later(() -> move(1, true), 900) : null);
  }

  void interviewGrade(boolean ok, String s, boolean auto) {
    record(id, ok);
    tries++;
    if (ok) passed++;
    transcript += all[id].q[lang] + "\n" + s + "\n";
    if (position() == queue.length - 1) {
      stats();
      String review =
          "Wynik według Twoich ocen. Wróć do zestawu powtórek, aby przećwiczyć trudne odpowiedzi.";
      new AlertDialog.Builder(this)
          .setTitle("Samoocena   " + passed + " / " + tries)
          .setMessage(review)
          .setPositiveButton("OK", null)
          .setNeutralButton(
              "Podsumuj w ChatGPT",
              (x, k) ->
                  chatGPT(
                      tr(
                              "Oceń rozmowę i podaj plan nauki. ",
                              "Assess my interview and propose a study plan. ")
                          + transcript))
          .show();
    } else move(1, auto);
  }

  void interviews() {
    String[] names = {
      "AI Engineer", "Forward Deployed Engineer", "ML Engineer", "AI Architect", "GenAI Engineer"
    };
    pick(
        "Rozmowa • po 3 pytania",
        names,
        k -> {
          stopAudio();
          level = -1;
          topic = 13;
          tries = passed = 0;
          transcript = "";
          id = 485 + k * 3;
          queue = new int[] {id, id + 1, id + 2};
          lesson(false);
        });
  }

  void stats() {
    clear(3);
    head("Postępy");
    int n = p.getInt("attempts", 0);
    tag(
        "TRAFNOŚĆ   •   "
            + (n == 0 ? "—" : Math.round(p.getInt("hits", 0) * 100f / n) + "%")
            + "   /   "
            + n
            + " PRÓB");
    label("Ostatnie 7 dni", 19, bright);
    int goal = p.getInt("goal", 10);
    for (int j = 6; j >= 0; j--) {
      long key = day() - j;
      int a = p.getInt("tries" + key, 0);
      long sec = p.getLong("time" + key, 0) / 1000;
      label(
          (j == 0 ? "Dziś" : LocalDate.ofEpochDay(key).toString().substring(5))
              + "     "
              + a
              + " prób    •    "
              + sec / 60
              + " min "
              + sec % 60
              + " s",
          14,
          muted);
      bar(a, goal);
    }
    btn(
        "Dzienny cel   ·   " + goal + " prób",
        () ->
            pick(
                "Liczba prób",
                new String[] {"5", "10", "15", "20", "30"},
                k -> {
                  p.edit().putInt("goal", new int[] {5, 10, 15, 20, 30}[k]).apply();
                  stats();
                }));
    main(
        "Powtórki na dziś   ·   " + count(-1, false),
        () -> {
          level = -1;
          open(-1, -1);
        });
    label(
        "Błędy wracają od razu. Po poprawnej odpowiedzi kolejne terminy to 1, 3, 7 i 14 dni. Czas"
            + " obejmuje aktywny ekran lekcji oraz audio.",
        14,
        muted);
  }

  void audio(boolean podcast) {
    if (AudioLesson.active) {
      player();
      return;
    }
    cancel();
    track();
    if (page != 2) {
      level = -1;
      queue = list(all[id].t);
      topic = all[id].t;
    }
    int[] order = new int[queue.length];
    int k = position();
    for (int j = 0; j < queue.length; j++) order[j] = queue[(j + k) % queue.length];
    startForegroundService(
        new Intent(this, AudioLesson.class)
            .setAction("start")
            .putExtra("queue", order)
            .putExtra("podcast", podcast)
            .putExtra("duration", p.getInt("duration", 15)));
    player();
  }

  void player() {
    clear(5);
    head("Odtwarzacz");
    live = label(AudioLesson.caption, 19, bright);
    pair("Pauza / Wznów", () -> control("toggle"), "Dalej", () -> control("next"));
    main(
        "Zakończ",
        () -> {
          stopAudio();
          home();
        });
    btn("Ustawienia audio", this::settings);
    label(
        "Możesz zablokować ekran. Lekcja zostawia czas na odpowiedź w myślach. Podcast czyta od"
            + " razu rozwiązania i zapętla materiał do końca sesji.",
        15,
        muted);
  }

  void control(String s) {
    if (AudioLesson.active) startService(new Intent(this, AudioLesson.class).setAction(s));
    else home();
  }

  void stopAudio() {
    if (AudioLesson.active) stopService(new Intent(this, AudioLesson.class));
  }

  void sync() {
    if (AudioLesson.active) {
      id = AudioLesson.current;
      if (live != null) live.setText(AudioLesson.caption);
    } else if (live != null) live.setText("Odtwarzanie zakończone");
  }

  void later(Runnable f, long delay) {
    int e = epoch;
    int a = utterance;
    h.postDelayed(
        () -> {
          if (visible && e == epoch && a == utterance) f.run();
        },
        delay);
  }

  void cancel() {
    hands = false;
    utterance++;
    after = null;
    if (tts != null) tts.stop();
    if (mic != null) {
      mic.destroy();
      mic = null;
    }
    getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
  }

  void say(String s, Runnable next) {
    if (!ready || tts.setLanguage(lang == 0 ? Locale.forLanguageTag("pl-PL") : Locale.US) < 0) {
      cancel();
      hint("Zainstaluj polski lub angielski głos w Androidzie.");
      return;
    }
    tts.setSpeechRate(p.getInt("speed", 100) / 100f);
    after = next;
    if (tts.speak(s, 0, null, "" + (++utterance)) < 0) {
      cancel();
      hint("Nie można odtworzyć głosu");
    }
  }

  void begin() {
    if (page != 2) return;
    if (answered && !p.getBoolean("miss" + id, false)) {
      move(1, true);
      return;
    }
    cancel();
    hands = true;
    getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    result.setText("Tryb bez rąk • poczekaj na sygnał. Aby przerwać, dotknij „Bez rąk”.");
    say(all[id].question(lang), () -> later(() -> listen(true), 450));
  }

  void listen(boolean auto) {
    if (!auto) {
      talk = 0;
      cancel();
    }
    if (checkSelfPermission("android.permission.RECORD_AUDIO") != 0) {
      requestPermissions(new String[] {"android.permission.RECORD_AUDIO"}, auto ? 8 : 9);
      return;
    }
    if (!SpeechRecognizer.isRecognitionAvailable(this)) {
      cancel();
      hint("Brak usługi rozpoznawania mowy. Możesz wpisać odpowiedź.");
      return;
    }
    if (mic != null) mic.destroy();
    final SpeechRecognizer m = SpeechRecognizer.createSpeechRecognizer(this);
    mic = m;
    m.setRecognitionListener(
        new RecognitionListener() {
          public void onReadyForSpeech(Bundle b) {
            if (m == mic) result.setText(tr("Słucham…", "Listening…"));
          }

          public void onBeginningOfSpeech() {}

          public void onEndOfSpeech() {}

          public void onBufferReceived(byte[] x) {}

          public void onPartialResults(Bundle x) {}

          public void onEvent(int a, Bundle b) {}

          public void onRmsChanged(float f) {}

          public void onError(int e) {
            if (m == mic) {
              talk = 0;
              cancel();
              result.setText("Nie usłyszałem odpowiedzi. Naciśnij „Mów”, by ponowić.");
            }
          }

          public void onResults(Bundle b) {
            if (m != mic) return;
            ArrayList<String> r = b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
            if (r == null || r.isEmpty()) {
              onError(0);
              return;
            }
            mic = null;
            m.destroy();
            String s = r.get(0);
            if (field != null) field.setText(s);
            if (page == 6) {
              if (talk > 0 && sendAI != null) {
                if (Deck.clean(s).equals("stop")) {
                  talk = 0;
                  cancel();
                  result.setText("Koniec rozmowy");
                  return;
                }
                result.setText("Usłyszałem: " + s);
                later(
                    () -> {
                      if (talk > 0 && sendAI != null)
                        sendAI.accept(
                            "Review this spoken response, briefly explain and ask one follow-up.");
                    },
                    Math.max(300, earliest - SystemClock.elapsedRealtime()));
              } else result.setText("Sprawdź treść przed wysłaniem.");
              return;
            }
            switch (Deck.clean(s)) {
              case "stop":
              case "pauza":
                cancel();
                result.setText("Pauza");
                break;
              case "next":
              case "dalej":
              case "następne":
                move(1, auto);
                break;
              case "back":
              case "wstecz":
                move(-1, auto);
                break;
              case "powtórz":
              case "repeat":
                if (auto) begin();
                else say(all[id].question(lang), null);
                break;
              case "start":
                audio(false);
                break;
              case "wyjaśnij":
              case "explain":
                solution(auto);
                break;
              default:
                grade(s);
            }
          }
        });
    try {
      m.startListening(
          new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
              .putExtra(
                  RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
              .putExtra(RecognizerIntent.EXTRA_LANGUAGE, lang == 0 ? "pl-PL" : "en-US")
              .putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, p.getBoolean("local", true)));
    } catch (Exception e) {
      cancel();
      hint("Brak dostępu do mikrofonu");
    }
  }

  public void onRequestPermissionsResult(int r, String[] a, int[] g) {
    super.onRequestPermissionsResult(r, a, g);
    if (g.length == 0 || g[0] != 0) {
      if (r == 7) {
        p.edit().putBoolean("mirror", false).apply();
        glasses();
      }
      cancel();
      hint("Brak zgody. Nadal możesz korzystać z tekstu.");
      return;
    }
    if (r == 7) {
      mirror(false);
      return;
    }
    if (page == 2 || page == 6)
      h.postDelayed(
          () -> {
            if (visible && (page == 2 || page == 6)) {
              if (r == 8) begin();
              else listen(false);
            }
          },
          350);
  }

  void more() {
    clear(4);
    head("Narzędzia");
    btn("Nauczyciel AI   ↗", this::tutor);
    btn("PDF i GitHub", this::imports);
    btn("Słownik techniczny", this::dictionary);
    btn("Rokid Glasses", this::glasses);
    btn("Ustawienia lekcji", this::settings);
    btn("Język lekcji   ·   " + (lang == 0 ? "Polski" : "English"), this::language);
    label(
        "Treści kursów działają offline. Rozpoznawanie głosu i synteza zależą od usług telefonu."
            + " Używaj w bezpiecznym miejscu, np. jako pasażer.",
        14,
        muted);
  }

  void setting(String title, String key, int fallback, int[] values) {
    btn(
        title + "   ·   " + p.getInt(key, fallback),
        () ->
            pick(
                title,
                Arrays.stream(values).mapToObj(String::valueOf).toArray(String[]::new),
                k -> {
                  p.edit().putInt(key, values[k]).apply();
                  settings();
                }));
  }

  void settings() {
    clear(4);
    head("Ustawienia lekcji");
    setting("Tempo głosu (%)", "speed", 100, new int[] {70, 85, 100, 115, 130});
    setting("Pauza w lekcji (s)", "seconds", 8, new int[] {4, 8, 12, 20, 30});
    setting("Limit audio (min)", "duration", 15, new int[] {15, 30, 60});
    btn(
        "Preferuj mowę offline   ·   " + (p.getBoolean("local", true) ? "Tak" : "Nie"),
        () -> {
          p.edit().putBoolean("local", !p.getBoolean("local", true)).apply();
          settings();
        });
    label(
        "Usługa mowy może przesyłać dźwięk do swojego dostawcy. Preferencja offline zależy od"
            + " telefonu. Limit czasu działa od kolejnej sesji.",
        14,
        muted);
  }

  void dictionary() {
    clear(4);
    head("Słownik");
    EditText search = edit("Szukaj terminu…", "");
    ArrayList<TextView> views = new ArrayList<>();
    for (String[] term : terms) {
      TextView v = label(term[1] + "\n" + term[2 + lang], 16, bright);
      style(v, card, 12);
      v.setPadding(d(14), d(12), d(14), d(12));
      v.setOnClickListener(x -> say(term[1] + ". " + term[2 + lang] + ". " + term[4 + lang], null));
      views.add(v);
    }
    search.addTextChangedListener(
        new TextWatcher() {
          public void afterTextChanged(Editable s) {
            for (TextView v : views)
              v.setVisibility(
                  v.getText()
                          .toString()
                          .toLowerCase(Locale.ROOT)
                          .contains(s.toString().toLowerCase(Locale.ROOT))
                      ? 0
                      : 8);
          }

          public void beforeTextChanged(CharSequence s, int a, int b, int c) {}

          public void onTextChanged(CharSequence s, int a, int b, int c) {}
        });
  }

  void copy(String s) {
    getSystemService(android.content.ClipboardManager.class)
        .setPrimaryClip(ClipData.newPlainText("PyTrasa", s));
    hint("Skopiowano");
  }

  void mirror(boolean solved) {
    String s = shortText(id, solved);
    Glasses.show(s);
    if (p.getBoolean("mirror", false)
        && (Build.VERSION.SDK_INT < 33
            || checkSelfPermission("android.permission.POST_NOTIFICATIONS") == 0))
      getSystemService(NotificationManager.class)
          .notify(
              100,
              new Notification.Builder(this, "cards")
                  .setContentTitle("PyTrasa  •  " + Deck.titles[all[id].t])
                  .setContentText(s)
                  .setStyle(new Notification.BigTextStyle().bigText(s))
                  .setSmallIcon(android.R.drawable.ic_dialog_info)
                  .setTimeoutAfter(60000)
                  .build());
  }

  void glasses() {
    clear(4);
    head("Rokid Glasses");
    roc = label(Glasses.state, 16, mint);
    label(
        "Po zgodzie przez Rokid AI aplikacja przesyła na okulary bieżące pytanie, kod lub"
            + " odpowiedź, także z własnych fiszek. Wymaga zgodnego modelu z ekranem.",
        15,
        muted);
    main("Połącz przez CXR-L", () -> Glasses.auth(this));
    pair("Test ekranu", () -> Glasses.show("PyTrasa • 2 + 3 = 5"), "Rozłącz", Glasses::close);
    btn(
        "Powiadomienia z kartami   ·   " + (p.getBoolean("mirror", false) ? "Tak" : "Nie"),
        () -> {
          boolean b = !p.getBoolean("mirror", false);
          p.edit().putBoolean("mirror", b).apply();
          if (b
              && Build.VERSION.SDK_INT >= 33
              && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != 0)
            requestPermissions(new String[] {"android.permission.POST_NOTIFICATIONS"}, 7);
          else if (b) mirror(false);
          else getSystemService(NotificationManager.class).cancel(100);
          glasses();
        });
    btn("Test dźwięku", () -> say("PyTrasa. Test audio.", null));
    btn(
        "Bluetooth",
        () -> startActivity(new Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS)));
    btn("Kopiuj do telepromptera", () -> copy(all[id].code + "\n" + all[id].question(lang)));
  }

  void imports() {
    clear(4);
    head("Własne fiszki");
    label(
        "Jeden zestaw do 50 luk. Tekst zostaje na telefonie, chyba że udostępnisz go przez AI,"
            + " usługę mowy lub okulary.",
        15,
        muted);
    if (all.length > 500)
      pair(
          "Otwórz zestaw",
          () -> {
            level = -1;
            open(14, 500);
          },
          "Usuń",
          () ->
              confirm(
                  "Usunąć fiszki?",
                  "Usuniesz lokalny zestaw i jego powtórki.",
                  () -> {
                    stopAudio();
                    replace(Collections.emptyList());
                    id = 0;
                    imports();
                  }));
    tag("PDF   •   10 STRON   /   DO 16 MB");
    EditText pg = edit("Od strony", "1");
    pg.setInputType(2);
    btn(
        "Wybierz PDF z tekstem",
        () -> {
          try {
            pdfPage = Integer.parseInt(pg.getText().toString());
            startActivityForResult(
                new Intent(Intent.ACTION_OPEN_DOCUMENT)
                    .setType("application/pdf")
                    .addCategory(Intent.CATEGORY_OPENABLE),
                21);
          } catch (Exception e) {
            hint("Sprawdź numer strony i aplikację Pliki.");
          }
        });
    tag("GITHUB   •   PUBLICZNY PLIK DO 500 KB");
    EditText repo = edit("konto/repo/plik", "piotr9912/repozytorium-PyTrasa");
    label(
        "Wpisz konto/repo dla README lub konto/repo/ścieżka dla pliku tekstowego z gałęzi"
            + " domyślnej.",
        14,
        muted);
    btn(
        "Pobierz z GitHuba",
        () -> {
          String s = repo.getText().toString();
          load(() -> Materials.github(s));
        });
    tag("WKLEJ WŁASNY TEKST");
    EditText notes = edit("Notatki…", "");
    btn(
        "Utwórz luki",
        () -> {
          String s = notes.getText().toString();
          load(() -> s);
        });
    result = label("", 15, gold);
  }

  interface Source {
    String get() throws Exception;
  }

  void load(Source source) {
    int e = ++epoch;
    result.setText("Czytam materiał…");
    new Thread(
            () -> {
              try {
                ArrayList<Deck> cards = Deck.extract(source.get());
                runOnUiThread(
                    () -> {
                      if (epoch != e) return;
                      result.setText("");
                      if (cards.isEmpty()) {
                        hint("Brak odpowiedniego tekstu. Skany wymagają OCR.");
                        return;
                      }
                      confirm(
                          "Zastąpić zestaw?   •   " + cards.size() + " fiszek",
                          cards.get(0).q[lang]
                              + "\n\nPoprzednie fiszki i ich powtórki zostaną usunięte.",
                          () -> {
                            stopAudio();
                            replace(cards);
                            level = -1;
                            open(14, 500);
                          });
                    });
              } catch (Exception | LinkageError err) {
                runOnUiThread(
                    () -> {
                      if (epoch == e)
                        result.setText(
                            "Nie udało się odczytać tekstu. Sprawdź adres, rozmiar, strony i"
                                + " format.");
                    });
              }
            })
        .start();
  }

  protected void onActivityResult(int r, int status, Intent data) {
    super.onActivityResult(r, status, data);
    if (r == 37) {
      Glasses.login(this, status, data);
      return;
    }
    if (r == 21 && status == RESULT_OK && data != null && data.getData() != null) {
      if (page != 4 || result == null) imports();
      load(() -> Materials.pdf(this, data.getData(), pdfPage));
    }
  }

  String context() {
    Deck c = all[id];
    return tr("Ucz po polsku.", "Teach in English.")
        + " "
        + Deck.titles[c.t]
        + "\n"
        + c.code
        + "\n"
        + c.question(lang);
  }

  void chatGPT(String s) {
    copy(s);
    Intent a = getPackageManager().getLaunchIntentForPackage("com.openai.chatgpt");
    try {
      startActivity(
          a == null ? new Intent(Intent.ACTION_VIEW, Uri.parse("https://chatgpt.com/")) : a);
    } catch (Exception e) {
      hint("Wklej treść w ChatGPT.");
    }
  }

  void tutor() {
    stopAudio();
    if (page == 2) {
      chat = "";
      last = field != null ? field.getText().toString() : "";
    }
    clear(6);
    head("Nauczyciel AI");
    label(context(), 15, muted);
    field = edit("Pytanie lub odpowiedź…", last);
    result = label(chat, 16, mint);
    pair(
        "Dyktuj",
        () -> listen(false),
        "ChatGPT ↗",
        () ->
            chatGPT(context() + "\n" + field.getText() + "\nOceń odpowiedź lub udziel wskazówki."));
    label(
        "ChatGPT otwiera rozmowę • wklej skopiowany tekst. Przyciski poniżej wysyłają zadanie,"
            + " ostatnią wymianę i wpisaną treść przez Twój serwer do płatnego API.",
        14,
        muted);
    tag("SERWER AI   /   OPCJONALNIE");
    EditText url = edit("https://twoj-serwer/ask", endpoint),
        secret = edit("Token PyTrasy, nie klucz OpenAI", token);
    secret.setInputType(129);
    url.setSingleLine(true);
    Consumer<String> call =
        mode -> {
          endpoint = url.getText().toString().trim();
          token = secret.getText().toString().trim();
          last = field.getText().toString();
          if (!endpoint.startsWith("https://") || token.startsWith("sk-") || token.length() < 24) {
            hint("Ustaw adres HTTPS i token własnego serwera.");
            return;
          }
          String question = context() + "\n" + chat + "\n" + mode + "\n" + last;
          if (question.length() > 3000) {
            talk = 0;
            cancel();
            hint("Skróć tekst lub wyczyść rozmowę.");
            return;
          }
          earliest = SystemClock.elapsedRealtime() + 6000;
          int ticket = ++epoch;
          String u = endpoint, k = token;
          result.setText("Czekam…");
          scroll.scrollTo(0, 0);
          new Thread(
                  () -> {
                    try {
                      String answer = Materials.tutor(u, k, question);
                      runOnUiThread(
                          () -> {
                            if (epoch != ticket) return;
                            chat = last + "\n" + answer;
                            result.setText(chat);
                            field.setText("");
                            if (talk > 0) {
                              talk--;
                              if (talk == 0)
                                getWindow()
                                    .clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                            }
                            if (visible)
                              say(
                                  answer,
                                  talk > 0
                                      ? () ->
                                          later(
                                              () -> {
                                                if (talk > 0) listen(true);
                                              },
                                              450)
                                      : null);
                          });
                    } catch (Exception err) {
                      runOnUiThread(
                          () -> {
                            if (epoch == ticket) {
                              talk = 0;
                              cancel();
                              result.setText(
                                  "Sprawdź połączenie, adres i token. Odczekaj 5 sekund między"
                                      + " zapytaniami.");
                            }
                          });
                    }
                  })
              .start();
        };
    sendAI = call;
    main(
        "Wyślij i odczytaj",
        () -> {
          talk = 0;
          call.accept("Tutor: answer or guide me.");
        });
    btn(
        "Rozmowa głosowa AI   ·   do 5 wywołań",
        () -> {
          if (checkSelfPermission("android.permission.RECORD_AUDIO") != 0) {
            hint("Najpierw użyj przycisku Dyktuj, aby włączyć mikrofon.");
            return;
          }
          if (!ready || !SpeechRecognizer.isRecognitionAvailable(this)) {
            hint("Sprawdź dostępność usług głosowych.");
            return;
          }
          if (!url.getText().toString().startsWith("https://")
              || secret.length() < 24
              || secret.getText().toString().startsWith("sk-")) {
            hint("Skonfiguruj serwer i token PyTrasy.");
            return;
          }
          confirm(
              "Włączyć rozmowę AI?",
              "Do pięciu płatnych zapytań API. Rozpoznane wypowiedzi wraz z zadaniem zostaną"
                  + " wysłane automatycznie do Twojego serwera i OpenAI. Nie podawaj danych"
                  + " poufnych. Powiedz stop po sygnale lub naciśnij Zatrzymaj.",
              () -> {
                cancel();
                talk = 5;
                getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                call.accept(
                    "Lead a short oral lesson. Ask a single question and wait for an answer.");
              });
        });
    btn(
        "Zatrzymaj rozmowę",
        () -> {
          talk = 0;
          cancel();
          epoch++;
          result.setText("Rozmowa zatrzymana");
        });
    pair(
        "Nowe pytanie",
        () -> call.accept("Generate a related practice question without revealing the answer."),
        "Oceń odpowiedź",
        () -> call.accept("Score 0-5, justify and suggest one improvement."));
    btn(
        "Wyczyść rozmowę",
        () -> {
          last = chat = "";
          tutor();
        });
  }

  protected void onResume() {
    super.onResume();
    visible = true;
    AudioLesson.observer = this::sync;
    Glasses.observer =
        () -> {
          if (roc != null) roc.setText(Glasses.state);
        };
    sync();
    if (page == 2 && !AudioLesson.active) start = SystemClock.elapsedRealtime();
  }

  protected void onPause() {
    talk = 0;
    track();
    visible = false;
    cancel();
    AudioLesson.observer = null;
    Glasses.observer = null;
    super.onPause();
  }

  public void onBackPressed() {
    if (page == 0) super.onBackPressed();
    else home();
  }

  protected void onDestroy() {
    epoch++;
    cancel();
    if (tts != null) tts.shutdown();
    if (isFinishing()) Glasses.close();
    super.onDestroy();
  }
}
