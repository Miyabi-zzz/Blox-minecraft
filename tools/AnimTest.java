import com.don.devilfruits.core.Anim;

public class AnimTest {
    public static void main(String[] args) {
        StringBuilder json = new StringBuilder("{");
        for (Anim a : Anim.values()) {
            if (Anim.weight(0, a.ticks) != 0 || Anim.weight(a.ticks, a.ticks) != 0) throw new AssertionError("noi " + a);
            json.append('"').append(a).append("\":[");
            for (int t = 0; t <= a.ticks; t++) {
                float[] p = a.pose(t, a.ticks);
                float w = Anim.weight(t, a.ticks);
                json.append('[').append(w);
                for (float v : p) {
                    if (!Float.isFinite(v)) throw new AssertionError("so sai " + a);
                    json.append(',').append(v);
                }
                json.append("]").append(t < a.ticks ? "," : "");
            }
            json.append("]").append(a.ordinal() < Anim.values().length - 1 ? "," : "}");
        }
        System.out.println(json);
    }
}
