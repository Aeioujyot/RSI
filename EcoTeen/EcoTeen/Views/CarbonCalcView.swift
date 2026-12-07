//
//  CarbonCalcView.swift
//  EcoTeen
//
//  Created by Abhijyot Chadha on 12/30/24.
//  ────────────────────────────────────────────────────

import SwiftUI

struct CarbonCalcView: View {
    @State private var screenTime: Double = 0
    @State private var waterUsed: Double = 0
    @State private var bottlesUsed: Double = 0
    @State private var utensilsUsed: Double = 0
    @State private var bikeMiles: Double = 0
    @State private var carMiles: Double = 0
    @State private var busMiles: Double = 0
    @State private var kgFood: Double = 0
    @State private var kgMeat: Double = 0
    @State private var showSaveAlert = false

    @Environment(FootprintTracker.self) var footprints
    @FocusState var isInputActive: Bool

    var body: some View {
        NavigationView {
            ZStack {
                Color.green.opacity(0.3)
                    .edgesIgnoringSafeArea(.all)

                VStack {
                    Spacer().frame(height: 40)
                    Text("Carbon Calculator")
                        .font(.custom("Funnel Display", size: 34))
                    Spacer().frame(height: 40)

                    Form {
                        Section(header: Text("Travel")) {
                            VStack(spacing: 20) {
                                Text("Miles Traveled By Bike")
                                Slider(value: $bikeMiles, in: 0...20, step: 1)
                                    .padding()
                                Text("Miles by Bike: \(bikeMiles, specifier: "%.2f")")
                            }
                            VStack(spacing: 20) {
                                Text("Miles Traveled By Car")
                                Slider(value: $carMiles, in: 0...500, step: 10)
                                    .padding()
                                Text("Miles by Car: \(carMiles, specifier: "%.2f")")
                            }
                            VStack(spacing: 20) {
                                Text("Miles Traveled By Bus")
                                Slider(value: $busMiles, in: 0...200, step: 10)
                                    .padding()
                                Text("Miles by Bus: \(busMiles, specifier: "%.2f")")
                            }
                        }

                        Section(header: Text("Digital Usage")) {
                            VStack(spacing: 20) {
                                Text("Screen Time in Hours")
                                Slider(value: $screenTime, in: 0...24, step: 0.5)
                                    .padding()
                                Text("Hours: \(screenTime, specifier: "%.2f")")
                            }
                        }

                        Section(header: Text("Diet")) {
                            VStack(spacing: 20) {
                                Text("Kg of Food Ate (1 meal is about 0.7 kg)")
                                Slider(value: $kgFood, in: 0...5, step: 0.5)
                                    .padding()
                                Text("Kg of Food: \(kgFood, specifier: "%.2f")")
                            }
                            VStack(spacing: 20) {
                                Text("Percentage of Food That Was Meat")
                                Slider(value: $kgMeat, in: 0...100, step: 5)
                                    .padding()
                                Text("Meat Percentage: \(kgMeat, specifier: "%.2f")%")
                            }
                        }

                        Section(header: Text("Plastic Usage")) {
                            VStack(spacing: 20) {
                                Text("Plastic Bottles/Bags/Cups Used")
                                Slider(value: $bottlesUsed, in: 0...20, step: 1)
                                    .padding()
                                Text("Bottles Used: \(bottlesUsed, specifier: "%.2f")")
                            }
                            VStack(spacing: 20) {
                                Text("Plastic Utensils Used (lids, straws, forks...)")
                                Slider(value: $utensilsUsed, in: 0...20, step: 1)
                                    .padding()
                                Text("Utensils Used: \(utensilsUsed, specifier: "%.2f")")
                            }
                        }

                        Section(header: Text("Water Usage")) {
                            VStack(spacing: 20) {
                                Text("Minutes spent in the shower?")
                                Slider(value: $waterUsed, in: 0...60, step: 3)
                                    .padding()
                                Text("Approximate Time: \(waterUsed, specifier: "%.2f") minutes")
                            }
                        }
                    }
                    .scrollContentBackground(.hidden)
                    .background(Color.clear)
                    .scrollIndicators(.hidden)

                    Button(action: {
                        calculateFootprint()
                        showSaveAlert = true
                    }) {
                        Text("Calculate")
                            .font(.headline)
                            .foregroundColor(.white)
                            .padding()
                            .frame(maxWidth: .infinity)
                            .background(Color.green)
                            .cornerRadius(10)
                    }
                    .alert(isPresented: $showSaveAlert) {
                        Alert(title: Text("Carbon Footprint Calculated!"),
                              message: Text("Let's save the Future!"),
                              dismissButton: .default(Text("OK")))
                    }
                    .padding()

                    Spacer()
                }
                .font(.custom("Funnel Display", size: 18))
            }
        }
    }

    private func calculateFootprint() {
        let travelEmission = (carMiles * 0.271) + (busMiles * 0.089)

        let digitalEmission = screenTime * 0.02

        let meatWeight = kgFood * (kgMeat / 100.0)
        let vegWeight = kgFood - meatWeight
        let dietEmission = (meatWeight * 6.5) + (vegWeight * 1.5)

        let plasticEmission = (bottlesUsed * 0.06) + (utensilsUsed * 0.015)

        let waterEmission = waterUsed * 0.14

        var totalFootprint = 0.0
        totalFootprint = totalFootprint + travelEmission
        totalFootprint = totalFootprint + digitalEmission
        totalFootprint = totalFootprint + dietEmission
        totalFootprint = totalFootprint + plasticEmission
        totalFootprint = totalFootprint + waterEmission

        let footprintRounded = round(totalFootprint * 100) / 100

        let today = Calendar.current.startOfDay(for: Date())
        var foundTodayIndex = -1
        for i in 0..<footprints.footprints.count {
            if Calendar.current.isDate(footprints.footprints[i].date, inSameDayAs: today) {
                foundTodayIndex = i
                break
            }
        }
        if foundTodayIndex != -1 {
            footprints.footprints[foundTodayIndex] = (date: Date(), value: footprintRounded)
            footprints.saveAll()
        } else {
            footprints.addFootprint(footprintRounded)
        }
    }
}

#Preview {
    CarbonCalcView()
}
