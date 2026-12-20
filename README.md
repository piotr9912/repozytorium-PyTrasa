# PyTrasa 0.1 • Android 10+
Wersja testowa podpisana kluczem deweloperskim. Instalator APK otwórz na swoim telefonie. Jeżeli Android pyta o instalację z tego źródła, zezwól tylko dla zaufanego pliku i po instalacji cofnij to uprawnienie. Nie wyłączaj Play Protect.

## Pierwsza lekcja
1. Wybierz „Odczytaj pytanie”. Jeżeli nie ma głosu, sprawdź głośność multimediów i dostępność polskiego głosu w ustawieniach syntezy mowy Androida.
2. Naciśnij „Odpowiedz głosem” i podaj liczbę. W pierwszym zadaniu poprawna odpowiedź to 25. Rozpoznawanie obsługuje systemowa aplikacja mowy, która może wysyłać dźwięk do swojego dostawcy. Alternatywnie wpisz liczbę. Licznik zlicza osobne rozwiązane zadania lokalnie.
3. Tryb audio czyta od bieżącego zadania do końca zestawu. Po pytaniu masz 8 sekund na odpowiedź w myślach. Ten tryb nie nagrywa ani nie ocenia. Utrzymuje włączony ekran, przejście do innej aplikacji przerywa lekcję. Używaj w bezpiecznym miejscu, np. jako pasażer.

## Rokid Glasses z wyświetlaczem
Sparuj sprzęt w Hi Rokid. Wybierz go jako wyjście dźwięku multimediów Androida. Jeśli Hi Rokid udostępnia wybór aplikacji do przekazywania powiadomień, włącz PyTrasa. Dostęp do powiadomień może ujawniać inne komunikaty, sprawdź zakres uprawnień, zwłaszcza na telefonie służbowym.
W PyTrasa naciśnij „Test powiadomienia i dźwięku” i zezwól na powiadomienia. Sprawdź, czy widzisz 2 + 3 = 5. Zaznacz wysyłanie kolejnych zadań. Jeżeli wiadomość widać tylko na telefonie, sprawdź filtry Hi Rokid i tryb Nie przeszkadzać. Alternatywnie skopiuj zadanie i wklej w teleprompter Hi Rokid. Powiadomienia mogą skracać tekst i zmieniać wcięcia. Aplikacja nie używa SDK Rokid, nie przejmuje mikrofonu okularów i nie odczytuje powiadomień innych aplikacji.

## ChatGPT
„Kopiuj i otwórz ChatGPT” umieszcza zadanie i tekst odpowiedzi w schowku. Wklej i wyślij w aplikacji ChatGPT lub przeglądarce. Możesz kontynuować rozmowę głosowo. Odpowiedź pozostaje w ChatGPT. Nie wprowadzaj danych klientów ani innych informacji poufnych.

## Opcjonalny tryb API dla programisty
Do bezpośredniej odpowiedzi w PyTrasa potrzebny jest własny serwer HTTPS i osobno rozliczane API OpenAI. Brak gotowego hostingu. Przykład do użytku osobistego, bez historii, jedno pytanie na żądanie.
Na prywatnym serwerze Python 3.10+ ustaw zmienne środowiskowe OPENAI_API_KEY, OPENAI_MODEL (dostępny model tekstowy Responses API) oraz TUTOR_TOKEN (osobny losowy sekret wygenerowany przez python -c "import secrets; print(secrets.token_urlsafe(32))"). Uruchom python server.py. Serwer nasłuchuje na 127.0.0.1:8765. Użyj własnego reverse proxy z ważnym certyfikatem TLS, np. w Caddyfile dla własnej domeny:

    tutor.example.org {
        reverse_proxy /ask 127.0.0.1:8765
    }

Ogranicz dostęp do własnej sieci lub VPN. W telefonie ustaw https://twoja-domena/ask i TUTOR_TOKEN. Nie wpisuj klucza OpenAI. Pola konfiguracji są tymczasowe. Podyktuj pytanie, sprawdź tekst i wyślij. Serwer otrzyma zadanie i tekst, po czym przekaże je do OpenAI. Każde wysłanie może kosztować. Odpowiedź jest czytana, gdy aplikacja pozostaje aktywna. Limit jednej próby na 5 sekund nie stanowi limitu wydatków.

## Kompilacja i testy
Bash, zip, JDK 17, Android SDK Platform 35 i Build Tools 35.0.0. Ustaw ANDROID_HOME i dodaj JDK do PATH. Uruchom bash build.sh. Plik wynikowy to out/PyTrasa.apk. Nowy klucz testowy nie pozwala nadpisać instalacji podpisanej innym kluczem. Odinstalowanie usuwa postęp.
Testy: javac -d testclasses Cards.java Test.java && python test_cards.py oraz python test_server.py. Test serwera zastępuje odpowiedź OpenAI symulacją. Brak testu na fizycznym sprzęcie.
