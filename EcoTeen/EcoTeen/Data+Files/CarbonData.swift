//
//  CarbonData.swift
//  EcoTeen
//
//  Created by Abhijyot Chadha on 12/31/24.
//

import Foundation
import Observation

@Observable
class FootprintTracker {
    var footprints: [(date: Date, value: Double)] = []
    var monthlyAverages: [(month: String, average: Double)] = []
    var weeklyAverages: [(week: String, average: Double)] = []

    private let footprintsKey = "footprints"
    private let monthlyAveragesKey = "monthlyAverages"
    private let userDefaults = UserDefaults.standard

    init() {
        loadFootprints()
        loadMonthlyAverages()
        calculateWeeklyAverages()
    }

    func size() -> Int {
        return footprints.count
    }

    func addFootprint(_ footprint: Double) {
        footprints.append((date: Date(), value: footprint))
        saveFootprintsAsync()
    }

    func saveAll() {
        saveFootprintsAsync()
    }

    func lastFootprint() -> Double? {
        if footprints.count == 0 {
            return nil
        }
        let lastIndex = footprints.count - 1
        let mostRecent = footprints[lastIndex]
        return mostRecent.value
    }

    func calculateMonthlyAverages() {
        let grouped = Dictionary(grouping: footprints) { entry -> String in
            let dateFormatter = DateFormatter()
            dateFormatter.dateFormat = "yyyy-MM"
            return dateFormatter.string(from: entry.date)
        }

        var result: [(month: String, average: Double)] = []
        for (month, values) in grouped {
            var total = 0.0
            for v in values {
                total = total + v.value
            }
            let average = total / Double(values.count)
            result.append((month: month, average: average))
        }
        monthlyAverages = result.sorted { $0.month < $1.month }

        saveMonthlyAveragesAsync()
    }

    func calculateWeeklyAverages() {
        let grouped = Dictionary(grouping: footprints) { entry -> String in
            let dateFormatter = DateFormatter()
            dateFormatter.dateFormat = "yyyy-'W'ww"
            return dateFormatter.string(from: entry.date)
        }

        var weekResults: [(week: String, average: Double)] = []
        for (week, values) in grouped {
            var total = 0.0
            for v in values {
                total += v.value
            }
            weekResults.append((week: week, average: total / Double(values.count)))
        }
        weeklyAverages = weekResults.sorted { $0.week < $1.week }
    }

    private func loadFootprints() {
        if let savedFootprints = userDefaults.array(forKey: footprintsKey) as? [[Any]] {
            footprints = savedFootprints.compactMap { entry in
                if let date = entry[0] as? Date, let value = entry[1] as? Double {
                    return (date: date, value: value)
                }
                return nil
            }
        }
    }

    private func saveFootprintsAsync() {
        DispatchQueue.global(qos: .background).async {
            let savedData = self.footprints.map { [$0.date, $0.value] }
            self.userDefaults.set(savedData, forKey: self.footprintsKey)
        }
    }

    private func loadMonthlyAverages() {
        if let savedAverages = userDefaults.array(forKey: monthlyAveragesKey) as? [[Any]] {
            monthlyAverages = savedAverages.compactMap { entry in
                if let month = entry[0] as? String, let average = entry[1] as? Double {
                    return (month: month, average: average)
                }
                return nil
            }
        }
    }

    private func saveMonthlyAveragesAsync() {
        DispatchQueue.global(qos: .background).async {
            let savedData = self.monthlyAverages.map { [$0.month, $0.average] }
            self.userDefaults.set(savedData, forKey: self.monthlyAveragesKey)
        }
    }
}
