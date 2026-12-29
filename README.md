# Saving Challenge (C + WebAssembly)
A rolling yearly savings tracker. Tap to save or undo; save multiple amounts daily. Progress and history are stored locally in the browser.

## Run
Upload all files to a GitHub repository, then enable Settings > Pages > Deploy from a branch > main / root. For local testing, run `python3 -m http.server 8000` in this folder and open http://localhost:8000. Do not open index.html directly from disk.

## C source
tracker.c implements arrays, functions, loops, leap-year calculation, totals, toggling and weekly streaks. JavaScript handles browser UI, dates, and localStorage. HTML/CSS provide the interface. The compiled WASM is included.

Rebuild with clang and wasm-ld:
```
clang --target=wasm32 -O2 -nostdlib -Wl,--no-entry -Wl,--export-all -Wl,--strip-all -fno-builtin tracker.c -o tracker.wasm
```
