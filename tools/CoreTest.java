import com.don.devilfruits.core.FruitProgress;
import com.don.devilfruits.core.FruitProgress.Result;
import com.don.devilfruits.core.Slot;

public class CoreTest {
    static int n;
    static void eq(Object a, Object b) {
        n++;
        if (!a.equals(b)) throw new AssertionError("test " + n + ": " + a + " != " + b);
    }
    public static void main(String[] args) {
        var p = new FruitProgress();
        eq(p.check(Slot.Z, 0, 10), Result.NO_FRUIT);
        p.setFruit("flame");
        eq(p.mastery("flame"), 1);
        eq(p.check(Slot.Z, 0, 10), Result.OK);
        eq(p.check(Slot.X, 0, 10), Result.LOCKED);
        p.spend(Slot.Z, 100, 10, 60);
        eq(p.energy(), 90);
        eq(p.check(Slot.Z, 120, 10), Result.COOLDOWN);
        eq(p.check(Slot.Z, 160, 10), Result.OK);
        eq(p.check(Slot.Z, 160, 91), Result.NO_ENERGY);
        p.addXp("flame", 12);
        eq(p.mastery("flame"), 2);
        eq(p.xpIntoLevel("flame"), 0);
        p.addXp("flame", -5);
        eq(p.mastery("flame"), 2);
        p.setMastery("flame", 25);
        eq(p.check(Slot.X, 500, 10), Result.OK);
        p.setFruit("ice");
        eq(p.mastery("ice"), 1);
        eq(p.mastery("flame"), 25);
        p.addXp("ice", Integer.MAX_VALUE);
        eq(p.mastery("ice"), FruitProgress.MAX_MASTERY);
        p.setEnergy(999, 100);
        eq(p.energy(), 100);
        System.out.println("PASS " + n + " kiem tra");
    }
}
