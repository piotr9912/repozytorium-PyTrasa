package pl.piotr.pytrasa;
class Cards {
 static final String[][] data={
 {"Listy","a = [10, 25, 30]\nprint(a[1])","Lista zawiera kolejno 10, 25 i 30. Co zwróci element o indeksie jeden?","25","Indeksy zaczynają się od zera. Indeks jeden oznacza drugi element."},
 {"Rozliczenia","s = ['OK','FAIL','FAIL']\nprint(s.count('FAIL'))","Statusy to OK, FAIL i FAIL. Ile razy występuje FAIL?","2","Metoda count zlicza wystąpienia wskazanej wartości."},
 {"Suma","x = [80, -20, 10]\nprint(sum(x))","Wpływa 80, wypływa 20, wpływa 10. Jaka jest suma zmian?","70","Sum dodaje wszystkie wartości razem z ich znakami."},
 {"Zakres","print(sum(range(1, 5)))","Ile wynosi suma liczb z range od 1 do 5, z prawą granicą wyłączoną?","10","Dodajemy 1, 2, 3 i 4. Piątka jest wyłączona."},
 {"Filtr","a = [3, 5, 8]\nprint(sum(x for x in a if x > 5))","Z liczb 3, 5 i 8 sumujemy tylko większe niż 5. Jaki wynik?","8","Warunek jest ostry, więc 5 odpada."},
 {"Słownik","d = {'PLN': 90}\nprint(d.get('EUR', 0))","Słownik ma tylko klucz PLN. Pobierasz EUR metodą get z domyślną wartością zero. Co otrzymasz?","0","Get zwraca wartość domyślną, gdy brakuje klucza."},
 {"Duplikaty","ids = [1, 1, 2, 4, 4]\nprint(len(set(ids)))","Identyfikatory to 1, 1, 2, 4 i 4. Ile zostanie po usunięciu powtórzeń?","3","Zbiór zawiera tylko unikalne elementy, czyli 1, 2 i 4."},
 {"Reszta","print(17 % 5)","Jaka jest reszta z dzielenia 17 przez 5?","2","Trzy razy pięć daje 15. Zostaje 2."},
 {"Wycinek","a = [4, 6, 8, 9]\nprint(sum(a[1:3]))","Lista to 4, 6, 8 i 9. Zsumuj elementy o indeksach jeden i dwa.","14","Wycinek od 1 do 3 pomija element o indeksie 3."},
 {"Funkcje","def fee(x, rate=2):\n    return x * rate\nprint(fee(6))","Funkcja mnoży liczbę przez stawkę domyślną 2. Wywołujesz ją dla 6. Co zwróci?","12","Drugi argument został pominięty, więc stawka wynosi 2."}
 };
 static boolean correct(int i,String raw){
 String s=raw.trim().toLowerCase(java.util.Locale.ROOT).replaceAll("[.!?]$","").replaceFirst("^(wynik to |to |odpowiedź to )","");
 return s.equals(data[i][3])||s.equals(new String[]{"dwadzieścia pięć","dwa","siedemdziesiąt","dziesięć","osiem","zero","trzy","dwa","czternaście","dwanaście"}[i]);
 }
}
