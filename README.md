# PyTrasa 0.2 • Android 10+
Wersja testowa podpisana kluczem deweloperskim. Instalator APK otwórz na swoim telefonie. Jeżeli Android pyta o instalację z tego źródła, zezwól tylko dla zaufanego pliku i po instalacji cofnij to uprawnienie. Nie wyłączaj Play Protect.

## Nauka w drodze

Wersja 0.2 zachowuje identyfikatory pierwszych dziesięciu ćwiczeń. Przy aktualizacji z oryginalnego APK 0.1 wybierz „Aktualizuj”. Nie odinstalowuj starej wersji, bo usuniesz lokalne wyniki.

1. Wybierz zestaw u góry ekranu. Masz 20 zadań z Pythona, 12 z SQL i 8 z uczenia maszynowego. W SQL możesz wyświetlić dane tabel. Pierwsze zadanie z podstaw Pythona ma wynik 25.
2. Naciśnij „Mów” i podaj wynik lub pojedynczą komendę. „Dalej” i „wstecz” zmieniają zadanie, „powtórz” czyta pytanie, „wyjaśnij” podaje rozwiązanie, „start” uruchamia lekcję, „stop” ją zatrzymuje. Przejście z automatycznej lekcji do ręcznego sterowania zatrzymuje odtwarzanie. Mikrofon nie nasłuchuje w tle. Systemowa aplikacja rozpoznawania mowy może przesyłać dźwięk do swojego dostawcy. Jeśli brakuje głosu, sprawdź polską syntezę mowy i głośność multimediów.
3. Licznik poprawnie rozwiązanych zadań uwzględnia wcześniejsze wyniki. Trafność liczy wszystkie niepuste ręcznie lub głosowo sprawdzone próby od wersji 0.2. Błędne odpowiedzi, także błędy rozpoznawania liczb, trafiają do zestawu powtórek. Prawidłowa odpowiedź usuwa zadanie z powtórek.
4. W „Czas i tempo lektora” wybierz 4, 8, 12, 20 lub 30 sekund na namysł i tempo od 70 do 130%. Naciśnij „Słuchaj w tle”. Lekcja zaczyna się od bieżącego zadania i przechodzi raz przez cały wybrany zestaw. Po pytaniu jest przerwa, potem wynik i objaśnienie. Ten tryb nie nagrywa ani nie ocenia odpowiedzi.
5. Odtwarzanie korzysta z usługi multimedialnej Androida. Możesz zablokować ekran i używać systemowego panelu multimediów. Wznowienie powtarza pytanie, po pięciu minutach pauzy usługa się zamyka. Do zatrzymania służy też przycisk w aplikacji. Sprawdź najpierw działanie jako pasażer lub w domu.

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
