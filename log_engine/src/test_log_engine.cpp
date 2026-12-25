#include "log_engine.hpp"
#include <iostream>
#include <stdexcept>

int main() {
    int passed = 0;
    auto check = [&](bool ok, const char* msg) { if (!ok) throw std::runtime_error(msg); ++passed; };
    const auto entries = LogEngine::parse({"INFO service started", "ERROR disk full", "", "CRITICAL shutdown"});
    check(entries.size() == 3, "empty lines skipped");
    check(entries[1].line == 2, "source line retained");
    const auto summary = LogEngine::summarize(entries);
    check(summary.errors.size() == 2, "error and critical collected");
    check(summary.counts.at(Level::INFO) == 1, "severity counted");
    bool threw = false;
    try { LogEngine::parse({"TRACE unsupported"}); } catch (const std::invalid_argument&) { threw = true; }
    check(threw, "unknown severity rejected");
    std::cout << "C++ LogEngine tests passed: " << passed << "/5\n";
}
