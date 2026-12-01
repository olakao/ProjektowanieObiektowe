package p5_record;

record Range(int min, int max) {
    Range {
        if (min > max) {
            throw new IllegalArgumentException("min > max");
        }
    }
}
