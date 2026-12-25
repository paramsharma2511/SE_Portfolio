#include "log_engine.hpp"
#include <iostream>
#include <iterator>
#include <string>

int main() {
    std::vector<std::string> lines;
    for (std::string line; std::getline(std::cin, line);) lines.push_back(line);
    try {
        const auto entries = LogEngine::parse(lines);
        const auto summary = LogEngine::summarize(entries);
        std::cout << "Parsed entries: " << entries.size() << "\n";
        for (const auto& [level, count] : summary.counts)
            std::cout << static_cast<int>(level) << ": " << count << "\n";
        std::cout << "Error samples: " << summary.errors.size() << "\n";
    } catch (const std::exception& e) {
        std::cerr << "Log parsing failed: " << e.what() << "\n";
        return 1;
    }
}
