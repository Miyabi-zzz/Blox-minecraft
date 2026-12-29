import com.don.devilfruits.core.FruitProgress;
import com.don.devilfruits.core.Op;
import com.don.devilfruits.core.Slot;
import java.nio.file.*;
import java.util.regex.*;

public class SkillTest {
    public static void main(String[] args) throws Exception {
        var kinds = java.util.Set.of("bolt","fan","cone","nova","zone","aura","rain","chain","turret","trap","dash","leap","blink","glide","pull","push","heal","shield","buff","counter");
        Matcher m = Pattern.compile("\"(?:ops|awaken)\": \"([^\"]+)\"").matcher(Files.readString(Path.of("src/main/resources/skills.json")));
        int n = 0;
        while (m.find()) {
            for (Op op : Op.parse(m.group(1))) if (!kinds.contains(op.kind())) throw new AssertionError(m.group(1));
            n++;
        }
        if (n != 42 * 6) throw new AssertionError("so chieu " + n);
        var p = new FruitProgress();
        p.setFruit("flame");
        if (p.awakenNext() != null) throw new AssertionError("thuc tinh som");
        p.setMastery("flame", 500);
        for (Slot s : Slot.values()) if (p.awakenNext() != s) throw new AssertionError("thu tu");
        if (p.awakenNext() != null || p.awakenedMask() != 31) throw new AssertionError("mask");
        System.out.println("PASS 210 chieu + 42 hieu ung thuc tinh doc duoc; thuc tinh dung thu tu");
    }
}
