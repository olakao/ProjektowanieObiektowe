# Obiekty i wartości
## Tożsamość obiektów

Utworzono klasę `Point`, 
reprezentującą punkt na płaszczyźnie za pomocą dwóch współrzędnych.

```java
public class Point {
    int x;
    int y;

    public Point(int x, int y) {
        this.x = x;
        this.y = y;
    }
}
```

Następnie sprawdzono sposób porównywania dwóch instancji klasy `Point` za pomocą operatora `==` oraz metody `equals()`.

Oba wyrażenia zwróciły `false`, mimo że porównywane obiekty posiadały identyczne współrzędne. Metoda `equals()` nie została zdefiniowana bezpośrednio w klasie `Point`, ponieważ jest dziedziczona z klasy `java.lang.Object`, która jest nadrzędną klasą wszystkich klas w Javie. Jej domyślna implementacja porównuje referencje, czyli sprawdza, czy obie wskazują na ten sam obiekt, a nie czy jego pola mają identyczne wartości.

Sprawdzono również zachowanie kolekcji `ArrayList` i `HashSet` po dodaniu do nich dwóch punktów o współrzędnych `(1, 2)`. W obu przypadkach rozmiar kolekcji wyniósł `2`, a wywołanie `contains(new Point(1, 2))` zwróciło `false`.

Otrzymane wyniki nie były zgodne z początkowymi oczekiwaniami, spodziewano się, że obiekty posiadające takie same współrzędne zostaną uznane za równe, w rzeczywistości Java potraktowała je jako osobne obiekty.

## Równość wartości obiektów
Zmodyfikowano klasę `Point`, nadpisując metodę `equals()`, aby porównywała współrzędne x i y zamiast tożsamości obiektów. Metoda ta jest dziedziczona z klasy Object, a jej nadpisanie pozwala określić własne zasady porównywania punktów.
```java
    @Override
    public boolean equals(Object o) {
        return o instanceof Point p && p.x == x && p.y == y;
    }
```
```java
        ArrayList<Point> points = new ArrayList<>();
        points.add(new Point(1, 2));
        points.add(new Point(1, 2));

        HashSet<Point> set = new HashSet<>();
        set.add(new Point(1, 2));
        set.add(new Point(1, 2));

        System.out.println(points.contains(new Point(1, 2)));
        System.out.println(set.contains(new Point(1, 2)));
```
Metoda contains() wykorzystuje metodę equals() do porównywania szukanego obiektu z kolejnymi elementami i sprawdzania, czy są one równe. Nadpisaliśmy equals() i w liście contains() zwraca true. W przypadku HashSet jednak dodatkowo przed porównaniem wykorzystywana jest metoda hashCode(). Ponieważ punkty mają różne kody skrótu, HashSet.contains() nie rozpoznaje szukanego punktu. Rozmiar listy i zbioru wynosi 2.

### Nadpisanie metody hashCode()
W klasie Point nadpisano metodę hashCode(), aby obliczała kod skrótu na podstawie współrzędnych x i y.
```java
    @Override
    public int hashCode() {
        return java.util.Objects.hash(x, y);
    }
```
Dzięki temu dwa punkty o takich samych współrzędnych otrzymują taki sam kod skrótu. W rezultacie drugi punkt o tych samych współrzędnych nie zostanie dodany do zbioru. Rozmiar zbioru tej sytuacji będzie wynosił 1. Po nadpisaniu obu metod HashSet rozpoznaje dwa punkty o współrzędnych (1, 2) jako równe.

## Wartość, która się zmienia

### Zmiana współrzędnych punktu

Do klasy `Point` dodano metodę `move()`, która umożliwia zmianę współrzędnych istniejącego punktu:

```java
public void move(int dx, int dy) {
    x += dx;
    y += dy;
}
```
Utworzono punkt p o współrzędnych (1, 2) i dodano go do zbioru HashSet. Następnie wywołano metodę p.move(4, 0), zmieniając współrzędne punktu na (5, 2).

Ponieważ metoda hashCode() oblicza kod skrótu na podstawie aktualnych współrzędnych, po ich zmianie zmienia się również kod skrótu obiektu. HashSet nie przenosi jednak automatycznie elementu do nowego miejsca w zbiorze. Pozostaje on w miejscu wyznaczonym przez kod skrótu z chwili dodania.

`set.contains(p)` zwraca false, ponieważ zbiór szuka punktu na podstawie jego aktualnego kodu skrótu, a obiekt znajduje się w miejscu wyznaczonym przez poprzedni kod.

`set.contains(new Point(5, 2))` zwraca false, ponieważ nowy punkt ma aktualny kod skrótu, ale zbiór nie znajduje w odpowiednim miejscu szukanego obiektu.

`set.contains(new Point(1, 2))` zwraca false, ponieważ zbiór odnajduje pierwotne miejsce, ale metoda equals() porównuje współrzędne obiektów. Punkt przechowywany w zbiorze ma już współrzędne (5, 2), a nowy punkt (1, 2).

Próba usunięcia punktu za pomocą set.remove(p) również nie powiodła się, ponieważ zbiór szuka go na podstawie aktualnego kodu skrótu. Rozmiar zbioru nadal wynosi 1.

Wypisanie elementów zbioru w pętli for pokazuje punkt o współrzędnych (5, 2). Oznacza to, że obiekt nadal znajduje się w zbiorze, mimo że metoda contains() nie potrafi go odnaleźć.

### Zabezpieczenie przed zmianą wartości - final
Aby zapobiec opisanej sytuacji, pola x i y należy oznaczyć słowem kluczowym final. Dzięki temu ich wartości nie będą mogły zostać zmienione po utworzeniu obiektu.

Zamiast metody move(), która modyfikuje istniejący punkt, należy zdefiniować metodę moved(), która zwraca nowy obiekt Point o przesuniętych współrzędnych.

```java
    public Point moved(int dx, int dy) {
        return new Point(x + dx, y + dy);
    }
```

Klasa String rozwiązuje podobny problem poprzez niemodyfikowalność obiektów (ang. immutability). Po utworzeniu obiektu jego zawartość nie może zostać zmieniona. Metoda toUpperCase() nie modyfikuje oryginalnego napisu, lecz zwraca nowy obiekt String, zawierający tekst zapisany wielkimi literami.

## Rekordy
Zamiast zwykłej klasy Point można zastosować rekord, 
który automatycznie tworzy konstruktor, equals(), hashCode() i toString().

Porównanie dwóch różnych obiektów klasy Point o tych samych współrzędnych metodą equals() zwróci true.
Operator == dalej zwraca false.

```java
        ArrayList<Point> points = new ArrayList<>();
        points.add(new Point(1, 2));
        points.add(new Point(1, 2));

        HashSet<Point> set = new HashSet<>();
        set.add(new Point(1, 2));
        set.add(new Point(1, 2));
```
Ponieważ rekord automatycznie dodaje metodę equals() i hashCode(),
metoda contains(new Point(1, 2)) i dla listy i dla zbioru zwróci true.

Wielkość listy wynosi 2, a zbioru haszującego 1, ponieważ ArrayList pozwala przechowywać kilka obiektów uznawanych za równe, natomiast HashSet nie dodaje kolejnego elementu, jeśli jest on równy elementowi już znajdującemu się w zbiorze.

Kompilator potraktuje record Point3D(int x, int y, int z) {} jako definicję rekordu z trzema polami: x, y i z. Automatycznie utworzy konstruktor przyjmujący trzy argumenty, metody dostępowe oraz metody equals(), hashCode() i toString().

W porównaniu z rekordem Point, który zawiera dwa pola (x i y), Point3D ma dodatkowe pole z, reprezentujące trzeci wymiar. W związku z tym konstruktor i metody porównujące uwzględniają trzy wartości zamiast dwóch.

### Konstruktor kompaktowy
Rekord może zawierać konstruktor kompaktowy, który sprawdza poprawność argumentów, zanim zostaną przypisane polom:
```java
record Range(int min, int max) {
    Range {
        if (min > max) {
            throw new IllegalArgumentException("min > max");
        }
    }
}
```
Wywołanie:
`new Range(3, 1)` spowoduje zgłoszenie wyjątku IllegalArgumentException z komunikatem min > max, ponieważ wartość min (3) jest większa od wartości max (1). Obiekt Range nie zostanie utworzony.

Sprawdzanie poprawności w konstruktorze kompaktowym wystarczy, ponieważ każdy obiekt rekordu jest tworzony za pomocą konstruktora. Jeśli przekazane argumenty nie spełniają warunku, konstruktor zgłasza wyjątek i obiekt nie powstaje. Ponadto pola rekordu są niemodyfikowalne (final), więc po utworzeniu obiektu nie można zmienić ich wartości. Dzięki temu każdy utworzony obiekt Range spełnia warunek min <= max.

W przypadku zwykłej klasy Point z wcześniejszej części nie można tego zagwarantować, jeśli jej pola są modyfikowalne. Nawet jeśli konstruktor sprawdzi poprawność współrzędnych, późniejsza zmiana pól może doprowadzić do nieprawidłowego stanu obiektu. Aby zapewnić taką samą ochronę, należałoby zastosować pola final i kontrolować sposób tworzenia obiektów.

## Historia liczników

W aplikacji dodano przycisk „Zapamiętaj” oraz listę wyświetlającą historię zapisanych liczników. Do przechowywania elementów wykorzystano `DefaultListModel`, natomiast do ich prezentacji komponent `JList`.

Dodane pola w klasie `CounterApp`:

```java
private final JButton rememberButton = new JButton("Zapamiętaj");

private final DefaultListModel<Counter> history = new DefaultListModel<>();
private final JList<Counter> historyList = new JList<>(history);
```

Interfejs został zmodyfikowany tak, aby elementy sterujące znajdowały się w górnej części okna, a historia była wyświetlana w jego centralnej części. Listę historii umieszczono w `JScrollPane`, co umożliwia przewijanie jej zawartości.

Przycisk „Zapamiętaj” został podłączony do obsługi zdarzeń. Po jego kliknięciu aktualnie wybrany licznik jest dodawany do modelu historii:

```java
else if (e.getSource() == rememberButton) {
    history.addElement(counter);
}
```

### Obserwacja działania historii

Przeprowadzono test polegający na wielokrotnym zapisywaniu tego samego licznika, zmieniając jego wartość pomiędzy kolejnymi zapisami.

Zaobserwowano, że kolejne wpisy historii mogą wyświetlać tę samą, aktualną wartość licznika, zamiast wartości z momentu zapisu.

Przyczyną jest sposób przechowywania danych. Historia nie zapisuje kopii licznika ani jego aktualnej wartości, lecz referencję do istniejącego obiektu. Jeżeli ten sam licznik zostanie dodany do historii kilka razy, wszystkie wpisy będą wskazywać na ten sam obiekt.

W konsekwencji zmiana wartości licznika jest widoczna również w zapisanych wcześniej wpisach, ponieważ odwołują się one do tego samego obiektu.

Pokazuje to różnicę między przechowywaniem referencji do obiektu a zapamiętywaniem jego stanu w określonym momencie.

### Przechowywanie odczytów za pomocą rekordu

W kolejnym etapie zmodyfikowano sposób przechowywania danych w historii. Zamiast samych liczników zaczęto zapisywać obiekty typu `Reading`, zdefiniowane jako rekord:

```java
record Reading(Counter counter, int value) {}
```

Rekord przechowuje referencję do licznika (`counter`) oraz jego wartość (`value`) w momencie zapisu.

Zmodyfikowano również typy modelu i listy historii:

```java
private final DefaultListModel<Reading> history = new DefaultListModel<>();
private final JList<Reading> historyList = new JList<>(history);
```

Zapis do historii odbywa się poprzez utworzenie nowego obiektu `Reading`:

```java
history.addElement(new Reading(counter, counter.currentValue()));
```

Dzięki tej zmianie historia zapamiętuje wartość licznika z chwili kliknięcia przycisku „Zapamiętaj”.

### Obserwacja działania rekordu

Po przetestowaniu rozwiązania zauważono, że historia wyświetla wpisy w postaci:

```text
Reading[counter=SimpleCounter: 8, value=2]
Reading[counter=SimpleCounter: 8, value=5]
Reading[counter=SimpleCounter: 8, value=8]
```

Napisy są generowane automatycznie przez metodę `toString()` rekordu.

Można zauważyć, że:
- `Reading` to nazwa rekordu.
- `counter` zawiera referencję do licznika. Wyświetlana wartość może się zmieniać, ponieważ licznik jest tym samym obiektem, którego stan zmieniamy podczas działania programu.
- `value` przechowuje wartość licznika z momentu utworzenia rekordu i nie zmienia się przy późniejszych operacjach na liczniku.

### Czy rekord jest niezmienny?

Rekord `Reading` jest niezmienny w zakresie swoich pól – po utworzeniu nie można przypisać im nowych wartości. Nie oznacza to jednak, że wszystkie obiekty, do których się odwołuje, również są niezmienne.

Pole `counter` przechowuje referencję do obiektu licznika, który może zmieniać swój stan. Dlatego mimo niezmienności pól rekordu, zawartość obiektu wskazywanego przez `counter` może się zmieniać.

W rezultacie rekord zapamiętuje konkretną wartość w polu `value`, ale nadal odwołuje się do zmiennego obiektu licznika.

## Czy licznik jest wartością?

W klasie `AbstractCounter` dodano metody `equals()` i `hashCode()`, aby dwa liczniki tej samej klasy były uznawane za równe, jeśli mają taką samą bieżącą wartość. W tym celu wykorzystano `getClass()` oraz pole `counter`.

Następnie dodano do aplikacji drugi licznik `SimpleCounter`. Oba liczniki początkowo miały wartość `0`, więc były traktowane jako równe, mimo że stanowiły dwa różne obiekty.

Podczas przełączania liczników zauważono, że pojawiają się problemy z wyborem właściwego licznika. Wynika to z tego, że `DefaultComboBoxModel` wykorzystuje metodę `equals()` m.in. w `getIndexOf()` i `setSelectedItem()`. Ponieważ oba liczniki są uznawane za równe, model może traktować je jak ten sam element.

W osobnym programie sprawdzono działanie `HashSet<Counter>`. Po dodaniu licznika do zbioru i zwiększeniu jego wartości metoda `contains()` zwróciła `false`. Przyczyną jest zmiana wyniku `hashCode()` po zmianie wartości licznika. `HashSet` szuka obiektu w miejscu odpowiadającym nowemu kodowi, a licznik został wcześniej zapisany w miejscu wyznaczonym przez poprzedni kod.

Eksperyment pokazał, że liczniki są obiektami zmiennymi i porównywanie ich na podstawie bieżącej wartości może prowadzić do problemów. Dlatego po zakończeniu testów usunięto metody `equals()` i `hashCode()` z klasy `AbstractCounter`, przywracając domyślne porównywanie obiektów na podstawie ich tożsamości.

## 7. Obiekty i wartości – podsumowanie

W programie poszczególne byty należy reprezentować jako obiekty posiadające własną tożsamość lub jako wartości porównywane na podstawie zawartości za pomocą metody `equals()`.

- **Licznik (`Counter`) – obiekt z tożsamością.** Dwa liczniki o tej samej bieżącej wartości są nadal dwoma różnymi licznikami. Każdy z nich ma własny stan, który zmienia się niezależnie od pozostałych. Ważne jest więc rozróżnienie konkretnego licznika, a nie tylko jego aktualnej wartości.

- **Punkt (`Point`) – wartość.** Dwa punkty o takich samych współrzędnych oznaczają to samo położenie, dlatego powinny być uznawane za równe, nawet jeśli zostały utworzone jako dwa różne obiekty. Zmiana położenia oznacza utworzenie nowego punktu.

- **Odczyt licznika (`Reading`) – wartość.** Odczyt reprezentuje stan licznika zapisany w określonym momencie. O jego równości decydują licznik, którego dotyczy, oraz zapisana wartość. Dwa odczyty tych samych danych powinny być uznawane za równe. Zapisany odczyt nie powinien zmieniać się wraz z późniejszym stanem licznika.

- **Napis (`String`) – wartość.** O równości napisów decyduje ich zawartość, czyli sekwencja znaków. Dwa napisy o tej samej treści są równe, nawet jeśli są różnymi obiektami. Napis jest niemodyfikowalny.

- **Przycisk (`JButton`) – obiekt z tożsamością.** Każdy przycisk jest osobnym elementem interfejsu, który ma własny stan, położenie i obsługę zdarzeń. Dwa przyciski z takim samym napisem nadal są odrębnymi elementami okna.

- **Data (`LocalDate`) – wartość.** Dwie daty oznaczające ten sam dzień powinny być uznawane za równe, niezależnie od tego, czy są tym samym obiektem. Data jest niemodyfikowalna, a zmiana daty oznacza utworzenie nowej wartości.

- **Konto bankowe – obiekt z tożsamością.** Każde konto jest odrębnym bytem, identyfikowanym np. numerem rachunku. Dwa konta z takim samym saldem nie są tym samym kontem. Saldo może się zmieniać, ale tożsamość konta pozostaje taka sama.

- **Kwota pieniędzy – wartość.** O równości kwot decydują ich wysokość i waluta. Dwie kwoty o tej samej wartości i w tej samej walucie powinny być uznawane za równe, niezależnie od tego, czy są tym samym obiektem.

### Zależność między wartością a zmiennością

Wartości powinny być niezmienne. Ich zmiana oznacza utworzenie nowej wartości, a nie modyfikację istniejącego obiektu. Dzięki temu wynik porównania metodą `equals()` oraz kod skrótu pozostają stabilne.

Obiekty posiadające własną tożsamość mogą natomiast zmieniać swój stan, zachowując przy tym swoją tożsamość. Przykładem jest licznik, którego wartość zmienia się podczas działania programu, ale który nadal pozostaje tym samym licznikiem.