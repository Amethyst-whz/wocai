package wocai.powers;

public final class BulletChecks {
    private static void check(boolean passed) {
        if (!passed) throw new AssertionError();
    }

    public static void main(String[] args) {
        BulletCharges shots = new BulletCharges();
        shots.add(40);
        check(shots.fire(10, 0) == 0 && shots.fire(10, 9) == 0);
        check(shots.fire(10, 10) == 40 && shots.size() == 0);
        check(shots.fire(10, 99) == 0);
        shots.add(50);
        shots.add(40);
        check(shots.fire(8, 4) == 0 && shots.next() == 50);
        check(shots.fire(4, 4) == 50 && shots.next() == 40);
        check(shots.fire(4, 12) == 40 && shots.fire(4, 12) == 0);
        System.out.println("Bullet checks passed");
    }
}
