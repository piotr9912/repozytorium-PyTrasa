package pl.piotr.pytrasa;

import android.app.*;
import android.content.*;
import android.media.*;
import android.media.session.*;
import android.os.*;
import android.speech.tts.*;
import android.widget.Toast;
import java.util.Locale;

public class AudioLesson extends Service {
  static boolean active;
  static int current;
  static String caption = "";
  static Runnable observer;

  static void notifyUI() {
    if (observer != null) observer.run();
  }

  final Handler timer = new Handler(Looper.getMainLooper());
  TextToSpeech engine;
  PowerManager.WakeLock wake;
  AudioFocusRequest focus;
  MediaSession media;
  SharedPreferences prefs;
  int[] queue;
  int pos, serial;
  long since, limit;
  boolean podcast;

  void logTime() {
    if (since != 0) {
      long now = SystemClock.elapsedRealtime();
      long elapsed = now - since;
      School.time(elapsed);
      limit -= elapsed;
      since = now;
    }
  }

  boolean ready, paused, answer;
  final BroadcastReceiver unplug =
      new BroadcastReceiver() {
        public void onReceive(Context c, Intent i) {
          pause();
        }
      };

  public IBinder onBind(Intent intent) {
    return null;
  }

  public void onCreate() {
    super.onCreate();
    School.init(this);
    prefs = getSharedPreferences("Main", 0);
    getSystemService(NotificationManager.class)
        .createNotificationChannel(
            new NotificationChannel("audio", "Lekcja audio", NotificationManager.IMPORTANCE_LOW));
    wake =
        getSystemService(PowerManager.class)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "PyTrasa:Lesson");
    wake.setReferenceCounted(false);
    media = new MediaSession(this, "PyTrasa");
    media.setCallback(
        new MediaSession.Callback() {
          public void onPause() {
            pause();
          }

          public void onPlay() {
            if (paused) start();
          }

          public void onSkipToNext() {
            skip(1);
          }

          public void onSkipToPrevious() {
            skip(-1);
          }

          public void onStop() {
            finish();
          }
        });
    AudioAttributes attr =
        new AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build();
    focus =
        new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(attr)
            .setOnAudioFocusChangeListener(
                change -> {
                  if (change < 0) pause();
                },
                timer)
            .build();
    IntentFilter f = new IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY);
    if (Build.VERSION.SDK_INT >= 33) registerReceiver(unplug, f, Context.RECEIVER_EXPORTED);
    else registerReceiver(unplug, f);
    engine =
        new TextToSpeech(
            this,
            status ->
                timer.post(
                    () -> {
                      if (engine == null) return;
                      if (status != 0
                          || engine.setLanguage(
                                  School.lang == 0 ? Locale.forLanguageTag("pl-PL") : Locale.US)
                              < 0) {
                        fail();
                        return;
                      }
                      engine.setAudioAttributes(attr);
                      engine.setOnUtteranceProgressListener(
                          new UtteranceProgressListener() {
                            public void onStart(String s) {}

                            public void onDone(String s) {
                              timer.post(() -> done(s));
                            }

                            public void onError(String s) {
                              timer.post(
                                  () -> {
                                    if (valid(s)) fail();
                                  });
                            }
                          });
                      ready = true;
                      if (active && !paused) read(false);
                    }));
  }

  boolean valid(String id) {
    return active && !paused && String.valueOf(serial).equals(id);
  }

  void done(String id) {
    if (!valid(id)) return;
    timer.removeCallbacksAndMessages(null);
    timer.postDelayed(
        () -> {
          if (valid(id)) {
            if (answer || podcast) skip(1);
            else read(true);
          }
        },
        podcast ? 950 : answer ? 2300 : prefs.getInt("seconds", 8) * 1000L);
  }

  void fail() {
    Toast.makeText(this, "Sprawdź polski głos i dźwięk multimediów.", Toast.LENGTH_LONG).show();
    finish();
  }

  public int onStartCommand(Intent intent, int flags, int id) {
    if (intent != null && "start".equals(intent.getAction())) {
      podcast = intent.getBooleanExtra("podcast", false);
      limit = intent.getIntExtra("duration", 15) * 60000L;
      queue = intent.getIntArrayExtra("queue");
      pos = 0;
      current = queue[0];
      active = true;
      start();
    } else if (!active) stopSelf();
    else if ("next".equals(intent.getAction())) skip(1);
    else if ("toggle".equals(intent.getAction())) {
      if (paused) start();
      else pause();
    } else finish();
    return START_NOT_STICKY;
  }

  void start() {
    paused = false;
    since = SystemClock.elapsedRealtime();
    caption = "Przygotowuję lekcję…";
    update();
    if (getSystemService(AudioManager.class).requestAudioFocus(focus)
        != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
      fail();
      return;
    }
    if (ready) read(false);
    else
      timer.postDelayed(
          () -> {
            if (active && !ready && !paused) fail();
          },
          20000);
  }

  void skip(int step) {
    if (!active) return;
    pos = Math.max(0, pos + step);
    if (pos >= queue.length && podcast && limit > 0) pos = 0;
    if (pos >= queue.length) {
      finish();
      return;
    }
    current = queue[pos];
    if (paused) {
      caption = "Pauza";
      update();
    } else if (ready) read(false);
  }

  void read(boolean solution) {
    if (!active || paused || !ready) return;
    timer.removeCallbacksAndMessages(null);
    serial++;
    wake.acquire(160000L);
    answer = solution;
    logTime();
    if (limit <= 0) {
      finish();
      return;
    }
    Deck c = School.all[current];
    int lang = School.lang;
    caption =
        podcast
            ? c.name[lang] + ". " + c.q[lang] + " " + c.solution(lang)
            : solution ? c.solution(lang) : c.name[lang] + ". " + c.question(lang);
    Glasses.show(School.shortText(current, solution));
    update();
    if (!answer && prefs.getBoolean("mirror", false))
      getSystemService(NotificationManager.class)
          .notify(
              100,
              new Notification.Builder(this, "cards")
                  .setSmallIcon(android.R.drawable.ic_dialog_info)
                  .setContentTitle(c.name[lang])
                  .setContentText(School.shortText(current, false))
                  .setStyle(
                      new Notification.BigTextStyle().bigText(School.shortText(current, false)))
                  .setTimeoutAfter(60000)
                  .build());
    engine.setSpeechRate(prefs.getInt("speed", 100) / 100f);
    timer.postDelayed(this::fail, 120000);
    if (engine.speak(caption, TextToSpeech.QUEUE_FLUSH, null, String.valueOf(serial)) < 0) fail();
  }

  PendingIntent action(String s) {
    return PendingIntent.getService(
        this, 0, new Intent(this, AudioLesson.class).setAction(s), PendingIntent.FLAG_IMMUTABLE);
  }

  void update() {
    String title = (pos + 1) + " / " + queue.length + "   " + School.all[current].name[School.lang];
    media.setMetadata(
        new MediaMetadata.Builder()
            .putString(MediaMetadata.METADATA_KEY_TITLE, title)
            .putString(MediaMetadata.METADATA_KEY_ARTIST, caption)
            .build());
    media.setPlaybackState(
        new PlaybackState.Builder()
            .setActions(
                PlaybackState.ACTION_PLAY_PAUSE
                    | PlaybackState.ACTION_PLAY
                    | PlaybackState.ACTION_PAUSE
                    | PlaybackState.ACTION_SKIP_TO_NEXT
                    | PlaybackState.ACTION_SKIP_TO_PREVIOUS
                    | PlaybackState.ACTION_STOP)
            .setState(
                paused ? PlaybackState.STATE_PAUSED : PlaybackState.STATE_PLAYING,
                PlaybackState.PLAYBACK_POSITION_UNKNOWN,
                paused ? 0f : 1f)
            .build());
    media.setActive(true);
    Notification note =
        new Notification.Builder(this, "audio")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle(title)
            .setContentText(caption)
            .setOnlyAlertOnce(true)
            .setOngoing(true)
            .setContentIntent(
                PendingIntent.getActivity(
                    this,
                    0,
                    new Intent(this, Main.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
                    PendingIntent.FLAG_IMMUTABLE))
            .addAction(
                paused ? android.R.drawable.ic_media_play : android.R.drawable.ic_media_pause,
                paused ? "Wznów" : "Pauza",
                action("toggle"))
            .addAction(android.R.drawable.ic_media_next, "Dalej", action("next"))
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Stop", action("stop"))
            .setStyle(
                new Notification.MediaStyle()
                    .setMediaSession(media.getSessionToken())
                    .setShowActionsInCompactView(0, 1, 2))
            .build();
    startForeground(9, note);
    prefs.edit().putInt("card", current).apply();
    notifyUI();
  }

  void reset() {
    logTime();
    since = 0;
    serial++;
    timer.removeCallbacksAndMessages(null);
    if (engine != null) engine.stop();
    if (wake.isHeld()) wake.release();
    getSystemService(AudioManager.class).abandonAudioFocusRequest(focus);
  }

  void pause() {
    if (!active || paused) return;
    paused = true;
    reset();
    caption = "Pauza";
    update();
    timer.postDelayed(this::finish, 300000);
  }

  void finish() {
    active = false;
    reset();
    stopForeground(STOP_FOREGROUND_REMOVE);
    stopSelf();
    notifyUI();
  }

  public void onDestroy() {
    active = false;
    reset();
    unregisterReceiver(unplug);
    media.release();
    if (engine != null) {
      engine.shutdown();
      engine = null;
    }
    notifyUI();
    super.onDestroy();
  }
}
