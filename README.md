# Warden-16: a privilege-protected 16-bit CPU

CSL 327 Computer Architecture semester project (Fall 2026), Bahria University Islamabad (H-11).

Warden-16 is a 16-bit accumulator CPU with **user/kernel modes**. In user mode every `IN`/`OUT`
is checked against a **Device Permission Register (DPR)**; a blocked device, or a kernel-only
instruction (`SETDPR`, `USER`, `IRET`), causes a **trap** with a `CAUSE` code. `SYSCALL` lets a
user program ask the kernel for a device, and `LOOKUP` checks a value against an 8-entry blocklist.

| Part | Tool | Folder |
|---|---|---|
| Full CPU (27 instructions, microprogrammed control) | CPUSim 4.0.11 | `machine/warden16.cpu` |
| Test programs T1a–T7 | CPUSim assembly | `programs/` |
| ALU16, CAM8 blocklist engine, PROTECT unit, top level | Logisim-Evolution 3.8.0 | `logisim/warden16_protect.circ` |
| Report and slides | | `docs/` |

## Before you start: what you need
| Tool | Version | Notes |
|---|---|---|
| **CPUSim** | 4.0.11 | Runs on Java. Open the machine with **File → Open Machine**. |
| **Logisim-Evolution** | **3.8.0** | Download from the official releases page: https://github.com/logisim-evolution/logisim-evolution/releases/tag/v3.8.0. On Windows use **`logisim-evolution-3.8.0-x86.msi`**, which includes its own Java. The `-all.jar` needs Java 17 or newer. |

**Common problems**
- **The `.circ` file opens with broken wires or tiny registers:** it was opened in the old **Logisim 2.7.1**. Use Logisim-Evolution 3.8.
- **"A JNI error has occurred":** the `.jar` was started with an old Java. Start **`logisim-evolution.exe`** (or the Start-menu entry) instead.
- **Double-clicking the `.circ` opens the old Logisim:** open Logisim-Evolution first, then **File → Open**.
- **No hand (poke) tool:** it is the first toolbar icon. Click it, then click a bit inside an input pin to flip it.
- **CPUSim "A data pseudo-instruction can use at most 64 bits":** one `.data` line can fill at most 4 cells, so write `.data 4 0` several times.

## Run the CPU (CPUSim)
1. CPUSim → **File → Open Machine** → `machine/warden16.cpu`
2. **File → Open Text** → a program from `programs/`
3. **Execute → Clear, assemble, load & run**. For a before/after view, use **Reset everything**, then **Assemble & load**, then **Run**.

| Test | Shows | Expected |
|---|---|---|
| t1a | load, add, store | z = 12 |
| t1b | loop + jz / jn | ACC = 6, n = 0, total = 6 |
| t1c | loadi, ldi, inc, dec, and, not, clr | prints 50, 2, -3, 0 |
| t2 | push, pop, nested call/ret | r1 = 14, r2 = 3 |
| t3a | in / out | echoes input + 1 |
| t3b, t4 | allowed port vs blocked port | 42 then trap cause 1 / cause 0 |
| t5, t5b | trap + iret, privilege escalation blocked | causes 0 and 255 |
| t6 | syscall grants the mic | DPR = 160 |
| t7 | LOOKUP blocklist | RAM 60–63 = 3, 0, 1, 4 |

## Logisim demo
Open `logisim/warden16_protect.circ` in Logisim-Evolution 3.8 (**File → Open**) and select the **hand tool**. Double-click `CAM8`, `PROTECT` or `ALU16` in the left panel to see inside each one. In `main`:
1. Load the blocklist: `CAM_WE = 1`, then for each slot set `CAM_ADDR` and `DATA` and toggle `CLK`.
2. Set `ACC` to a value → `HIT`, `SLOT`, `LOOKUP` show the result (same as CPUSim `LOOKUP`).
3. Load `DPR` (`DATA` low byte, `DPR_WE = 1`, toggle `CLK`), set `IO = 1` and a `PORT` → `ALLOW` / `TRAP` / `CAUSE`.

`logisim/tests/` holds the scripted checks (84, all pass) and the small Java runner used for them.

## Memory map
| Address | Use |
|---|---|
| 2 | trap vector |
| 3 | syscall vector |
| 16–23 | port mask table (port 0 = 128 … port 7 = 1) |
| 32–39 | LOOKUP blocklist |
| 4095 ↓ | stack |
