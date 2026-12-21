"""Generate deterministic bilingual lessons. Run from repository root."""

import json, random, sqlite3, pathlib
from collections import Counter

P = pathlib.Path("lessons")
rows = []


def add(t, l, code, pl, en, a, ep, ee, name, eng=None, choices=None):
    rows.append(
        dict(
            t=t,
            l=l,
            code=code,
            q=[pl, en],
            a=str(a),
            why=[ep, ee],
            name=[name, eng or name],
            options=choices,
        )
    )


def lines(path):
    return [s.split("|") for s in (P / path).read_text().splitlines() if s]


for k, ((title, code, q, a, w), (name, en, we)) in enumerate(
    zip(json.loads((P / "legacy.json").read_text()), lines("en.txt"))
):
    add(
        0 if k < 20 else 1 if k < 32 else 3,
        int(k >= 10),
        code,
        q,
        en,
        a,
        w,
        we,
        title,
        name,
    )


def pair(s):
    return s.split("/")


def task(t, l, code, name, q, e, a=None):
    if a is None:
        a = eval(
            code,
            {
                "__builtins__": dict(
                    zip(
                        [
                            "sum",
                            "len",
                            "range",
                            "list",
                            "set",
                            "max",
                            "min",
                            "sorted",
                            "abs",
                            "str",
                            "zip",
                            "enumerate",
                            "round",
                        ],
                        [
                            sum,
                            len,
                            range,
                            list,
                            set,
                            max,
                            min,
                            sorted,
                            abs,
                            str,
                            zip,
                            enumerate,
                            round,
                        ],
                    )
                )
            },
        )
        code = "print(" + code + ")"
    pl, en = pair(name)
    add(t, l, code, *pair(q), a, *pair(e), pl, en)


for n in range(2, 7):
    b = n + 3
    v = [b, n, n + 1, n]
    s = ", ".join(map(str, v))

    def py(l, c, name, q, e):
        task(0, l, c, name, q, e)

    py(
        0,
        f"{v}[-2]",
        "Od końca/Negative index",
        f"Lista {s}. Drugi element od końca?/List {s}. Second from the end?",
        "Indeks minus dwa pomija ostatni element./Minus two skips the last item.",
    )
    py(
        0,
        f'len("AI"*{n})',
        "Powielanie/Repetition",
        f"Powtórz napis AI {n} razy. Ile znaków?/Repeat AI {n} times. How many characters?",
        "Każda kopia dodaje dwa znaki./Each copy adds two characters.",
    )
    py(
        0,
        f"{b} % {n}",
        "Modulo/Modulo",
        f"Reszta z {b} przez {n}?/Remainder of {b} divided by {n}?",
        "Odejmij pełne wielokrotności dzielnika./Subtract complete multiples of the divisor.",
    )
    py(
        0,
        f"{b} ** 2",
        "Potęga/Power",
        f"Ile to {b} do kwadratu?/What is {b} squared?",
        "Pomnóż liczbę przez siebie./Multiply the number by itself.",
    )
    py(
        0,
        f"{v}.count({n})+{n}",
        "Licznik/Counter",
        f"Do {n} dodaj liczbę wystąpień {n} w {s}./Add {n} to the number of occurrences of {n} in {s}.",
        "Count porównuje każdy element./Count checks every element.",
    )
    py(
        1,
        f"sum({v}[::2])",
        "Krok/Stride",
        f"Zsumuj co drugi element od pierwszego w {s}./Sum every second entry starting with the first in {s}.",
        "Krok dwa wybiera indeksy zero i dwa./Stride two selects indices zero and two.",
    )
    py(
        1,
        f"sum(range({n},{b}))",
        "Przedział/Range",
        f"Suma kolejnych liczb od {n} do {b} bez końca przedziału?/Sum integers starting at {n} and stopping before {b}?",
        "Dodaj trzy kolejne liczby./Add three consecutive integers.",
    )
    py(
        1,
        f"max({v}) * min({v})",
        "Ekstrema/Extremes",
        f"Pomnóż minimum przez maksimum dla {s}./Multiply the minimum and maximum of {s}.",
        "Wybierz najmniejszą i największą wartość./Use the smallest and largest values.",
    )
    py(
        1,
        f"sum(set({v}))",
        "Zbiór/Set",
        f"Suma różnych liczb w {s}?/Sum distinct numbers in {s}?",
        "Duplikaty są liczone tylko raz./Duplicates contribute once.",
    )
    py(
        1,
        f"sorted({v})[-2]",
        "Ranking/Ranking",
        f"Druga największa wartość w {s}?/Second largest in {s}?",
        "Sortuj rosnąco i weź przedostatnią./Sort in ascending order and take the penultimate entry.",
    )
    py(
        1,
        f"sum(x for x in {v} if x>{n})",
        "Generator/Generator",
        f"Zsumuj wartości większe niż {n} w {s}./Sum values greater than {n} in {s}.",
        "Równe progowi odpadają./Values at the threshold are excluded.",
    )
    py(
        2,
        f"sum(i for i,x in enumerate({v},{n}) if x=={n})",
        "Numerowanie/Enumeration",
        f"Numeruj {s} od {n}. Suma numerów dwóch wystąpień {n}?/Number {s} starting at {n}. Sum the positions of both occurrences of {n}.",
        "Dodaj pozycje drugiego i czwartego elementu./Add positions of the second and fourth entries.",
    )
    py(
        2,
        f"sum(x*y for x,y in zip([{n},2],[3,{b},9]))",
        "Iloczyn skalarny/Dot product",
        f"Połącz pary list {n}, 2 oraz 3, {b}, 9 przez zip. Suma iloczynów?/Zip lists {n}, 2 and 3, {b}, 9. Sum the products.",
        "Ostatnia dziewiątka nie ma pary./The final nine has no partner.",
    )
    py(
        2,
        f"len({{x%{n} for x in range(17)}})",
        "Reszty/Residues",
        f"Ile różnych reszt modulo {n} dają liczby od zera do szesnastu?/How many distinct residues modulo {n} appear from zero through sixteen?",
        "Występują wszystkie reszty od zera do dzielnika minus jeden./Every residue below the divisor occurs.",
    )
    py(
        2,
        f"(lambda x,y=2: x*y+1)({b})",
        "Lambda/Lambda",
        f"Funkcja mnoży przez domyślne dwa i dodaje jeden. Wynik dla {b}?/A function doubles then adds one. Result for {b}?",
        "Drugi parametr zachowuje wartość domyślną./The second parameter uses its default.",
    )
    py(
        2,
        f"sum(x*x for x in range(1,{n+1}))",
        "Redukcja/Reduction",
        f"Suma kwadratów od jednego do {n} włącznie?/Sum squares from one through {n}?",
        "Podnieś każdą liczbę do kwadratu przed sumowaniem./Square each number before summation.",
    )
    for j, (fn, title, h, why, val) in enumerate(
        [
            (
                "a.sum()",
                "Suma/Sum",
                "suma/sum",
                "Dodaj wszystkie elementy./Add all entries.",
                sum(v),
            ),
            (
                "a.max()",
                "Maksimum/Maximum",
                "maksimum/maximum",
                "Wybierz największy element./Choose the largest item.",
                max(v),
            ),
            (
                "a[1:3].sum()",
                "Wycinek/Slice",
                "suma drugiej i trzeciej wartości/sum of second and third entries",
                "Indeks końcowy jest wyłączony./The stop index is exclusive.",
                sum(v[1:3]),
            ),
            (
                "(a+2).min()",
                "Broadcasting/Broadcasting",
                "minimum po dodaniu 2 do każdego elementu/minimum after adding two to every entry",
                "Skalar dodajesz do całej tablicy./The scalar is added to the entire array.",
                min(v) + 2,
            ),
            (
                "a.drop_duplicates().sum()",
                "Unikalność/Uniqueness",
                "suma unikalnych wartości/sum of unique entries",
                "Usunięto powtórzenia./Repeated entries are dropped.",
                sum(set(v)),
            ),
            (
                "a.diff().abs().sum()",
                "Zmiany/Changes",
                "suma bezwzględnych zmian między sąsiadami/sum of absolute consecutive changes",
                "Pierwsza różnica jest pusta, suma ją pomija./The first difference is missing and skipped.",
                sum(abs(x - y) for x, y in zip(v, v[1:])),
            ),
            (
                "a.rolling(2).sum().max()",
                "Okno/Window",
                "największa suma dwóch sąsiadów/largest adjacent pair sum",
                "Okno przesuwa się o jeden element./The window advances by one entry.",
                max(x + y for x, y in zip(v, v[1:])),
            ),
            (
                "a.value_counts().idxmax()",
                "Moda/Mode",
                "najczęstsza wartość/most frequent value",
                "Indeks największej liczności to moda./The highest count points to the mode.",
                n,
            ),
        ]
    ):
        pre = (
            "import numpy as np\na = np.array"
            if j < 4
            else "import pandas as pd\na = pd.Series"
        )
        task(
            2,
            min(2, j // 3),
            f"{pre}({v})\nprint({fn})",
            title,
            f"Dla {s}, {pair(h)[0]}?/For {s}, {pair(h)[1]}?",
            why,
            val,
        )
db = sqlite3.connect(":memory:")
for n in range(2, 8):
    b = n + 2
    v = [n, b, n + 4, -n]
    s = ", ".join(map(str, v))
    for j, (qry, h, e) in enumerate(
        [
            ("SUM(x)", "suma/sum", "Uwzględnij wypłatę./Include the withdrawal."),
            (
                "MAX(x)-MIN(x)",
                "rozstęp/range",
                "Odejmij minimum od maksimum./Subtract minimum from maximum.",
            ),
            (
                "SUM(ABS(x))",
                "suma modułów/sum of magnitudes",
                "Pomiń znaki./Ignore signs.",
            ),
            (
                "SUM(x) FILTER (WHERE x>0)",
                "suma dodatnich/sum of positive entries",
                "Filtr działa na wierszach agregatu./The filter applies to aggregate inputs.",
            ),
            (
                "SUM(DISTINCT ABS(x))",
                "suma unikalnych modułów/sum of distinct magnitudes",
                "Najpierw moduł, potem unikalność./Take magnitudes before removing duplicates.",
            ),
            (
                "MAX(x) FILTER (WHERE x<" + str(n + 4) + ")",
                "największa wartość poniżej "
                + str(n + 4)
                + "/largest value below "
                + str(n + 4),
                "Maksimum liczymy po filtrze./Apply the filter first.",
            ),
            (
                "SUM(CASE WHEN x<0 THEN 0 ELSE x*2 END)",
                "podwojona suma wpłat/double the positive total",
                "Case zamienia wypłaty na zera./Case replaces withdrawals with zero.",
            ),
            (
                "SUM(x*x)",
                "suma kwadratów/sum of squares",
                "Kwadrat wypłaty jest dodatni./A squared withdrawal is positive.",
            ),
        ]
    ):
        code = (
            "WITH t(x) AS (VALUES "
            + ",".join("(" + str(x) + ")" for x in v)
            + ")\nSELECT "
            + qry
            + " FROM t"
        )
        task(
            1,
            min(2, j // 3),
            code,
            h,
            f"Kwoty {s}. Jaka jest {pair(h)[0]}?/Amounts {s}. What is the {pair(h)[1]}?",
            e,
            db.execute(code).fetchone()[0],
        )
for n in range(2, 8):
    for j, (c, name, q, e) in enumerate(
        [
            (
                f"{n}*10",
                "Accuracy/Accuracy",
                f"{n} na 10 trafień. Jaki procent?/{n} correct out of 10. What percent?",
                "Podziel przez dziesięć i pomnóż przez sto./Divide by ten and multiply by a hundred.",
            ),
            (
                f"10-{n}",
                "False positives/False positives",
                f"Wśród 10 alarmów {n} było poprawnych. Ile fałszywych?/Of ten alerts {n} were correct. How many false alerts?",
                "Odejmij trafne od wszystkich alarmów./Subtract true alerts from all alerts.",
            ),
            (
                f"abs({n}-10)",
                "Błąd/Error",
                f"Prognoza {n}, wynik 10. Błąd bezwzględny?/Prediction {n}, actual 10. Absolute error?",
                "Weź moduł różnicy./Use the absolute difference.",
            ),
            (
                f"({n}**2+{n}**2)/2",
                "MSE/MSE",
                f"Błędy to plus i minus {n}. Jakie MSE?/Errors are plus and minus {n}. What is MSE?",
                "Oba kwadraty są identyczne./Both squares are equal.",
            ),
            (
                f"{n}*2+3",
                "Regresja/Regression",
                f"Waga {n}, cecha 2, wyraz wolny 3. Wynik?/Weight {n}, feature 2, bias 3. Output?",
                "Do iloczynu dodaj wyraz wolny./Add the bias to the product.",
            ),
            (
                f"{n}*4+4",
                "Parametry/Parameters",
                f"{n} wejść, cztery neurony gęste z biasem. Ile parametrów?/With {n} inputs and four dense units with bias, how many parameters?",
                "Każdy neuron ma po jednej wadze na wejście i jeden bias./Each unit has one weight per input and a bias.",
            ),
            (
                f"{n}*9",
                "Walidacja/Cross-validation",
                f"Walidacja krzyżowa ma {n} części. Porównujesz 9 konfiguracji. Ile treningów bez końcowego dopasowania?/{n} folds and nine configurations. How many training runs before refitting?",
                "Pomnóż liczbę części przez liczbę konfiguracji./Multiply folds by configurations.",
            ),
        ]
    ):
        task(3, min(2, j // 3), "print(" + c + ")", name, q, e, int(eval(c)))
terms = lines("terms.txt")
rng = random.Random(921)
for variant in range(5):
    for i, (tag, term, d, de, s, se) in enumerate(terms):
        t = int(tag)
        candidates = [a for a in terms if a[0] == tag and a[1] != term]
        other, third = rng.sample(candidates, 2)
        truth = (i + variant) % 2 == 0
        term2 = term if truth else other[1]
        pl, en = [
            (
                f"Które pojęcie pasuje do opisu: {d}?",
                f"Which term fits this description: {de}?",
            ),
            (f"Co robi {term}?", f"What does {term} do?"),
            (
                f"{s.capitalize()}. Co wybierzesz?",
                f"{se.capitalize()}. Which would you choose?",
            ),
            (f"Czy {term2} {d}?", f"True or false: {term2} {de}?"),
            (f"Kiedy przyda się {term}?", f"When would you use {term}?"),
        ][variant]
        if variant == 3:
            opts = [["Tak", "Nie"], ["True", "False"]]
            ans = 1 if truth else 2
        else:
            ids = [terms[i], other, third]
            rng.shuffle(ids)
            col = {0: 1, 1: 2, 2: 1, 4: 4}[variant]
            opts = [
                [a[col + (lang if col > 1 else 0)] for a in ids] for lang in range(2)
            ]
            ans = ids.index(terms[i]) + 1
        add(
            t,
            variant // 2,
            "",
            pl,
            en,
            ans,
            f"{term} {d}. Przykład: {s}.",
            f"{term} {de}. Example: {se}.",
            "Wybór",
            "Choice",
            opts,
        )
for j, (role, pl, en, w, we) in enumerate(lines("interview.txt")):
    add(13, j % 3, "", pl, en, "", w, we, role)
assert Counter(a["t"] for a in rows) == dict(
    enumerate([100, 60, 40, 50, 40, 40, 30, 30, 20, 20, 20, 20, 15, 15])
)
assert len(set(a["q"][0] for a in rows)) == 500
for name, item in [("deck", rows), ("terms", terms)]:
    pathlib.Path("out/assets/" + name + ".json").write_text(
        json.dumps(item, ensure_ascii=False)
    )
