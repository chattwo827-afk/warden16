import com.cburch.logisim.proj.*; import com.cburch.logisim.circuit.*; import com.cburch.logisim.data.*; import com.cburch.logisim.instance.*;
import com.cburch.logisim.std.wiring.Pin; import com.cburch.logisim.comp.Component; import java.io.*; import java.util.*;
// script lines: "circuit NAME" | "set PIN value" | "pulse PIN" | "expect PIN value" | "show PIN..."
public class Harness { public static void main(String[] a) throws Exception {
  Project p = ProjectActions.doOpenNoWindow(null, new File(a[0]));
  BufferedReader br = new BufferedReader(new FileReader(a[1])); String line; CircuitState st = null; Map<String, Instance> pins = new HashMap<>();
  int fails = 0, checks = 0;
  while ((line = br.readLine()) != null) {
    line = line.trim(); if (line.isEmpty() || line.startsWith("#")) { if (line.startsWith("##")) System.out.println(line); continue; }
    String[] t = line.split("\\s+");
    if (t[0].equals("circuit")) {
      Circuit c = p.getLogisimFile().getCircuit(t[1]); p.setCurrentCircuit(c); st = p.getCircuitState(c); pins.clear();
      for (Component comp : c.getNonWires()) if (comp.getFactory() instanceof Pin) { Instance in = Instance.getInstanceFor(comp); pins.put(in.getAttributeValue(StdAttr.LABEL), in); }
      continue;
    }
    if (t[0].equals("set") || t[0].equals("pulse")) {
      int n = t[0].equals("pulse") ? 2 : 1;
      for (int k = 0; k < n; k++) {
        Instance in = pins.get(t[1]); if (in == null) throw new RuntimeException("no pin " + t[1]);
        int w = in.getAttributeValue(StdAttr.WIDTH).getWidth();
        long v = t[0].equals("pulse") ? (k == 0 ? 1 : 0) : Long.decode(t[2]);
        InstanceState is = st.getInstanceState(in); Pin.FACTORY.setValue(is, Value.createKnown(BitWidth.create(w), v)); is.fireInvalidated();
        st.getPropagator().propagate();
      }
    } else if (t[0].equals("loc")) { System.out.println("  loc "+t[1]+","+t[2]+" = "+st.getValue(Location.create(Integer.parseInt(t[1]),Integer.parseInt(t[2]),false))); } else if (t[0].equals("expect")) {
      Instance in = pins.get(t[1]); if (in == null) throw new RuntimeException("no pin " + t[1]);
      Value v = Pin.FACTORY.getValue(st.getInstanceState(in)); checks++;
      String got = v.isFullyDefined() ? Long.toString(v.toLongValue()) : v.toString();
      boolean ok = v.isFullyDefined() && v.toLongValue() == Long.decode(t[2]);
      if (!ok) fails++;
      System.out.println((ok ? "  ok   " : "  FAIL ") + t[1] + " = " + got + (ok ? "" : "  (want " + t[2] + ")"));
    }
  }
  System.out.println("RESULT: " + (checks - fails) + "/" + checks + " checks passed"); System.exit(fails == 0 ? 0 : 1);
}}
