package pl.piotr.pytrasa;

class Test {
  public static void main(String[] args) {
    if (!Cards.correct(0, "Dwadzieścia pięć.")
        || !Cards.correct(34, "75%")
        || !Cards.correct(35, "sześćdziesiąt procent")
        || !Cards.clean("Powtórz!").equals("powtórz")) throw new AssertionError();
    for (int i = 0; i < Cards.data.length; i++) {
      String[] c = Cards.data[i];
      if (Cards.topic(i) != (i < 10 ? 0 : i < 20 ? 1 : i < 32 ? 2 : 3)) throw new AssertionError();
      if (!Cards.correct(i, c[3]) || Cards.correct(i, "99")) throw new AssertionError();
      System.out.println(
          c[3] + " " + java.util.Base64.getEncoder().encodeToString(c[1].getBytes()));
    }
  }
}
