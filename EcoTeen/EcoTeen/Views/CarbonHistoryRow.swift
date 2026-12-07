//
//  CarbonHistoryRow.swift
//  EcoTeen
//
//  Created by Abhijyot Chadha on 2/2/25.
//

import SwiftUI

struct CarbonHistoryRow: View {
    let entry: (month: String, average: Double)

    var body: some View {
        HStack {
            Text(formatMonth(entry.month))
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
        .background(RoundedRectangle(cornerRadius: 12).fill(Color.white.opacity(0.4)))
        .shadow(radius: 1)
        .padding(.horizontal)
    }

    private func formatMonth(_ monthString: String) -> String {
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM"
        if let date = formatter.date(from: monthString) {
            formatter.dateFormat = "MMMM yyyy"
            return formatter.string(from: date)
        }
        return monthString
    }
}
