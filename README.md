# PyTrasa 1.0 • Android 10+ ARM


## Aktualizacja

Na telefonie z Androidem 10 lub nowszym i procesorem ARM otwórz plik PyTrasa-1.0.apk i wybierz **Aktualizuj**. To wersja testowa spoza sklepu. Instaluj tylko z zaufanego źródła. Nie wyłączaj Play Protect. W razie konfliktu podpisu zachowaj poprzednią aplikację. Usunięcie aplikacji kasuje dane. Zachowano identyfikatory oraz klucze postępu pierwszych 40 zadań.

## Spróbuj w dwie minuty

1. Na ekranie Start wybierz **Kursy → Python**. Wybierz numer zadania 1. Liczba na indeksie 1 to 25.
2. Naciśnij **Mów**. Zgódź się na mikrofon, zaczekaj na sygnał i powiedz „dwadzieścia pięć”. Możesz też wpisać liczbę i wybrać **Sprawdź**.
3. **Bez rąk** czyta pytanie i po nim otwiera mikrofon. W pytaniach wyboru powiedz numer odpowiedzi. Dostępne są „dalej”, „wstecz”, „powtórz”, „wyjaśnij” i „stop”. Gdy telefon nie usłyszy odpowiedzi, wznowisz tryb przyciskiem. Mikrofon działa przy aktywnym ekranie. Połączenie lub wyjście z aplikacji może przerwać sesję.
4. **Lekcja w tle** zostawia pauzę na namysł i podaje odpowiedź. **Podcast** czyta pytania z rozwiązaniami bez czekania na odpowiedź. Po wyczerpaniu zestawu podcast powtarza go do limitu. Te tryby nie sprawdzają odpowiedzi. Panel multimediów służy do pauzy i zmiany karty. Po pięciu minutach pauzy odtwarzacz się zamyka. Tryb audio sprawdź najpierw na postoju.
5. Otwórz **Więcej → Ustawienia lekcji**. Zacznij od 85% tempa, 12 sekund przerwy i 15 minut audio. Limit 15, 30 lub 60 minut jest sprawdzany między wypowiedziami.
6. Dotknij **PL / EN** u góry. Zmienia się treść kursów, lektor i komendy. Nawigacja pozostaje po polsku. Zatrzymaj audio przed zmianą języka. Komendy angielskie to „next”, „back”, „repeat”, „explain” i „stop”.

## Postępy

W zestawie jest 500 ćwiczeń. Część to różne warianty tego samego zagadnienia. Kod w kartach służy do czytania. Wynik sprawdzany jest według klucza. Aplikacja nie uruchamia wpisanego kodu. W SQL z tabelą tx skorzystaj z przycisku danych. W wyborze poziomu nie każdy kurs ma karty na każdym poziomie.

Błędna odpowiedź trafia do powtórek od razu. Po poprawnej próbie wraca po 1, 3, 7, potem co 14 dni. Wczesne wykonanie poprawnej powtórki nie przesuwa terminu. Wykres przedstawia próby względem dziennego celu i czas na ekranie lekcji oraz w odtwarzaczu. Zapis działa tylko na tym urządzeniu.

**Rozmowa o pracę** pozwala przećwiczyć po trzy pytania dla pięciu ról. Odpowiedz głosowo lub tekstowo, porównaj z przykładem i zaznacz swoją ocenę. Po trzech pytaniach możesz skopiować rozmowę do ChatGPT. Automatyczna ocena pojedynczej odpowiedzi jest dostępna przez opcjonalny serwer.

## Materiały i prywatność

- **PDF i GitHub** tworzy do 50 fiszek, ukrywając dłuższe słowo w każdym zdaniu. PDF musi mieć warstwę tekstu, do 16 MB i bez hasła. Aplikacja czyta do 10 stron od wybranej strony. Skany i skomplikowane układy mogą wymagać wcześniejszego przetworzenia.
- Publiczne repozytorium wpisz jako konto/repo, a plik jako konto/repo/ścieżka. Pobierany jest README lub jeden plik tekstowy do 500 KB. GitHub może ograniczać liczbę zapytań. Możesz też wkleić notatki. Każdy nowy import po potwierdzeniu zastępuje poprzedni zestaw i jego powtórki.
- **Więcej → Rokid Glasses** wymaga sparowania w Rokid AI. Wybierz **Połącz przez CXR-L**, udziel zgody w aplikacji producenta, zaczekaj na potwierdzenie i wybierz test ekranu. Wymagany jest model z ekranem i wsparciem CustomView. Jeżeli nie działa, użyj opcjonalnych powiadomień lub kopiowania do telepromptera. Ustaw wyjście multimediów Androida na okulary. Nie zakładaj, że Android wybierze ich mikrofon. Treść karty może być widoczna na zablokowanym ekranie. Przed korzystaniem z prywatnych notatek rozłącz okulary i wyłącz powiadomienia z kartami.
- **Offline** działają kursy, wpisywanie, słownik i powtórki. Pobierz głosy PL i EN w systemowych ustawieniach syntezy mowy. Rozpoznawanie i synteza mogą używać usług sieciowych dostawcy. Jeśli mikrofon nie działa, sprawdź uprawnienia, wybraną usługę i pakiety językowe.
- **ChatGPT** kopiuje treść do schowka i otwiera aplikację lub stronę. Wklej i wyślij ręcznie. Bezpośrednie pytania, generowanie kolejnego zadania, ocena i rozmowa głosowa AI wymagają własnego serwera HTTPS oraz odpłatnego API. Klucz OpenAI należy wyłącznie do serwera. Do aplikacji wpisz osobny token PyTrasy. Po zamknięciu procesu trzeba go podać ponownie.
- W rozmowie AI najpierw sprawdź **Dyktuj**. Po potwierdzeniu aplikacja wysyła automatycznie rozpoznane wypowiedzi i bieżące zadanie z ostatnią wymianą, maksymalnie pięć wywołań na sesję. Powiedz „stop” po sygnale albo wybierz **Zatrzymaj rozmowę**. Zatrzymanie nie cofa zapytania już przyjętego przez serwer. Nie używaj danych klientów, poufnego kodu ani sekretów.

## Opcjonalny tryb API dla programisty
Do bezpośredniej odpowiedzi w PyTrasa potrzebny jest własny serwer HTTPS i osobno rozliczane API OpenAI. Brak gotowego hostingu. Przykład do użytku osobistego, bez historii, jedno pytanie na żądanie.
Na prywatnym serwerze Python 3.10+ ustaw zmienne środowiskowe OPENAI_API_KEY, OPENAI_MODEL (dostępny model tekstowy Responses API) oraz TUTOR_TOKEN (osobny losowy sekret wygenerowany przez python -c "import secrets; print(secrets.token_urlsafe(32))"). Uruchom python server.py. Serwer nasłuchuje na 127.0.0.1:8765. Użyj własnego reverse proxy z ważnym certyfikatem TLS, np. w Caddyfile dla własnej domeny:

    tutor.example.org {
        reverse_proxy /ask 127.0.0.1:8765
    }

Ogranicz dostęp do własnej sieci lub VPN. W telefonie ustaw https://twoja-domena/ask i TUTOR_TOKEN. Nie wpisuj klucza OpenAI. Pola konfiguracji są tymczasowe. Podyktuj pytanie, sprawdź tekst i wyślij. Serwer otrzyma zadanie i tekst, po czym przekaże je do OpenAI. Każde wysłanie może kosztować. Odpowiedź jest czytana, gdy aplikacja pozostaje aktywna. Limit jednej próby na 5 sekund nie stanowi limitu wydatków.


## Kompilacja i testy

Wymagania: Bash, Python 3.10+, JDK 17, Android SDK Platform 35, Build Tools 35.0.0, curl, zip, unzip, sha256sum. Ustaw ANDROID_HOME oraz PATH dla JDK. Pierwsze uruchomienie pobiera zależności ze wskazanych repozytoriów i weryfikuje sumy SHA-256. Testy przykładów wymagają dodatkowo numpy i pandas.

```bash
bash test.sh
bash build.sh
```

Wynik znajdziesz w out/PyTrasa.apk. Skrypt tworzy własny klucz testowy. Aktualizacja z innego podpisu nie jest możliwa. Archiwum źródeł nie zawiera prywatnego klucza ani tokenów. Flaga SIM=1 tworzy wariant dla emulatora bez bibliotek ARM Rokid.

Generator lessons/build.py zachowuje kolejność pierwszych 40 zadań z lessons/legacy.json. Traktuj indeksy kart jako identyfikatory postępu. Pakiet zawiera 100 ćwiczeń w Pythonie, 60 w SQL, 40 z NumPy i Pandas, 50 z ML, 235 pytań wyboru z 47 koncepcji oraz 15 pytań rekrutacyjnych. Testy uruchamiają wyłącznie wbudowane przykłady, sprawdzają spójność wariantów językowych i testują serwer przy symulacji odpowiedzi OpenAI.

Kod serwera jest przeznaczony do prywatnych prób. Nie konfiguruj go jako ogólnodostępnej usługi. Przed dystrybucją przejrzyj warunki zależności wymienionych w THIRD-PARTY.txt.
