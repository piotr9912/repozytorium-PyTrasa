package pl.piotr.pytrasa;

class Cards {
  static final String[][] data = {
    {
      "Listy",
      "a = [10, 25, 30]\nprint(a[1])",
      "Lista zawiera kolejno 10, 25 i 30. Co zwróci element o indeksie jeden?",
      "25",
      "Indeksy zaczynają się od zera. Indeks jeden oznacza drugi element."
    },
    {
      "Rozliczenia",
      "s = ['OK','FAIL','FAIL']\nprint(s.count('FAIL'))",
      "Statusy to OK, FAIL i FAIL. Ile razy występuje FAIL?",
      "2",
      "Metoda count zlicza wystąpienia wskazanej wartości."
    },
    {
      "Suma",
      "x = [80, -20, 10]\nprint(sum(x))",
      "Wpływa 80, wypływa 20, wpływa 10. Jaka jest suma zmian?",
      "70",
      "Sum dodaje wszystkie wartości razem z ich znakami."
    },
    {
      "Zakres",
      "print(sum(range(1, 5)))",
      "Ile wynosi suma liczb z range od 1 do 5, z prawą granicą wyłączoną?",
      "10",
      "Dodajemy 1, 2, 3 i 4. Piątka jest wyłączona."
    },
    {
      "Filtr",
      "a = [3, 5, 8]\nprint(sum(x for x in a if x > 5))",
      "Z liczb 3, 5 i 8 sumujemy tylko większe niż 5. Jaki wynik?",
      "8",
      "Warunek jest ostry, więc 5 odpada."
    },
    {
      "Słownik",
      "d = {'PLN': 90}\nprint(d.get('EUR', 0))",
      "Słownik ma tylko klucz PLN. Pobierasz EUR metodą get z domyślną wartością zero. Co"
          + " otrzymasz?",
      "0",
      "Get zwraca wartość domyślną, gdy brakuje klucza."
    },
    {
      "Duplikaty",
      "ids = [1, 1, 2, 4, 4]\nprint(len(set(ids)))",
      "Identyfikatory to 1, 1, 2, 4 i 4. Ile zostanie po usunięciu powtórzeń?",
      "3",
      "Zbiór zawiera tylko unikalne elementy, czyli 1, 2 i 4."
    },
    {
      "Reszta",
      "print(17 % 5)",
      "Jaka jest reszta z dzielenia 17 przez 5?",
      "2",
      "Trzy razy pięć daje 15. Zostaje 2."
    },
    {
      "Wycinek",
      "a = [4, 6, 8, 9]\nprint(sum(a[1:3]))",
      "Lista to 4, 6, 8 i 9. Zsumuj elementy o indeksach jeden i dwa.",
      "14",
      "Wycinek od 1 do 3 pomija element o indeksie 3."
    },
    {
      "Funkcje",
      "def fee(x, rate=2):\n    return x * rate\nprint(fee(6))",
      "Funkcja mnoży liczbę przez stawkę domyślną 2. Wywołujesz ją dla 6. Co zwróci?",
      "12",
      "Drugi argument został pominięty, więc stawka wynosi 2."
    },
    {
      "Potęgowanie",
      "print(2 ** 4)",
      "Ile wynosi dwa do potęgi czwartej?",
      "16",
      "Dwie gwiazdki oznaczają potęgę. Mnożymy cztery dwójki."
    },
    {
      "Dzielenie całkowite",
      "print(23 // 5)",
      "Ile pełnych grup po pięć utworzysz z 23 transakcji?",
      "4",
      "Podwójny ukośnik zaokrągla iloraz w dół."
    },
    {
      "Ostatnia cena",
      "prices = [5, 6, 9]\nprint(prices[-1])",
      "Ceny to 5, 6 i 9. Co pobierze indeks minus jeden?",
      "9",
      "Minus jeden wskazuje ostatni element."
    },
    {
      "Zmiana salda",
      "x = 20\nx -= 8\nprint(x)",
      "Saldo wynosi 20. Odejmujesz 8 i zapisujesz wynik w tej samej zmiennej. Ile zostało?",
      "12",
      "Minus i znak równości odejmują od bieżącej wartości."
    },
    {
      "Napisy",
      "print(len('SWIFT'))",
      "Ile znaków ma słowo SWIFT zapisane bez spacji?",
      "5",
      "Funkcja len zwraca długość napisu."
    },
    {
      "Konwersja",
      "print(int('12') + 3)",
      "Zamieniasz napis dwanaście na liczbę całkowitą i dodajesz trzy. Co otrzymasz?",
      "15",
      "Funkcja int zamienia napis z cyframi na liczbę."
    },
    {
      "Pary",
      "x = [1,2,3]\ny = [8,9]\nprint(len(list(zip(x,y))))",
      "Łączysz funkcją zip dwie listy o długościach 3 i 2. Ile powstanie par?",
      "2",
      "Zip kończy pracę po wyczerpaniu krótszej listy."
    },
    {
      "Wspólna lista",
      "x = [1, 2]\ny = x\ny.append(5)\nprint(len(x))",
      "Lista iks ma dwa elementy. Przypisujesz ją do igrek bez kopiowania. Dodajesz element do"
          + " igrek. Jaką długość ma iks?",
      "3",
      "Obie nazwy wskazują tę samą listę."
    },
    {
      "Sortowanie",
      "a = [9, 2, 6]\nprint(sorted(a)[1])",
      "Sortujesz rosnąco 9, 2 i 6. Co jest na indeksie jeden?",
      "6",
      "Po sortowaniu mamy 2, 6 i 9. Pobieramy drugi element."
    },
    {
      "Warunek logiczny",
      "print(sum([True, False, True]))",
      "Dodajesz wartości prawda, fałsz i prawda. Jaka jest suma?",
      "2",
      "Prawda ma wartość jeden, a fałsz zero."
    },
    {
      "Liczba rekordów",
      "SELECT COUNT(*) FROM tx",
      "Tabela zawiera trzy wpłaty i jedną wypłatę. Ile wierszy policzy count z gwiazdką?",
      "4",
      "Gwiazdka uwzględnia każdy wiersz."
    },
    {
      "Filtr WHERE",
      "SELECT COUNT(*) FROM tx WHERE amount > 5",
      "Kwoty to 5, 10, 15 i minus 10. Ile jest większych od pięciu?",
      "2",
      "Tylko 10 i 15 spełniają warunek."
    },
    {
      "Suma netto",
      "SELECT SUM(amount) FROM tx",
      "Zsumuj kwoty 5, 10, 15 i minus 10. Ile wynosi saldo?",
      "20",
      "Suma dodatnich kwot to 30. Po odjęciu 10 zostaje 20."
    },
    {
      "Średnia",
      "SELECT AVG(amount) FROM tx WHERE amount > 0",
      "Dodatnie kwoty to 5, 10 i 15. Jaka jest średnia dodatnich kwot?",
      "10",
      "Dzielimy 30 przez trzy."
    },
    {
      "Unikalne waluty",
      "SELECT COUNT(DISTINCT ccy) FROM tx",
      "Waluty to euro, euro, złoty i dolar. Ile różnych walut występuje?",
      "3",
      "Distinct usuwa powtórzenia przed zliczeniem."
    },
    {
      "Brak danych",
      "SELECT COUNT(fee) FROM tx",
      "W kolumnie opłat masz jeden, zero, brak wartości i dwa. Ile wartości policzy count dla tej"
          + " kolumny?",
      "3",
      "Zero jest wartością. Count kolumny pomija tylko null."
    },
    {
      "Opłaty",
      "SELECT SUM(COALESCE(fee, 4)) FROM tx",
      "Opłaty to 1, 0, brak i 2. Zastępujesz brak czwórką i sumujesz. Ile otrzymasz?",
      "7",
      "Coalesce wybiera pierwszą wartość różną od null."
    },
    {
      "Zakres w SQL",
      "SELECT COUNT(*) FROM tx WHERE amount BETWEEN 5 AND 15",
      "Kwoty to 5, 10, 15 i minus 10. Ile obejmie between od 5 do 15?",
      "3",
      "Between uwzględnia obie granice."
    },
    {
      "Grupowanie",
      "SELECT SUM(amount) FROM tx GROUP BY ccy HAVING COUNT(*) > 1",
      "W euro masz 5 i 10, w złotych 15, w dolarach minus 10. Ile wynosi suma dla jedynej waluty z"
          + " więcej niż jedną transakcją?",
      "15",
      "Having odrzuca grupy z jednym wierszem. Pozostaje euro."
    },
    {
      "Druga największa",
      "SELECT amount FROM tx ORDER BY amount DESC LIMIT 1 OFFSET 1",
      "Kwoty to 5, 10, 15 i minus 10. Sortujesz malejąco i pomijasz pierwszy rekord. Jaka kwota"
          + " jest teraz pierwsza?",
      "10",
      "Offset jeden pomija 15, a limit jeden zwraca kolejny wiersz."
    },
    {
      "Złączenie",
      "SELECT COUNT(*) FROM tx JOIN rates USING(ccy)",
      "Są dwie transakcje w euro, jedna w złotych i jedna w dolarach. Kursy masz po jednym dla euro"
          + " i złotych. Ile wierszy zwróci inner join po walucie?",
      "3",
      "Transakcja w dolarach nie ma kursu i odpada."
    },
    {
      "Złączenie lewe",
      "SELECT COUNT(*) FROM tx LEFT JOIN rates USING(ccy)",
      "Masz cztery transakcje. Trzy mają po jednym dopasowaniu kursu, jedna nie ma żadnego. Ile"
          + " wierszy zwróci lewe złączenie od strony transakcji?",
      "4",
      "Lewe złączenie zachowuje także transakcję bez kursu."
    },
    {
      "Podział danych",
      "print(100 - 20)",
      "Ze stu obserwacji odkładasz dwadzieścia do testu. Ile zostaje do treningu?",
      "80",
      "Zbiór testowy odkładamy przed treningiem."
    },
    {
      "Accuracy",
      "print(9 * 100 // 10)",
      "Model poprawnie ocenił dziewięć z dziesięciu przypadków. Ile procent to accuracy?",
      "90",
      "Dzielimy poprawne przewidywania przez wszystkie przypadki i mnożymy przez sto."
    },
    {
      "Precision",
      "tp, fp = 3, 1\nprint(100 * tp // (tp + fp))",
      "Model zgłosił cztery alarmy. Trzy były trafne. Ile procent wynosi precyzja?",
      "75",
      "Precyzja mierzy udział trafnych alarmów wśród zgłoszonych."
    },
    {
      "Recall",
      "tp, fn = 3, 2\nprint(100 * tp // (tp + fn))",
      "Spośród pięciu faktycznych błędów model znalazł trzy. Ile procent wynosi czułość?",
      "60",
      "Czułość mierzy odsetek wykrytych błędów wśród wszystkich rzeczywistych błędów."
    },
    {
      "Błąd bezwzględny",
      "print(abs(15 - 8))",
      "Prognoza to 15, wynik rzeczywisty to 8. Jaki jest błąd bezwzględny?",
      "7",
      "Wartość bezwzględna usuwa znak różnicy."
    },
    {
      "MAE",
      "print((abs(-2)+abs(4))/2)",
      "Błędy to minus dwa i cztery. Jaki jest średni błąd bezwzględny?",
      "3",
      "Uśredniamy dwa i cztery po usunięciu znaków."
    },
    {
      "MSE",
      "print((2**2 + 4**2)/2)",
      "Błędy wynoszą 2 i 4. Jaki jest średni błąd kwadratowy?",
      "10",
      "Kwadraty to 4 i 16. Dzielimy ich sumę przez dwa."
    },
    {
      "Regresja",
      "x = 5\nprint(3*x + 2)",
      "Model mnoży cechę przez trzy i dodaje dwa. Co przewidzi dla pięciu?",
      "17",
      "Trzy razy pięć plus wyraz wolny dwa daje siedemnaście."
    }
  };
  static final String[] topics = {
    "Python · podstawy",
    "Python · praktyka",
    "SQL · transakcje",
    "ML · metryki",
    "Powtórka błędów",
    "Wszystkie zadania"
  };

  static int topic(int i) {
    return i < 10 ? 0 : i < 20 ? 1 : i < 32 ? 2 : 3;
  }

  static String clean(String s) {
    return s.trim()
        .toLowerCase(java.util.Locale.ROOT)
        .replaceAll("[.!?%]+$", "")
        .replaceFirst("^(wynik to |to |odpowiedź to )", "")
        .replaceFirst(" procent$", "")
        .trim();
  }

  static boolean correct(int i, String raw) {
    String s = clean(raw);
    String[] words = {
      "zero",
      "jeden",
      "dwa",
      "trzy",
      "cztery",
      "pięć",
      "sześć",
      "siedem",
      "osiem",
      "dziewięć",
      "dziesięć",
      "jedenaście",
      "dwanaście",
      "trzynaście",
      "czternaście",
      "piętnaście",
      "szesnaście",
      "siedemnaście",
      "osiemnaście",
      "dziewiętnaście"
    };
    int n = Integer.parseInt(data[i][3]);
    String word =
        n < 20
            ? words[n]
            : new String[] {
                      "",
                      "",
                      "dwadzieścia",
                      "trzydzieści",
                      "czterdzieści",
                      "pięćdziesiąt",
                      "sześćdziesiąt",
                      "siedemdziesiąt",
                      "osiemdziesiąt",
                      "dziewięćdziesiąt"
                    }
                    [n / 10]
                + (n % 10 == 0 ? "" : " " + words[n % 10]);
    return s.equals(data[i][3]) || s.equals(word) || (n == 2 && s.equals("dwie"));
  }
}
