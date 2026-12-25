#include "log_engine.hpp"
#include <stdexcept>

std::vector<Entry> LogEngine::parse(const std::vector<std::string>& lines) {
    std::vector<Entry> out;
    for (std::size_t i = 0; i < lines.size(); ++i) {
        const auto& line = lines[i];
        if (line.empty()) continue;
        const std::string marker = line.substr(0, line.find(' '));
        Level level;
        if (marker == "DEBUG") level = Level::DEBUG;
        else if (marker == "INFO") level = Level::INFO;
        else if (marker == "WARNING") level = Level::WARNING;
        else if (marker == "ERROR") level = Level::ERROR;
        else if (marker == "CRITICAL") level = Level::CRITICAL;
        else throw std::invalid_argument("Unknown log severity at line " + std::to_string(i + 1));
        const auto pos = line.find(' ');
        const std::string message = pos == std::string::npos ? "" : line.substr(pos + 1);
        out.push_back({level, message, i + 1});
    }
    return out;
}

Summary LogEngine::summarize(const std::vector<Entry>& entries) {
    Summary s;
    for (const auto& e : entries) {
        ++s.counts[e.level];
        if (e.level == Level::ERROR || e.level == Level::CRITICAL) s.errors.push_back(e);
    }
    return s;
}
