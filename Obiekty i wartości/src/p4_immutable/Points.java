package p4_immutable;

import java.util.HashSet;

public class Points {
    public static void main(String[] args) {
        HashSet<Point> set = new HashSet<>();
        Point p = new Point(1, 2);
        set.add(p);

        set.add(p.moved(4, 0));

        System.out.println(set.contains(p));                          // true
        System.out.println(set.contains(new Point(5, 2)));      // true
        System.out.println(set.contains(new Point(1, 2)));      // true

        set.remove(p);

        System.out.println("Rozmiar zbioru haszującego: " + set.size());

        for (Point p1 : set) {
            System.out.println("(" + p1.x + ", " + p1.y + ")");
        }
    }
}
