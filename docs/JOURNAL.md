\# Warden-16 build journal



\- 18 Nov: hardware + fetch cycle + load/store/add/halt. T1a passes. Bits counted from the left. .data counts cells, not bytes.



\- 19 Nov: sub, jmp, jz, jn, push, pop, call, ret, in/out, user, setdpr, rdcause, permission check + trap. T1b, T2, T3a, T4 pass.


\- 14 Dec: lookup instruction (CAM blocklist search, 51 micro-steps, lowest slot wins) + T7 passes. All 11 tests re-checked.

\- 14 Dec: Logisim-Evolution circuits: ALU16, CAM8, PROTECT and top-level main. 84 scripted checks pass; CAM gives the same answers as CPUSim T7.
