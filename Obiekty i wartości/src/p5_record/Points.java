package p5_record;

import java.util.ArrayList;
import java.util.HashSet;

public class Points {
    public static void main(String[] args) {
        System.out.println("Porównanie obiektu new Point (1, 2) z new Point (1, 2):");
        System.out.println("za pomocą operatora ==");
        System.out.println(new Point(1, 2) == new Point(1, 2));         // false
        System.out.println("za pomocą metody equals()");
        System.out.println(new Point(1, 2).equals(new Point(1, 2)));    // true
        System.out.println();

        System.out.println("Dodajemy do listy i do zbioru punkt (1,2) i punkt (1,2)");
        ArrayList<Point> points = new ArrayList<>();
        points.add(new Point(1, 2));
        points.add(new Point(1, 2));

        HashSet<Point> set = new HashSet<>();
        set.add(new Point(1, 2));
        set.add(new Point(1, 2));

        System.out.println("Rozmiar listy: " + points.size());
        System.out.println("Czy w liście znajduje się new Point (1,2)? " +
                points.contains(new Point(1, 2)));                      // true
        System.out.println("Rozmiar zbioru haszującego: " + set.size());
        System.out.println("Czy w zbiorze znajduje się new Point (1,2)? " +
                set.contains(new Point(1, 2)));                         // true

//        new Range(3, 1);
    }
}
