package pl.piotr.pytrasa;

import java.util.*;
import java.util.regex.*;

class Deck {
  int t, l;
  String code, a;
  String[] name, q, why;
  String[][] options;
  static final String[] titles = {
    "Python",
    "SQL",
    "NumPy & Pandas",
    "Machine Learning",
    "Deep Learning",
    "LLM & Transformers",
    "RAG",
    "AI Agents",
    "LangGraph",
    "MCP",
    "FastAPI",
    "Docker & Cloud",
    "System Design",
    "Interview",
    "Import"
  };
  static int[] gaps = {1, 3, 7, 14};

  static int nextStage(int old, boolean hit) {
    return hit ? Math.min(4, old + 1) : 0;
  }

  static String clean(String s) {
    return s.trim()
        .toLowerCase(Locale.ROOT)
        .replaceAll("[.!?%]+$", "")
        .replaceFirst("^(wynik to |to |the answer is |answer |opcja |option )", "")
        .replaceFirst(" (procent|percent)$", "")
        .replace("-", " ")
        .trim();
  }

  static String number(int n, int lang) {
    String[] units =
        (lang == 0
                ? "zero jeden dwa trzy cztery pięć sześć siedem osiem dziewięć dziesięć jedenaście"
                      + " dwanaście trzynaście czternaście piętnaście szesnaście siedemnaście"
                      + " osiemnaście dziewiętnaście"
                : "zero one two three four five six seven eight nine ten eleven twelve thirteen"
                      + " fourteen fifteen sixteen seventeen eighteen nineteen")
            .split(" ");
    if (n < 20) return units[n];
    if (n >= 100) {
      String prefix =
          lang == 0
              ? new String[] {"", "sto", "dwieście", "trzysta"}[n / 100]
              : units[n / 100] + " hundred";
      return prefix + (n % 100 == 0 ? "" : " " + number(n % 100, lang));
    }
    return (lang == 0
                ? "_ _ dwadzieścia trzydzieści czterdzieści pięćdziesiąt sześćdziesiąt"
                      + " siedemdziesiąt osiemdziesiąt dziewięćdziesiąt"
                : "_ _ twenty thirty forty fifty sixty seventy eighty ninety")
            .split(" ")[n / 10]
        + (n % 10 == 0 ? "" : " " + units[n % 10]);
  }

  boolean correct(String s, int lang) {
    s = clean(s);
    if (a.isEmpty() || s.isEmpty()) return false;
    if (clean(a).equals(s)) return true;
    if (t == 14) return false;
    int n = Integer.parseInt(a);
    return s.equals(number(n, lang))
        || n == 2 && s.equals("dwie")
        || options != null
            && (s.equals(clean(options[lang][n - 1])) || s.equals("" + (char) (96 + n)));
  }

  String question(int lang) {
    String text = q[lang];
    if (options != null)
      for (int j = 0; j < options[lang].length; j++)
        text += ". " + (j + 1) + ". " + options[lang][j];
    return text;
  }

  String solution(int lang) {
    if (a.isEmpty()) return why[lang];
    return (lang == 0 ? "Odpowiedź: " : "Answer: ")
        + (options == null ? a : options[lang][Integer.parseInt(a) - 1])
        + ". "
        + why[lang];
  }

  static ArrayList<Deck> extract(String text) {
    ArrayList<Deck> out = new ArrayList<>();
    Set<String> seen = new HashSet<>();
    for (String part : text.replaceAll("[ \\t]+", " ").split("\\n+|(?<=[.!?])\\s+")) {
      String line = part.trim();
      if (line.length() < 22 || line.length() > 340 || !seen.add(line)) continue;
      Matcher m = Pattern.compile("[\\p{L}][\\p{L}0-9_]{4,}").matcher(line);
      String word = "";
      while (m.find()) if (m.group().length() > word.length()) word = m.group();
      if (word.isEmpty()) continue;
      Deck d = new Deck();
      d.t = 14;
      d.l = 0;
      d.code = "";
      d.name = new String[] {"Uzupełnij lukę", "Missing word"};
      d.a = word;
      String gap = line.replace(word, " […] ");
      d.q = new String[] {"Jakie słowo pominięto? " + gap, "Which word is missing? " + gap};
      d.why = new String[] {line, line};
      out.add(d);
      if (out.size() == 50) break;
    }
    return out;
  }
}
