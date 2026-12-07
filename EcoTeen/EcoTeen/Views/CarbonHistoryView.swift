//
//  CarbonHistoryView.swift
//  EcoTeen
//
//  Created by Abhijyot Chadha on 12/30/24.
//

import SwiftUI
import Charts

enum ViewMode: String, CaseIterable, Identifiable {
    case list = "List"
    case graphical = "Graphical"

    var id: Self { self }
}

enum ListDataMode: String, CaseIterable, Identifiable {
    case monthly = "Monthly"
    case weekly = "Weekly"

    var id: Self { self }
}

struct CarbonHistoryView: View {
    @Environment(FootprintTracker.self) var footprints
    @State private var selectedView: ViewMode = .list
    @State private var selectedListDataMode: ListDataMode = .monthly

    var body: some View {
        VStack {
            Text("My History")
                .fontWeight(.bold)
                .foregroundColor(.black)
                .font(.custom("Funnel Display", size: 40))
                .padding()

            Picker("View Mode", selection: $selectedView) {
                ForEach(ViewMode.allCases) { mode in
                    Text(mode.rawValue).tag(mode)
                }
            }
            .pickerStyle(SegmentedPickerStyle())
            .padding()

            if selectedView == .list {
                Picker("Data Mode", selection: $selectedListDataMode) {
                    ForEach(ListDataMode.allCases) { mode in
                        Text(mode.rawValue).tag(mode)
                    }
                }
                .pickerStyle(SegmentedPickerStyle())
                .scaleEffect(0.7)
                .padding([.horizontal, .bottom])

                ScrollView {
                    VStack(spacing: 15) {
                        if selectedListDataMode == .monthly {
                            ForEach(footprints.monthlyAverages, id: \.month) { entry in
                                CarbonHistoryRow(entry: entry)
                            }
                        } else {
                            ForEach(footprints.weeklyAverages, id: \.week) { entry in
                                CarbonHistoryWeeklyRow(entry: entry)
                            }
                        }
                    }
                }
                .padding(.top, 10)
            } else {
                CarbonGraphView(weeklyAverages: footprints.weeklyAverages, footprints: footprints.footprints)
                    .padding(.top, 10)
            }
        }
        .background(Color.green.opacity(0.4).ignoresSafeArea())
        .onAppear {
            footprints.calculateMonthlyAverages()
            footprints.calculateWeeklyAverages()
        }
    }
}

struct CarbonHistoryWeeklyRow: View {
    let entry: (week: String, average: Double)

    var body: some View {
        HStack {
            Text(formatWeek(entry.week))
                .font(.custom("Funnel Display", size: 18))
                .fontWeight(.bold)
                .foregroundColor(.black)
            Spacer()
            Text(String(format: "%.2f kg", entry.average))
                .font(.custom("Funnel Display", size: 25))
                .bold()
                .foregroundColor(.blue)
        }
        .padding()
        .background(
            RoundedRectangle(cornerRadius: 12)
                .fill(Color.white.opacity(0.4))
        )
        .shadow(radius: 1)
        .padding(.horizontal)
    }

    private func formatWeek(_ weekString: String) -> String {
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-'W'ww"
        if let date = formatter.date(from: weekString) {
            formatter.dateFormat = "MMM d, yyyy"
            return formatter.string(from: date)
        }
        return weekString
    }
}

struct CarbonGraphView: View {
    let weeklyAverages: [(week: String, average: Double)]
    let footprints: [(date: Date, value: Double)]

    private static let axisDateFormatter: DateFormatter = {
        let formatter = DateFormatter()
        formatter.dateFormat = "MMM d"
        return formatter
    }()

    var body: some View {
        Chart {
            ForEach(footprints.sorted(by: { $0.date < $1.date }), id: \.date) { footprint in
                LineMark(
                    x: .value("Date", footprint.date),
                    y: .value("Carbon Footprint", footprint.value)
                )
                .foregroundStyle(by: .value("Series", "Daily Footprint"))
            }

            ForEach(weeklyAverages, id: \.week) { entry in
                LineMark(
                    x: .value("Week", weekStartDate(from: entry.week)),
                    y: .value("Weekly Average", entry.average)
                )
                .foregroundStyle(by: .value("Series", "Weekly Average"))
            }
        }
        .chartForegroundStyleScale([
            "Daily Footprint": .green,
            "Weekly Average": .purple,
        ])
        .chartXAxis {
            AxisMarks(values: .stride(by: .weekOfYear)) { value in
                AxisGridLine()
                AxisTick()
                AxisValueLabel {
                    if let dateValue = value.as(Date.self) {
                        Text(Self.axisDateFormatter.string(from: dateValue))
                    } else {
                        Text("")
                    }
                }
            }
        }
        .chartXAxisLabel("Date / Week")
        .chartYAxisLabel("Carbon Footprint (kg)")
        .padding()
    }

    private func weekStartDate(from weekString: String) -> Date {
        let parts = weekString.split(separator: "-")
        guard parts.count == 2,
              let year = Int(parts[0]),
              let weekPart = parts.last,
              weekPart.first == "W",
              let week = Int(weekPart.dropFirst())
        else {
            return Date()
        }

        var components = DateComponents()
        components.yearForWeekOfYear = year
        components.weekOfYear = week
        components.weekday = Calendar.current.firstWeekday
        return Calendar.current.date(from: components) ?? Date()
    }
}

#Preview {
    CarbonHistoryView()
}
