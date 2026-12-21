package pl.piotr.pytrasa;

import com.google.gson.Gson;
import java.io.*;
import java.util.*;

class Test {
  public static void main(String[] args) throws Exception {
    Deck[] cards = new Gson().fromJson(new FileReader("out/assets/deck.json"), Deck[].class);
    assert cards.length == 500;
    assert cards[0].correct("Dwadzieścia pięć.", 0);
    assert cards[0].correct("twenty-five", 1);
    assert cards[35].correct("sześćdziesiąt procent", 0);
    for (Deck c : cards)
      for (int lang = 0; lang < 2; lang++) {
        assert !c.correct("99999", lang);
        assert c.solution(lang).length() > 0;
        if (!c.a.isEmpty()) {
          assert c.correct(c.a, lang);
          assert c.correct(Deck.number(Integer.parseInt(c.a), lang), lang);
          if (c.options != null) assert c.correct(c.options[lang][Integer.parseInt(c.a) - 1], lang);
        }
      }
    List<Deck> cards2 =
        Deck.extract("Funkcja przelicza wartości liczbowe. Funkcja przelicza wartości liczbowe.");
    assert cards2.size() == 1 && cards2.get(0).correct("przelicza", 0);
    assert Deck.nextStage(4, false) == 0;
    int stage = 0;
    for (int n : new int[] {1, 3, 7, 14, 14}) {
      stage = Deck.nextStage(stage, true);
      assert Deck.gaps[stage - 1] == n;
    }
    System.out.println("Deck, speech parser, import and intervals OK");
  }
}
