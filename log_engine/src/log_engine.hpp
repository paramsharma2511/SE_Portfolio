#pragma once
#include <cstddef>
#include <map>
#include <string>
#include <vector>

enum class Level { DEBUG, INFO, WARNING, ERROR, CRITICAL };
struct Entry { Level level; std::string message; std::size_t line; };
struct Summary { std::map<Level, std::size_t> counts; std::vector<Entry> errors; };

class LogEngine {
public:
    static std::vector<Entry> parse(const std::vector<std::string>& lines);
    static Summary summarize(const std::vector<Entry>& entries);
};
