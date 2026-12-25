# C++ Log Processing Engine

A dependency-free C++17 library and CLI that parses severity-prefixed log lines, preserves source line numbers, counts severity levels, and extracts error/critical events.

## Build and run
```bash
cd src
g++ -std=c++17 -Wall -Wextra -Werror -O2 log_engine.cpp main.cpp -o log_engine
g++ -std=c++17 -Wall -Wextra -Werror -O2 log_engine.cpp test_log_engine.cpp -o test_log_engine
./test_log_engine
printf 'INFO service started\nERROR disk full\n' | ./log_engine
```

This is an in-memory parser/summary engine; file tailing, streaming ingestion, persistence, and alert delivery are not implemented.
