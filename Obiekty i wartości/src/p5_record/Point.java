package p5_record;

record Point(int x, int y) {
    public Point moved(int dx, int dy) {
        return new Point(x + dx, y + dy);
    }
}
